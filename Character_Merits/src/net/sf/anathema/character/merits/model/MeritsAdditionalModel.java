package net.sf.anathema.character.merits.model;

import net.sf.anathema.character.generic.additionaltemplate.AdditionalModelType;
import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModelBonusPointCalculator;
import net.sf.anathema.character.generic.additionaltemplate.IModelBonusSource;
import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModelExperienceCalculator;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterOptions;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.IOptionGatedModel;
import net.sf.anathema.character.generic.template.additional.IAdditionalTemplate;
import net.sf.anathema.lib.control.IChangeListener;

public class MeritsAdditionalModel implements IAdditionalModel, IModelBonusSource, IOptionGatedModel {
  private final IAdditionalTemplate template;
  private final MeritsModel model;

  public MeritsAdditionalModel(IAdditionalTemplate template, ICharacterModelContext context) {
    this.template = template;
    this.model = new MeritsModel(context);
  }

  public MeritsModel getModel() {
    return model;
  }

  @Override
  public int getBonus(String key) {
    return model.getBonus(key);
  }

  @Override
  public boolean isEnabledBy(ICharacterOptions options) {
    return options.isMeritsFlawsEnabled();
  }

  @Override
  public String getTemplateId() {
    return template.getId();
  }

  @Override
  public AdditionalModelType getAdditionalModelType() {
    return AdditionalModelType.Miscellaneous;
  }

  @Override
  public IAdditionalModelBonusPointCalculator getBonusPointCalculator() {
    return new IAdditionalModelBonusPointCalculator() {
      @Override
      public void recalculate() {
        // values are computed on demand
      }

      @Override
      public int getBonusPointCost() {
        return model.getCreationMeritCost();
      }

      @Override
      public int getBonusPointsGranted() {
        return model.getCreationFlawGain();
      }
    };
  }

  @Override
  public void addChangeListener(IChangeListener listener) {
    model.addChangeListener(listener);
  }

  @Override
  public IAdditionalModelExperienceCalculator getExperienceCalculator() {
    return new IAdditionalModelExperienceCalculator() {
      @Override
      public int calculateCost() {
        return model.getExperienceCost();
      }

      @Override
      public int calculateGain() {
        return model.getExperienceGain();
      }
    };
  }
}
