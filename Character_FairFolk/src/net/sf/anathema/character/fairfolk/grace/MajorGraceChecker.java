package net.sf.anathema.character.fairfolk.grace;

import net.sf.anathema.character.generic.traits.types.GraceType;
import net.sf.anathema.character.library.trait.favorable.IFavorableTrait;
import net.sf.anathema.character.library.trait.favorable.IIncrementChecker;
import net.sf.anathema.character.library.trait.visitor.IDefaultTrait;
import net.sf.anathema.character.model.traits.ICoreTraitConfiguration;

/** One Major Grace, or two for a Fair Folk with Heart 3 or more. */
public class MajorGraceChecker implements IIncrementChecker {

  private final ICoreTraitConfiguration configuration;
  private final boolean fairFolk;

  public MajorGraceChecker(ICoreTraitConfiguration configuration, boolean fairFolk) {
    this.configuration = configuration;
    this.fairFolk = fairFolk;
  }

  public static int maximum(int heart, boolean fairFolk) {
    return fairFolk && heart >= 3 ? 2 : 1;
  }

  @Override
  public boolean isValidIncrement(int increment) {
    int count = 0;
    for (IFavorableTrait trait : configuration.getFavorableTraits(GraceLinks.PURCHASABLE)) {
      if (trait.getFavorization().isFavored()) {
        count++;
      }
    }
    IDefaultTrait heart = (IDefaultTrait) configuration.getFavorableTrait(GraceType.Heart);
    return count + increment <= maximum(heart.getCurrentValue(), fairFolk);
  }
}
