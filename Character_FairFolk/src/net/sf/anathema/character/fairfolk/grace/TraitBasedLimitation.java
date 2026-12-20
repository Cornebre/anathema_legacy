package net.sf.anathema.character.fairfolk.grace;

import net.sf.anathema.character.generic.character.ILimitationContext;
import net.sf.anathema.character.generic.template.ITraitLimitation;
import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.lib.exception.UnreachableCodeReachedException;

/** Limits a trait to the current value of another trait. */
public class TraitBasedLimitation implements ITraitLimitation {

  private final ITraitType limitingType;
  private final int absoluteLimit;

  public TraitBasedLimitation(ITraitType limitingType, int absoluteLimit) {
    this.limitingType = limitingType;
    this.absoluteLimit = absoluteLimit;
  }

  @Override
  public int getAbsoluteLimit(ILimitationContext limitationContext) {
    return absoluteLimit;
  }

  @Override
  public int getCurrentMaximum(ILimitationContext limitationContext, boolean modified) {
    return limitationContext.getTraitCollection().getTrait(limitingType).getCurrentValue();
  }

  @Override
  public TraitBasedLimitation clone() {
    try {
      return (TraitBasedLimitation) super.clone();
    } catch (CloneNotSupportedException e) {
      throw new UnreachableCodeReachedException(e);
    }
  }
}
