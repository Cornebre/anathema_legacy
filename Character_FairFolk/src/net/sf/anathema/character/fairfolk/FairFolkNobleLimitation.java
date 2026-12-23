package net.sf.anathema.character.fairfolk;

import net.sf.anathema.character.generic.character.ILimitationContext;
import net.sf.anathema.character.generic.template.ITraitLimitation;
import net.sf.anathema.character.generic.traits.types.OtherTraitType;
import net.sf.anathema.lib.exception.UnreachableCodeReachedException;

/** A noble's Attributes and Abilities: up to 7 or Essence, the higher of the two. Named in the noble trait template. */
public class FairFolkNobleLimitation implements ITraitLimitation {

  private static final int MINIMUM_CAP = 7;

  @Override
  public int getAbsoluteLimit(ILimitationContext limitationContext) {
    return Math.max(limitationContext.getEssenceLimitation().getAbsoluteLimit(limitationContext), MINIMUM_CAP);
  }

  @Override
  public int getCurrentMaximum(ILimitationContext limitationContext, boolean modified) {
    int essence = Math.min(limitationContext.getTraitCollection().getTrait(OtherTraitType.Essence).getCurrentValue(),
            limitationContext.getEssenceCap(modified));
    return Math.min(getAbsoluteLimit(limitationContext), Math.max(essence, MINIMUM_CAP));
  }

  @Override
  public FairFolkNobleLimitation clone() {
    try {
      return (FairFolkNobleLimitation) super.clone();
    } catch (CloneNotSupportedException e) {
      throw new UnreachableCodeReachedException(e);
    }
  }
}
