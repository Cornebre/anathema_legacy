package net.sf.anathema.character.generic.additionaltemplate;

/** Null-safe reading of bonuses from an additional model that may or may not be a bonus source. */
public final class ModelBonuses {
  public static final String MERITS_AND_FLAWS = "MeritsAndFlaws";

  public static final String PAIN_TOLERANCE = "PainTolerance";
  public static final String LANGUAGE_POINTS = "LanguagePoints";
  public static final String DASH_BONUS = "DashBonus";
  public static final String JOIN_BATTLE = "JoinBattle";
  public static final String PERSONAL_ESSENCE = "PersonalEssence";
  public static final String PERIPHERAL_ESSENCE = "PeripheralEssence";
  public static final String BEACON_OF_POWER = "BeaconOfPower";
  public static final String SORCERY_FOCUS = "SorceryFocus";
  /** Number of Abilities that are Favored beyond the picks of the template. */
  public static final String EXTRA_FAVORED_ABILITIES = "ExtraFavoredAbilities";
  /** Free dots the character cannot spend on Social Attributes at creation. */
  public static final String LOST_SOCIAL_DOTS = "LostSocialDots";
  public static final String LIMIT_REDUCTION = "LimitReduction";
  public static final String DOUBLE_BACKGROUND_PREFIX = "DoubleBackground:";

  private ModelBonuses() {
  }

  public static int get(IAdditionalModel model, String key) {
    return model instanceof IModelBonusSource ? ((IModelBonusSource) model).getBonus(key) : 0;
  }
}
