package net.sf.anathema.character.fairfolk.graces;

import net.sf.anathema.character.impl.model.advance.models.AbstractSpendingModel;

/** "Major Graces x/y" line of the Abilities part of the creation overview. */
public class MajorGraceOverviewModel extends AbstractSpendingModel {

  private final IGraceModel model;

  public MajorGraceOverviewModel(IGraceModel model) {
    super("Abilities", "MajorGraces");
    this.model = model;
  }

  @Override
  public int getSpentBonusPoints() {
    return 0;
  }

  @Override
  public Integer getValue() {
    return model.getChosenMajorGraces();
  }

  @Override
  public int getAlotment() {
    return model.getMajorGraceCount();
  }
}
