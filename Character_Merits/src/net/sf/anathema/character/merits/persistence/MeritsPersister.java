package net.sf.anathema.character.merits.persistence;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.persistence.IAdditionalPersister;
import net.sf.anathema.character.merits.model.MeritDefinition;
import net.sf.anathema.character.merits.model.MeritLibrary;
import net.sf.anathema.character.merits.model.MeritSelection;
import net.sf.anathema.character.merits.model.MeritsAdditionalModel;
import net.sf.anathema.character.merits.model.MeritsModel;
import net.sf.anathema.lib.exception.PersistenceException;
import org.dom4j.Element;

public class MeritsPersister implements IAdditionalPersister {
  private static final String TAG_GROUP = "MeritsAndFlaws";
  private static final String TAG_ENTRY = "Entry";

  @Override
  public void save(Element parent, IAdditionalModel model) {
    Element group = parent.addElement(TAG_GROUP);
    for (MeritSelection selection : ((MeritsAdditionalModel) model).getModel().getSelections()) {
      Element entry = group.addElement(TAG_ENTRY);
      entry.addAttribute("id", selection.getDefinition().getId());
      entry.addAttribute("points", String.valueOf(selection.getPoints()));
      if (!selection.getChoice().isEmpty()) {
        entry.addAttribute("choice", selection.getChoice());
      }
      entry.addAttribute("experienced", String.valueOf(selection.isExperienced()));
    }
  }

  @Override
  public void load(Element parent, IAdditionalModel model) throws PersistenceException {
    Element group = parent.element(TAG_GROUP);
    if (group == null) {
      return;
    }
    MeritsModel meritsModel = ((MeritsAdditionalModel) model).getModel();
    for (Object object : group.elements(TAG_ENTRY)) {
      Element entry = (Element) object;
      MeritDefinition definition = MeritLibrary.getById(entry.attributeValue("id"));
      if (definition == null) {
        continue;
      }
      int points = Integer.parseInt(entry.attributeValue("points", "0"));
      meritsModel.add(new MeritSelection(definition, points, entry.attributeValue("choice"),
              Boolean.parseBoolean(entry.attributeValue("experienced", "false"))));
    }
  }
}
