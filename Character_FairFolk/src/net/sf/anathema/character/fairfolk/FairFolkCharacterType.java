package net.sf.anathema.character.fairfolk;

import net.sf.anathema.character.fairfolk.grace.GraceFavoringType;
import net.sf.anathema.character.generic.template.ITemplateType;
import net.sf.anathema.character.generic.template.magic.FavoringTraitType;
import net.sf.anathema.character.generic.type.CharacterType;
import net.sf.anathema.character.generic.type.ICharacterType;
import net.sf.anathema.initialization.reflections.Weight;

@CharacterType
@Weight(weight = 9)
public class FairFolkCharacterType implements ICharacterType {

  public static final String ID = "FairFolk";
  public static final String FAE_BLOODED = "FaeBlooded";

  /** Fae-Blooded are filed with the Fair Folk, but are Creation-born half-mortals: raksha rules skip them. */
  public static boolean isRaksha(ITemplateType template) {
    return ID.equals(template.getCharacterType().getId()) && !FAE_BLOODED.equals(template.getSubType().getId());
  }

  @Override
  public boolean isExaltType() {
    return false;
  }

  @Override
  public boolean isEssenceUser() {
    return true;
  }

  @Override
  public FavoringTraitType getFavoringTraitType() {
    return new GraceFavoringType();
  }

  @Override
  public int getCasteTraitMinimum() {
    return 1;
  }

  @Override
  public int getFavoredTraitMinimum() {
    return 2;
  }

  @Override
  public String getId() {
    return ID;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof FairFolkCharacterType;
  }

  @Override
  public int hashCode() {
    return 9;
  }
}
