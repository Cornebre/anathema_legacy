package net.sf.anathema.character.fairfolk.grace;

import net.sf.anathema.character.generic.template.magic.FavoringTraitType;
import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.generic.traits.types.AbilityType;
import net.sf.anathema.character.generic.traits.types.GraceType;

public class GraceFavoringType implements FavoringTraitType {
  @Override
  public GraceType[] getTraitTypesForGenericCharms() {
    return GraceLinks.PURCHASABLE;
  }

  @Override
  public ITraitType getSpellFavoringType() {
    return AbilityType.Occult;
  }

  @Override
  public String getId() {
    return "GraceType";
  }

  @Override
  public boolean equals(Object obj) {
    return obj instanceof GraceFavoringType;
  }

  @Override
  public int hashCode() {
    return 9;
  }
}
