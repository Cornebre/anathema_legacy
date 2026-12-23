package net.sf.anathema.character.fairfolk.grace;

import net.sf.anathema.character.generic.character.ILimitationContext;
import net.sf.anathema.character.generic.template.ITraitLimitation;
import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.generic.traits.types.GraceType;
import net.sf.anathema.lib.exception.UnreachableCodeReachedException;

/**
 * Limits a Grace to the current value of the trait it is tied to (or to a fixed value for the Heart).
 * The Way (tied to Perception) displays ten dots; the other Graces and the Heart display the same number:
 * five at least, more when any of the four linked Virtues goes beyond them.
 */
public class TraitBasedLimitation implements ITraitLimitation {

  private static final int MINIMUM_DISPLAYED = 5;
  private static final int MINIMUM_DISPLAYED_WAY = 10;
  private final ITraitType limitingType;
  private final int fixedLimit;
  private final int absoluteLimit;
  private final ITraitType[] allLinkedTypes;

  public TraitBasedLimitation(ITraitType limitingType, int absoluteLimit, ITraitType[] allLinkedTypes) {
    this(limitingType, 0, absoluteLimit, allLinkedTypes);
  }

  public TraitBasedLimitation(int fixedLimit, int absoluteLimit, ITraitType[] allLinkedTypes) {
    this(null, fixedLimit, absoluteLimit, allLinkedTypes);
  }

  private TraitBasedLimitation(ITraitType limitingType, int fixedLimit, int absoluteLimit, ITraitType[] allLinkedTypes) {
    this.limitingType = limitingType;
    this.fixedLimit = fixedLimit;
    this.absoluteLimit = absoluteLimit;
    this.allLinkedTypes = allLinkedTypes;
  }

  @Override
  public int getAbsoluteLimit(ILimitationContext limitationContext) {
    ITraitType way = GraceLinks.linkedTrait(GraceType.Way);
    boolean isWay = way.equals(limitingType);
    int displayed = isWay ? MINIMUM_DISPLAYED_WAY : MINIMUM_DISPLAYED;
    for (ITraitType type : allLinkedTypes) {
      if (way.equals(type) == isWay) {
        displayed = Math.max(displayed, limitationContext.getTraitCollection().getTrait(type).getCurrentValue());
      }
    }
    return Math.min(absoluteLimit, displayed);
  }

  @Override
  public int getCurrentMaximum(ILimitationContext limitationContext, boolean modified) {
    if (limitingType == null) {
      return fixedLimit;
    }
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
