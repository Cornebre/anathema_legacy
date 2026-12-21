package net.sf.anathema.character.fairfolk.wyld;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;

/** Derived values of shaping combat, read by the PDF sheet. */
public interface IWyldCombatModel extends IAdditionalModel {

  /** Shaping attack dice pool without weapon accuracy. */
  int getShapingPool(ShapingGrace grace);

  /** Base shaping damage without weapon damage. */
  int getBaseDamage(ShapingGrace grace);

  /** Shaping soak (the Willpower part counts as armour). */
  int getShapingSoak(ShapingGrace grace);

  /** Shaping DV without weapon defence. */
  int getShapingDefence(ShapingGrace grace);

  int getHeartDefence();

  /** The channels of the Grace: its rating. */
  int getChannels(ShapingGrace grace);

  /** The shaping health levels of the Grace's track: its Virtue plus the Grace. */
  int getHealthLevels(ShapingGrace grace);

  /** Whether the character has this Grace at all. */
  boolean hasGrace(ShapingGrace grace);
}
