package net.sf.anathema.character.impl.model.advance.models;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.additionaltemplate.ModelBonuses;
import net.sf.anathema.character.generic.template.experience.IExperiencePointCosts;
import net.sf.anathema.character.library.trait.visitor.IDefaultTrait;
import net.sf.anathema.character.model.traits.ICoreTraitConfiguration;

public class BackgroundExperienceModel extends AbstractIntegerValueModel {

  private final ICoreTraitConfiguration configuration;
  private final IExperiencePointCosts experiencePointCosts;
  private IAdditionalModel merits;

  public BackgroundExperienceModel(ICoreTraitConfiguration configuration, IExperiencePointCosts experiencePointCosts) {
    super("Experience", "Backgrounds");
    this.configuration = configuration;
    this.experiencePointCosts = experiencePointCosts;
  }

  /** The character's Merits & Flaws, for backgrounds whose cost is doubled (Wanted, Known Anathema). */
  public BackgroundExperienceModel(ICoreTraitConfiguration configuration, IExperiencePointCosts experiencePointCosts, IAdditionalModel merits) {
    this(configuration, experiencePointCosts);
    this.merits = merits;
  }

  @Override
  public Integer getValue() {
    return getBackgroundExperience();
  }

  private int getBackgroundExperience() {
    int xpSum = 0;
    for (IDefaultTrait background : configuration.getBackgrounds().getBackgrounds()) {
      int difference = background.getCalculationValue() - background.getCreationValue();
      int factor = ModelBonuses.get(merits, ModelBonuses.DOUBLE_BACKGROUND_PREFIX + background.getType().getId()) > 0 ? 2 : 1;
      xpSum += difference * experiencePointCosts.getBackgroundCost() * factor;
    }
    return xpSum;
  }
}