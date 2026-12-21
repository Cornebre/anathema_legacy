package net.sf.anathema.character.generic.framework.additionaltemplate.model;

/** Per-character rule options (Miscellaneous > Options). */
public interface ICharacterOptions {
  int DEFAULT_MAXIMUM_OVERDRIVE = 25;
  int DEFAULT_MAXIMUM_BACKGROUND_LEVEL = 5;
  boolean DEFAULT_MAJOR_GRACE_LOCKED = true;

  int getMaximumOverdrive();

  int getMaximumBackgroundLevel();

  /** Merits & Flaws (Scroll of Heroes) are hidden and without effect unless enabled. */
  boolean isMeritsFlawsEnabled();

  /** Mutations are hidden and without effect unless enabled. */
  boolean isMutationsEnabled();
  /** Whether characters of any type may have Graces (Fair Folk characters always do). */
  boolean isGracesEnabled();

  /** Whether a Fair Folk Major Grace is always equal to the Virtue it is tied to (Fair Folk book, p. 92). */
  boolean isMajorGraceLocked();
}
