package net.sf.anathema.character.generic.framework.additionaltemplate.model;

/** Per-character rule options (Miscellaneous > Options). */
public interface ICharacterOptions {
  int DEFAULT_MAXIMUM_OVERDRIVE = 25;
  int DEFAULT_MAXIMUM_BACKGROUND_LEVEL = 5;
  boolean DEFAULT_MAJOR_GRACE_LOCKED = true;

  int DEFAULT_FIRST_ATTRIBUTE_DOT_COST = 5;

  int getMaximumOverdrive();

  /** Experience cost of raising an Attribute from 0, which only commoner Fair Folk can have. */
  int getFirstAttributeDotCost();

  int getMaximumBackgroundLevel();

  /** Merits & Flaws (Scroll of Heroes) are hidden and without effect unless enabled. */
  boolean isMeritsFlawsEnabled();

  /** Mutations are hidden and without effect unless enabled. */
  boolean isMutationsEnabled();

  void setMutationsEnabled(boolean enabled);

  /** Whether characters of any type may have Graces (Fair Folk characters always do). */
  boolean isGracesEnabled();

  /** Whether a non-raksha with Graces may learn Fair Folk Charms whatever the caste (optional rule, Fair Folk book, p. 92). */
  boolean isFairFolkCharmsAllowed();

  /** Whether a non-raksha with Graces pays the experience a raksha would for Fair Folk Charms. */
  boolean isFairFolkCharmCostUsed();

  /** Whether a Fair Folk Major Grace is always equal to the Virtue it is tied to (Fair Folk book, p. 92). */
  boolean isMajorGraceLocked();
}
