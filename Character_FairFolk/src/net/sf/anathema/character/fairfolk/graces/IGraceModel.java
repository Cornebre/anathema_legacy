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

  /** Opens or closes a Grace opened in play. */
  void setFeedingGrace(ITraitType grace, boolean feeding);

  /** Feeding Graces opened after creation: the stored state for the persister. */
  boolean isOpenedFeedingGrace(ITraitType grace);

  boolean isCreationFeedingStored(ITraitType grace);

  void restoreFeeding(ITraitType grace, boolean creationFeeding, boolean opened);

  void setMajorGrace(ITraitType grace, boolean major);

  /** A Fair Folk whose Heart rose can take a further Major Grace while playing. */
  boolean canAddMajorInPlay(ITraitType grace);

  /** The highest Heart the character can have now: Heart 4 needs 200+ experience. */
  int getHeartCap();

  /** A noble chooses five Caste Abilities out of the ten of his two castes. */
  boolean offersCasteAbilityChoice();

  java.util.List<? extends ITraitType> getCasteAbilityCandidates();

  boolean isCasteAbilityChosen(ITraitType ability);

  boolean canChooseCasteAbility(ITraitType ability);

  void setCasteAbilityChosen(ITraitType ability, boolean chosen);

  /** The stored choice, null while the ascendant caste's Abilities are used. */
  String getStoredCasteAbilities();

  void restoreCasteAbilities(String abilities);

  /** Only noble Fair Folk can invert their nature. */
  boolean offersInversion();

  /** A noble with two Major Graces can swap the ascendant and the shadowed Grace. */
  boolean canInvert();

  void invert();

  net.sf.anathema.character.rebuild.ICharacterRebuilder getRebuilder();

  boolean canBecomeNoble();

  net.sf.anathema.character.generic.traits.types.GraceType getCommonerGrace();

  net.sf.anathema.character.fairfolk.caste.FairFolkCaste getCasteOfGrace(net.sf.anathema.character.generic.traits.types.GraceType grace);

  java.util.List<net.sf.anathema.character.generic.traits.ITraitType> getAbilities();

  boolean isFavoredAbility(net.sf.anathema.character.generic.traits.ITraitType ability);

  boolean isAbilityOfCaste(net.sf.anathema.character.generic.traits.ITraitType ability,
                           net.sf.anathema.character.fairfolk.caste.FairFolkCaste commoner);
}
