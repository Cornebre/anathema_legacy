package net.sf.anathema.character.mutations.model;

import net.sf.anathema.character.generic.additionaltemplate.AdditionalModelType;
import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModelBonusPointCalculator;
import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModelExperienceCalculator;
import net.sf.anathema.character.generic.additionaltemplate.NullAdditionalModelExperienceCalculator;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.CharacterOptions;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterOptions;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.IOptionGatedModel;
import net.sf.anathema.character.generic.template.additional.IAdditionalTemplate;
import net.sf.anathema.lib.control.IChangeListener;

public class MutationsAdditionalModel implements IAdditionalModel, IOptionGatedModel {
  private final IMutationsModel model;
  private final IAdditionalTemplate additionalTemplate;
  private final ICharacterModelContext context;

  public MutationsAdditionalModel(IAdditionalTemplate additionalTemplate, ICharacterModelContext context) {
    this.additionalTemplate = additionalTemplate;
    this.context = context;
    this.model = new MutationsModel(context);
  }

  public IMutationsModel getModel() {
    return model;
  }

  /** For files older than the option. In newer ones the saved option, loaded after the mutations, decides. */
  public void enableIfTaken() {
    if (model.getSelectedQualities().length > 0) {
      CharacterOptions.enableMutations(context);
    }
  }

  @Override
  public String getTemplateId() {
    return additionalTemplate.getId();
  }

  @Override
  public AdditionalModelType getAdditionalModelType() {
    return AdditionalModelType.Miscellaneous;
  }

  @Override
  public IAdditionalModelBonusPointCalculator getBonusPointCalculator() {
    final IAdditionalModelBonusPointCalculator calculator = new MutationsBonusPointCalculator(model);
    // Saved mutations stay in the file but cost nothing while the option is off
    return new IAdditionalModelBonusPointCalculator() {
      @Override
      public void recalculate() {
        calculator.recalculate();
      }

      @Override
      public int getBonusPointCost() {
        return CharacterOptions.mutationsEnabled(context) ? calculator.getBonusPointCost() : 0;
      }

      @Override
      public int getBonusPointsGranted() {
        return CharacterOptions.mutationsEnabled(context) ? calculator.getBonusPointsGranted() : 0;
      }
    };
  }

  @Override
  public boolean isEnabledBy(ICharacterOptions options) {
    return options.isMutationsEnabled();
  }

  @Override
  public void addChangeListener(IChangeListener listener) {
    model.addModelChangeListener(listener);
  }

  @Override
  public IAdditionalModelExperienceCalculator getExperienceCalculator() {
    return new NullAdditionalModelExperienceCalculator();
  }
}
