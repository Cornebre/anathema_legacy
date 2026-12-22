package net.sf.anathema.character.generic.template.experience;

public interface AbilityPointCosts {

  CurrentRatingCosts getAbilityCosts(boolean favored);

  int getDefaultSpecialtyDotsPerPoint();

  int getFavoredSpecialtyDotsPerPoint();
  
  int getMaximumFreeAbilityRank();

  /** Ranks above the free maximum that a Caste Ability may reach without bonus points. */
  default int getCasteFreeRankBonus() {
    return 0;
  }

  /** Ranks above the free maximum that a Favored Ability may reach without bonus points. */
  default int getFavoredFreeRankBonus() {
    return 0;
  }
}