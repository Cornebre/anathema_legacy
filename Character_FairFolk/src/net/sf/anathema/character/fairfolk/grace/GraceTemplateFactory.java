package net.sf.anathema.character.fairfolk.grace;

import net.sf.anathema.character.generic.template.ITraitLimitation;
import net.sf.anathema.character.generic.traits.ITraitTemplate;
import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.generic.traits.types.GraceType;
import net.sf.anathema.character.impl.model.traits.creation.TypedTraitTemplateFactory;

public class GraceTemplateFactory implements TypedTraitTemplateFactory {

  private final int heartRating;

  public GraceTemplateFactory(int heartRating) {
    this.heartRating = heartRating;
  }

  @Override
  public ITraitTemplate create(ITraitType type) {
    final GraceType grace = (GraceType) type;
    if (grace == GraceType.Heart) {
      return GraceTraitTemplate.fixed(heartRating);
    }
    // Way starts at 0 (it is gained in play); the four others start at 1.
    int start = grace == GraceType.Way ? 0 : 1;
    return GraceTraitTemplate.limitedBy(new GraceTraitTemplate.ITraitLimitationSource() {
      @Override
      public ITraitLimitation create() {
        return new TraitBasedLimitation(GraceLinks.linkedTrait(grace), 5);
      }
    }, start);
  }
}
