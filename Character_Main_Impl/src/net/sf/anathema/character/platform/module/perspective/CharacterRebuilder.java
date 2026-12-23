package net.sf.anathema.character.platform.module.perspective;

import net.sf.anathema.character.impl.model.advance.ExperiencePointManagement;
import net.sf.anathema.character.model.ICharacter;
import net.sf.anathema.character.perspective.model.CharacterIdentifier;
import net.sf.anathema.character.perspective.model.CharacterModel;
import net.sf.anathema.character.perspective.model.CharacterPersistenceModel;
import net.sf.anathema.character.rebuild.CharacterDocumentChange;
import net.sf.anathema.character.rebuild.ICharacterRebuilder;
import net.sf.anathema.framework.IApplicationModel;
import net.sf.anathema.framework.repository.IItem;
import org.dom4j.Document;
import org.dom4j.io.SAXReader;
import org.dom4j.io.XMLWriter;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;

class CharacterRebuilder implements ICharacterRebuilder {

  interface Replacement {
    void replace(IItem oldItem, IItem newItem);
  }

  private final CharacterPersistenceModel persistenceModel;
  private final IApplicationModel model;
  private final CharacterModel character;
  private final Replacement replacement;

  CharacterRebuilder(CharacterPersistenceModel persistenceModel, IApplicationModel model, CharacterModel character,
                     Replacement replacement) {
    this.persistenceModel = persistenceModel;
    this.model = model;
    this.character = character;
    this.replacement = replacement;
  }

  @Override
  public void rebuild(final CharacterDocumentChange change, final String spentDescription, final String backupSuffix) {
    // Not from within the button's own event: the view holding that button is about to be replaced.
    SwingUtilities.invokeLater(new Runnable() {
      @Override
      public void run() {
        try {
          rebuildNow(change, spentDescription, backupSuffix);
        } catch (Exception e) {
          e.printStackTrace();
          JOptionPane.showMessageDialog(null, e.toString(), "Anathema", JOptionPane.ERROR_MESSAGE);
        }
      }
    });
  }

  private void rebuildNow(CharacterDocumentChange change, final String spentDescription, String backupSuffix)
          throws Exception {
    final IItem oldItem = character.getItem();
    final int spent = spentExperience(oldItem);
    persistenceModel.save(oldItem);
    oldItem.setClean();
    File file = model.getRepository().getRepositoryFileResolver()
            .getMainFile(oldItem.getItemType().getRepositoryConfiguration(), oldItem.getId());
    String time = new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
    //a sub-folder: every file next to the characters is listed as a character
    File backupFolder = new File(file.getParentFile(), "Backups");
    Files.createDirectories(backupFolder.toPath());
    File backup = new File(backupFolder, file.getName() + "." + time + "." + backupSuffix);
    Files.copy(file.toPath(), backup.toPath());
    final IItem newItem;
    try {
      Document document = new SAXReader().read(file);
      change.apply(document.getRootElement().element("Statistics"));
      write(document, file);
      newItem = persistenceModel.loadItem(new CharacterIdentifier(oldItem.getId()));
    } catch (Exception e) {
      Files.copy(backup.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
      throw e;
    }
    replacement.replace(oldItem, newItem);
    // The models settle their values after the announcements of the load: only then is the cost final.
    SwingUtilities.invokeLater(new Runnable() {
      @Override
      public void run() {
        keepSpentExperience(newItem, spent, spentDescription);
      }
    });
  }

  private void keepSpentExperience(IItem item, int spent, String description) {
    ICharacter data = (ICharacter) item.getItemData();
    int difference = spent - spentExperience(item);
    if (difference > 0) {
      data.getExperiencePoints().addEntry(description, -difference);
    }
    try {
      persistenceModel.save(item);
      item.setClean();
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  private int spentExperience(IItem item) {
    return new ExperiencePointManagement((ICharacter) item.getItemData()).getTotalCosts();
  }

  private void write(Document document, File file) throws IOException {
    try (OutputStream stream = new FileOutputStream(file)) {
      XMLWriter writer = new XMLWriter(stream);
      writer.write(document);
      writer.flush();
    }
  }
}
