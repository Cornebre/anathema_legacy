package net.sf.anathema.character.fairfolk.grace;

import net.sf.anathema.character.generic.template.ITraitLimitation;
import net.sf.anathema.character.generic.traits.ITraitTemplate;
import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.generic.traits.types.GraceType;
import net.sf.anathema.character.impl.model.traits.creation.TypedTraitTemplateFactory;

public class GraceTemplateFactory implements TypedTraitTemplateFactory {

  private final int heartRating;
  private final boolean fairFolk;

  public GraceTemplateFactory(int heartRating, boolean fairFolk) {
    this.heartRating = heartRating;
    this.fairFolk = fairFolk;
  }

  /** Virtues can rise to 7 and Perception even higher; a Grace never exceeds the trait it is tied to. */
  public static final int MAXIMUM_RATING = 12;

  private static ITraitType[] linkedTypes() {
    ITraitType[] types = new ITraitType[GraceLinks.PURCHASABLE.length];
    for (int i = 0; i < types.length; i++) {
      types[i] = GraceLinks.linkedTrait(GraceLinks.PURCHASABLE[i]);
    }
    return types;
  }

  @Override
  public ITraitTemplate create(ITraitType type) {
    final GraceType grace = (GraceType) type;
    if (grace == GraceType.Heart) {
      if (!fairFolk) {
        return GraceTraitTemplate.derived(CreationBornHeart.MINIMUM, CreationBornHeart.MAXIMUM);
      }
      return GraceTraitTemplate.derived(heartRating, new TraitBasedLimitation(CreationBornHeart.MAXIMUM_FOR_RAKSHA, MAXIMUM_RATING, linkedTypes()));
    }
    // Raksha start with 1 dot in every Grace but the Way (gained in play); Creation-born start without Graces.
    int start = fairFolk && grace != GraceType.Way ? 1 : 0;
    return GraceTraitTemplate.limitedBy(new GraceTraitTemplate.ITraitLimitationSource() {
      @Override
      public ITraitLimitation create() {
        return new TraitBasedLimitation(GraceLinks.linkedTrait(grace), MAXIMUM_RATING, linkedTypes());
      }
    }, start);
  }
}
