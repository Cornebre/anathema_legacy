package net.sf.anathema.character.mutations.reporting;

import net.sf.anathema.character.generic.character.IGenericCharacter;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.CharacterOptions;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterOptions;
import net.sf.anathema.character.library.quality.presenter.IQualitySelection;
import net.sf.anathema.character.mutations.model.IMutation;
import net.sf.anathema.character.mutations.model.IMutationsModel;
import net.sf.anathema.character.mutations.model.MutationsAdditionalModel;
import net.sf.anathema.character.mutations.template.MutationsTemplate;
import net.sf.anathema.character.reporting.pdf.content.AbstractSubBoxContent;
import net.sf.anathema.character.reporting.pdf.content.ListSubBoxContent;
import net.sf.anathema.lib.resources.Resources;
import net.sf.anathema.lib.util.Identified;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MutationContent extends AbstractSubBoxContent implements ListSubBoxContent {

  private IGenericCharacter character;

  public MutationContent(Resources resources, IGenericCharacter character) {
    super(resources);
    this.character = character;
  }

  @Override
  public String getHeaderKey() {
    return "Mutations";
  }

  @Override
  public boolean hasContent() {
    return isEnabled() && getMutationModel().getSelectedQualities().length > 0;
  }

  @Override
  public List<String> getPrintEntries() {
    List<String> printMutations = new ArrayList<>();
    if (!isEnabled()) {
      return printMutations;
    }
    IMutationsModel model = getMutationModel();
    Map<String, Integer> counts = new LinkedHashMap<>();
    IQualitySelection<IMutation>[] mutations = model.getSelectedQualities();
    for (IQualitySelection<IMutation> mutation : mutations) {
      Identified quality = mutation.getQuality();
      String name = getResources().getString("Mutations.Mutation." + quality.getId());
      Integer count = counts.get(name);
      counts.put(name, count == null ? 1 : count + 1);
    }
    for (Map.Entry<String, Integer> entry : counts.entrySet()) {
      printMutations.add(entry.getValue() == 1 ? entry.getKey() : entry.getKey() + " x" + entry.getValue());
    }
    return printMutations;
  }

  private boolean isEnabled() {
    ICharacterOptions options = CharacterOptions.of(character.getAdditionalModel(CharacterOptions.TEMPLATE_ID));
    return options != null && options.isMutationsEnabled();
  }

  private IMutationsModel getMutationModel() {
    MutationsAdditionalModel additionalModel = (MutationsAdditionalModel) character.getAdditionalModel(MutationsTemplate.ID);
    return additionalModel.getModel();
  }
}
