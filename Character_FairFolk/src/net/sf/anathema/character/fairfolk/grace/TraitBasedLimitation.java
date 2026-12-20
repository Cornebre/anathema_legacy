package net.sf.anathema.character.fairfolk.grace;

import net.sf.anathema.character.generic.character.ILimitationContext;
import net.sf.anathema.character.generic.template.ITraitLimitation;
import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.lib.exception.UnreachableCodeReachedException;

/** Limits a trait to the current value of another trait. */
public class TraitBasedLimitation implements ITraitLimitation {

  private static final int MINIMUM_DISPLAYED = 5;
  private final ITraitType limitingType;
  private final int absoluteLimit;

  public TraitBasedLimitation(ITraitType limitingType, int absoluteLimit) {
    this.limitingType = limitingType;
    this.absoluteLimit = absoluteLimit;
  }

  @Override
  public int getAbsoluteLimit(ILimitationContext limitationContext) {
    // at least the usual five dots are shown, more only while the linked trait goes beyond them
    int linked = limitationContext.getTraitCollection().getTrait(limitingType).getCurrentValue();
    return Math.min(absoluteLimit, Math.max(MINIMUM_DISPLAYED, linked));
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
