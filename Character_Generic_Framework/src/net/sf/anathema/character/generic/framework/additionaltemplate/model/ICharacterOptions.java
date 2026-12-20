package net.sf.anathema.character.generic.framework.additionaltemplate.model;

/** Per-character rule options (Miscellaneous > Options). */
public interface ICharacterOptions {
  int DEFAULT_MAXIMUM_OVERDRIVE = 25;
  int DEFAULT_MAXIMUM_BACKGROUND_LEVEL = 5;

  int getMaximumOverdrive();

  int getMaximumBackgroundLevel();

  /** Whether characters of any type may have Graces (Fair Folk characters always do). */
  boolean isGracesEnabled();
}
