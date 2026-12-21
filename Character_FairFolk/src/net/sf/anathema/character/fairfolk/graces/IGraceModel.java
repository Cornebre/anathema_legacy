package net.sf.anathema.character.fairfolk.graces;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.library.trait.IFavorableDefaultTrait;

public interface IGraceModel extends IAdditionalModel {

  IFavorableDefaultTrait[] getAllGraces();

  ICharacterModelContext getContext();

  int getMajorGraceCount();

  int getChosenMajorGraces();

  boolean isMajorGrace(ITraitType grace);

  void setMajorGrace(ITraitType grace, boolean major);

  /** A Fair Folk whose Heart rose can take a further Major Grace while playing. */
  boolean canAddMajorInPlay(ITraitType grace);

  /** Only noble Fair Folk can invert their nature. */
  boolean offersInversion();

  /** A noble with two Major Graces can swap the ascendant and the shadowed Grace. */
  boolean canInvert();

  void invert();
}
