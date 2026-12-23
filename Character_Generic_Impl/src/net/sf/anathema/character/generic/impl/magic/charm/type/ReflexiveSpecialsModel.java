package net.sf.anathema.character.generic.impl.magic.charm.type;

import net.sf.anathema.character.generic.magic.charms.type.IReflexiveSpecialsModel;

public class ReflexiveSpecialsModel implements IReflexiveSpecialsModel {

  private final Integer primaryStep;
  private final Integer secondaryStep;
  private final boolean orPermanent;

  public ReflexiveSpecialsModel(Integer primaryStep, Integer secondaryStep) {
    this(primaryStep, secondaryStep, false);
  }

  public ReflexiveSpecialsModel(Integer primaryStep, Integer secondaryStep, boolean orPermanent) {
    this.primaryStep = primaryStep;
    this.secondaryStep = secondaryStep;
    this.orPermanent = orPermanent;
  }

  @Override
  public Integer getPrimaryStep() {
    return primaryStep;
  }

  @Override
  public Integer getSecondaryStep() {
    return secondaryStep;
  }

  @Override
  public boolean isSplitEnabled() {
    return secondaryStep != null;
  }

  @Override
  public boolean isOrPermanent() {
    return orPermanent;
  }
}