package net.sf.anathema.character.impl.model.creation.bonus.attribute;

import net.sf.anathema.character.generic.template.points.AttributeGroupPriority;
import net.sf.anathema.character.impl.model.advance.models.AbstractSpendingModel;

public class AttributeBonusModel extends AbstractSpendingModel {
  private final AttributeCostCalculator attributeCalculator;
  private final AttributeGroupPriority priority;

  public AttributeBonusModel(AttributeCostCalculator attributeCalculator, AttributeGroupPriority priority) {
    super("Attributes", priority.getId());
    this.attributeCalculator = attributeCalculator;
    this.priority = priority;
  }

  @Override
  public int getSpentBonusPoints() {
    return attributeCalculator.getAttributePoints(priority).getBonusPointsSpent();
  }

  @Override
  public Integer getValue() {
    return attributeCalculator.getAttributePoints(priority).getDotsSpent();
  }

  @Override
  public int getAlotment() {
    return attributeCalculator.getAttributePoints(priority).getPointsToSpend();
  }
}
