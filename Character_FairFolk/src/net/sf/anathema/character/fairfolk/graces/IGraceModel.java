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

  /** Whether the Grace feeds the character: the Major Graces while creating, then those plus the ones opened later. */
  boolean isFeedingGrace(ITraitType grace);

  /** Feeding Graces from character creation cannot be changed in play. */
  boolean isCreationFeedingGrace(ITraitType grace);

  boolean canAddFeedingGrace(ITraitType grace);

  /** Opens or closes a Grace opened in play. A commoner's second feeding Grace is also Major and costs 20 experience points. */
  void setFeedingGrace(ITraitType grace, boolean feeding);

  /** Feeding Graces opened after creation: the stored state for the persister. */
  boolean isOpenedFeedingGrace(ITraitType grace);

  boolean isCreationFeedingStored(ITraitType grace);

  int getFeedingExperienceCost(ITraitType grace);

  void restoreFeeding(ITraitType grace, boolean creationFeeding, boolean opened, int experienceCost);

  void setMajorGrace(ITraitType grace, boolean major);

  /** A Fair Folk whose Heart rose can take a further Major Grace while playing. */
  boolean canAddMajorInPlay(ITraitType grace);

  /** Only noble Fair Folk can invert their nature. */
  boolean offersInversion();

  /** A noble with two Major Graces can swap the ascendant and the shadowed Grace. */
  boolean canInvert();

  void invert();
}
