package net.sf.anathema.character.impl.model.creation.bonus.ability;

import net.sf.anathema.character.generic.template.creation.ICreationPoints;
import net.sf.anathema.character.impl.model.advance.models.AbstractSpendingModel;

public class SpecialtyBonusModel extends AbstractSpendingModel {
  private final IAbilityCostCalculator abilityCalculator;
  private final AttributeSpecialtyCostCalculator attributeCalculator;
  private final ICreationPoints creationPoints;

  public SpecialtyBonusModel(IAbilityCostCalculator abilityCalculator, AttributeSpecialtyCostCalculator attributeCalculator,
                             ICreationPoints creationPoints) {
    super("Abilities", "Specialties");
    this.abilityCalculator = abilityCalculator;
    this.attributeCalculator = attributeCalculator;
    this.creationPoints = creationPoints;
  }

  @Override
  public Integer getValue() {
    return abilityCalculator.getFreeSpecialtyPointsSpent();
  }

  @Override
  public int getSpentBonusPoints() {
    return abilityCalculator.getSpecialtyBonusPointCosts() + attributeCalculator.getBonusPointCosts();
  }

  @Override
  public int getAlotment() {
    return creationPoints.getSpecialtyCreationPoints();
  }
}