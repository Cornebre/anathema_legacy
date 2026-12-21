package net.sf.anathema.character.fairfolk.charms;

import net.sf.anathema.character.impl.model.advance.models.AbstractSpendingModel;

/** "Raksha Charms x/y" in the Charms part of the creation overview. */
public class RakshaCharmOverviewModel extends AbstractSpendingModel {

  private final IRakshaCharmModel model;

  public RakshaCharmOverviewModel(IRakshaCharmModel model) {
    super("Charms", "RakshaCharms");
    this.model = model;
  }

  @Override
  public int getSpentBonusPoints() {
    return 0;
  }

  @Override
  public Integer getValue() {
    return model.getCharmCount();
  }

  @Override
  public int getAlotment() {
    return model.getCharmAllotment();
  }
}
