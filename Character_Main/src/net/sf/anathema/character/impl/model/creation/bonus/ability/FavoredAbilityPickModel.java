package net.sf.anathema.character.impl.model.creation.bonus.ability;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.additionaltemplate.ModelBonuses;
import net.sf.anathema.character.generic.template.creation.ICreationPoints;
import net.sf.anathema.character.impl.model.advance.models.AbstractSpendingModel;
import net.sf.anathema.character.library.trait.IFavorableTraitCostCalculator;

public class FavoredAbilityPickModel extends AbstractSpendingModel {

  private final IFavorableTraitCostCalculator abilityCalculator;
  private final ICreationPoints creationPoints;
  private final IAdditionalModel merits;

  public FavoredAbilityPickModel(IFavorableTraitCostCalculator abilityCalculator, ICreationPoints creationPoints, IAdditionalModel merits) {
    super("Abilities", "FavoredPick");
    this.abilityCalculator = abilityCalculator;
    this.creationPoints = creationPoints;
    this.merits = merits;
  }

  @Override
  public int getSpentBonusPoints() {
    return 0;
  }

  @Override
  public Integer getValue() {
    return abilityCalculator.getFavoredPicksSpent();
  }

  @Override
  public int getAlotment() {
    return creationPoints.getAbilityCreationPoints().getFavorableTraitCount()
            + ModelBonuses.get(merits, ModelBonuses.EXTRA_FAVORED_ABILITIES);
  }
}