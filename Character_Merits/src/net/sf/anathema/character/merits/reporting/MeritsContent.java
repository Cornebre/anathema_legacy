package net.sf.anathema.character.merits.reporting;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.character.IGenericCharacter;
import net.sf.anathema.character.merits.MeritsTemplate;
import net.sf.anathema.character.merits.model.MeritSelection;
import net.sf.anathema.character.merits.model.MeritsAdditionalModel;
import net.sf.anathema.character.merits.model.MeritsModel;
import net.sf.anathema.character.reporting.pdf.content.AbstractSubBoxContent;
import net.sf.anathema.character.reporting.pdf.content.ListSubBoxContent;
import net.sf.anathema.lib.resources.Resources;

import java.util.ArrayList;
import java.util.List;

public class MeritsContent extends AbstractSubBoxContent implements ListSubBoxContent {
  private final IGenericCharacter character;

  public MeritsContent(Resources resources, IGenericCharacter character) {
    super(resources);
    this.character = character;
  }

  @Override
  public String getHeaderKey() {
    return "MeritsAndFlaws";
  }

  @Override
  public boolean hasContent() {
    return !getPrintEntries().isEmpty();
  }

  @Override
  public List<String> getPrintEntries() {
    List<String> merits = new ArrayList<>();
    List<String> flaws = new ArrayList<>();
    IAdditionalModel additionalModel = character.getAdditionalModel(MeritsTemplate.ID);
    if (!(additionalModel instanceof MeritsAdditionalModel)) {
      return merits;
    }
    MeritsModel model = ((MeritsAdditionalModel) additionalModel).getModel();
    if (!model.isEnabled()) {
      return merits;
    }
    for (MeritSelection selection : model.getSelections()) {
      String entry = selection.getDisplayName() + " (" + selection.getPoints() + ")";
      if (selection.getDefinition().isFlaw()) {
        flaws.add("Flaw: " + entry);
      } else {
        merits.add(entry);
      }
    }
    merits.addAll(flaws);
    return merits;
  }
}
