package net.sf.anathema.character.generic.type;

import net.sf.anathema.character.generic.template.magic.FavoringTraitType;
import net.sf.anathema.lib.util.Identified;

public interface ICharacterType extends Identified {

  boolean isExaltType();

  boolean isEssenceUser();

  FavoringTraitType getFavoringTraitType();

  /** Dots a Caste trait is forced to have (Fair Folk: 1). */
  default int getCasteTraitMinimum() {
    return 0;
  }

  /** Dots a Favored trait is forced to have (usually 1, Fair Folk: 2). */
  default int getFavoredTraitMinimum() {
    return 1;
  }
}