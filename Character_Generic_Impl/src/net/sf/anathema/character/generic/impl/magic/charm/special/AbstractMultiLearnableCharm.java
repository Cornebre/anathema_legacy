package net.sf.anathema.character.generic.impl.magic.charm.special;

import net.sf.anathema.character.generic.magic.charms.special.IMultiLearnableCharm;
import net.sf.anathema.character.generic.magic.charms.special.ISpecialCharmVisitor;
import net.sf.anathema.character.generic.magic.charms.special.LearnRangeContext;

public abstract class AbstractMultiLearnableCharm implements IMultiLearnableCharm {

  private final String charmId;
  private int repurchaseExperienceCost = -1;

  public AbstractMultiLearnableCharm(String charmId) {
    this.charmId = charmId;
  }

  @Override
  public final String getCharmId() {
    return charmId;
  }

  @Override
  public void accept(ISpecialCharmVisitor visitor) {
    visitor.visitMultiLearnableCharm(this);
  }

  public void setRepurchaseExperienceCost(int repurchaseExperienceCost) {
    this.repurchaseExperienceCost = repurchaseExperienceCost;
  }

  @Override
  public int getRepurchaseExperienceCost() {
    return repurchaseExperienceCost;
  }

  @Override
  public int getMinimumLearnCount(LearnRangeContext learnRangeContext) {
    return 1;
  }
}