package net.sf.anathema.character.library.trait.specialties;

import net.sf.anathema.character.generic.framework.ITraitReference;
import net.sf.anathema.character.generic.framework.additionaltemplate.listening.ICharacterChangeListener;
import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.library.trait.subtrait.ISubTraitContainer;
import net.sf.anathema.lib.control.IChangeListener;

public interface ISpecialtiesConfiguration {

  SpecialtiesContainer getSpecialtiesContainer(ITraitReference reference);

  ISubTraitContainer getSpecialtiesContainer(ITraitType traitType);

  /**
   * Grants free specialty dots; negative numbers take them back.
   * Those of an Ability go beyond the usual limit, those of an Attribute count towards it and open its specialties.
   */
  void addSpecialtyBonus(ITraitType traitType, int creationDots, int dots);

  /** The dots taken at creation that a bonus learned at creation pays for. */
  int getFreeCreationDots(ITraitType traitType);

  /** The dots taken in play, without those a bonus pays for. */
  int getPaidExperienceDots(ITraitType traitType);

  ITraitReference[] getAllTraits();
  
  ITraitReference[] getAllEligibleTraits();

  void setCurrentTrait(ITraitReference newValue);

  void setCurrentSpecialtyName(String newSpecialtyName);

  void commitSelection();

  void clear();

  boolean isEntryComplete();

  boolean isExperienced();

  void addCharacterChangeListener(ICharacterChangeListener listener);

  void addSelectionChangeListener(IChangeListener listener);

  void addTraitListChangeListener(ITraitReferencesChangeListener listener);
}