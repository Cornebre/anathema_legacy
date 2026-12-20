package net.sf.anathema.character.fairfolk.grace;

import net.sf.anathema.character.generic.character.ILimitationContext;
import net.sf.anathema.character.generic.impl.traits.AbstractTraitTemplate;
import net.sf.anathema.character.generic.impl.traits.limitation.StaticTraitLimitation;
import net.sf.anathema.character.generic.template.ITraitLimitation;
import net.sf.anathema.character.generic.traits.LowerableState;

public class GraceTraitTemplate extends AbstractTraitTemplate {

  private final int minimum;
  private final ITraitLimitation limitation;

  /** A Grace bounded by another trait. It starts at the given value. */
  public static GraceTraitTemplate limitedBy(ITraitLimitationSource source, int startValue) {
    return new GraceTraitTemplate(0, startValue, source.create());
  }

  /** The Heart Grace: fixed at a value by the template, never bought. */
  public static GraceTraitTemplate fixed(int value) {
    return new GraceTraitTemplate(value, value, new StaticTraitLimitation(value));
  }

  /** A Grace derived from other traits and set by the program, never by the player. */
  public static GraceTraitTemplate derived(int minimum, int maximum) {
    return new GraceTraitTemplate(minimum, minimum, new StaticTraitLimitation(maximum));
  }

  /** Like derived, with a custom limitation. */
  public static GraceTraitTemplate derived(int minimum, ITraitLimitation limitation) {
    return new GraceTraitTemplate(minimum, minimum, limitation);
  }

  private GraceTraitTemplate(int minimum, int startValue, ITraitLimitation limitation) {
    super(startValue, LowerableState.Default, startValue);
    this.minimum = minimum;
    this.limitation = limitation;
  }

  @Override
  public int getMinimumValue(ILimitationContext limitationContext) {
    return minimum;
  }

  @Override
  public ITraitLimitation getLimitation() {
    return limitation;
  }

  public interface ITraitLimitationSource {
    ITraitLimitation create();
  }
}
