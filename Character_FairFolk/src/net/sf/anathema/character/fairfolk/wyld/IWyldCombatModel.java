package net.sf.anathema.character.fairfolk.wyld;

import net.sf.anathema.character.generic.traits.types.GraceType;
import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;

/** Derived values of shaping combat, read by the PDF sheet. */
public interface IWyldCombatModel extends IAdditionalModel {

  /** Raksha always take part in shaping combat, others only while their Graces option is on. */
  boolean isActive();

  /** Shaping attack dice pool without weapon accuracy. */
  int getShapingPool(ShapingGrace grace);

  /** Final DV of a shaping attack: (Attribute + highest Ability + weapon defence) / 2, rounded up. */
  int getShapingDefence(ShapingGrace grace, int weaponDefence);

  /** Basic shaping action: best allowed Attribute + highest Ability of the Grace. */
  int getShapingRoll(ShapingGrace grace);

  /** Entanglement dice pool (Errata/ch. 5) without accuracy, or -1 for the Ring, which has none. */
  int getEntanglementPool(ShapingGrace grace);

  /** Ring-shaping survey of the waypoints: Perception + Awareness. */
  int getSurveyPool();

  /** Staff-shaping hiding from a survey: Intelligence + Stealth. */
  int getHidePool();

  /** Ring-shaping slide of the waypoints along Creation's edge: Intelligence + Craft (-2 external penalty). */
  int getSlidePool();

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

  /** The theoretical maximum of a health track: highest Virtue (7) or Willpower / 2 (Way) plus the highest Grace. */
  int getHealthMaximum(ShapingGrace grace);

  /** Rating of any of the six Graces (Heart and Way included). */
  int getGraceRating(net.sf.anathema.character.generic.traits.types.GraceType grace);

  /** Dots to print for a Grace: ten for the Way; for the others five, or the highest of their four Virtue caps. */
  int getDisplayMaximum(GraceType grace);

  /** Join Shaping Battle dice pool: the sum of the feeding (Major) Graces. */
  int getJoinShapingBattle();

  /** Whether the character has this Grace at all. */
  boolean hasGrace(ShapingGrace grace);
}
