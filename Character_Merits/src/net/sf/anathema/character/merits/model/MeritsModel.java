package net.sf.anathema.character.merits.model;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.additionaltemplate.ModelBonuses;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.CharacterOptions;
import net.sf.anathema.character.generic.framework.additionaltemplate.listening.DedicatedCharacterChangeAdapter;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.traits.IGenericTrait;
import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.generic.traits.types.AbilityType;
import net.sf.anathema.character.generic.traits.types.AttributeType;
import net.sf.anathema.character.generic.traits.types.OtherTraitType;
import net.sf.anathema.character.generic.traits.types.VirtueType;
import net.sf.anathema.character.generic.type.ICharacterType;
import net.sf.anathema.character.library.trait.DefaultTrait;
import net.sf.anathema.character.library.trait.IModifiableCapTrait;
import net.sf.anathema.character.library.virtueflaw.presenter.IDescriptiveVirtueFlawModel;
import net.sf.anathema.character.library.trait.favorable.IFavorableTrait;
import net.sf.anathema.lib.control.IChangeListener;
import org.jmock.example.announcer.Announcer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MeritsModel {
  public static final int MAXIMUM_FLAW_POINTS = 10;
  private static final String[] LIMIT_MODEL_IDS = {"Lunar.VirtueFlaw.Template", "SolarVirtueFlaw"};
  private final ICharacterModelContext context;
  private final List<MeritSelection> selections = new ArrayList<>();
  private final Announcer<IChangeListener> control = Announcer.to(IChangeListener.class);
  /** Cap modifiers applied by "fixed cap" Flaws (Disfigured, Barbarian), so they can be recomputed. */
  private final Map<ITraitType, Integer> appliedFixedCaps = new HashMap<>();
  private boolean updatingFixedCaps = false;
  private int appliedLimitModifier = 0;
  private boolean willpowerRangeApplied = false;
  private Integer essenceOriginalMinimum = null;
  private boolean appearanceStartsAtZero = false;
  /** True while the trait-level effects of the selections (caps, favored) are applied to the character. */
  private boolean effectsApplied = false;
  private boolean listeningToOptions = false;

  public MeritsModel(ICharacterModelContext context) {
    this.context = context;
    context.getCharacterListening().addChangeListener(new DedicatedCharacterChangeAdapter() {
      @Override
      public void traitChanged(ITraitType type) {
        updateFixedCaps();
      }

      @Override
      public void experiencedChanged(boolean experienced) {
        updateFixedCaps();
      }

      @Override
      public void casteChanged() {
        restoreFavored();
      }
    });
    // Registered after the core Willpower listening, so Weak-Willed is applied on top of it
    for (VirtueType virtue : VirtueType.values()) {
      IGenericTrait trait = context.getTraitCollection().getTrait(virtue);
      if (trait instanceof net.sf.anathema.character.library.trait.ITrait) {
        ((net.sf.anathema.character.library.trait.ITrait) trait).addCreationPointListener(new net.sf.anathema.lib.control.IIntValueChangedListener() {
          @Override
          public void valueChanged(int newValue) {
            updateWillpowerRange();
          }
        });
      }
    }
  }

  /** Merits & Flaws only exist for the rules while the character option is on; saved entries stay in the file otherwise. */
  public boolean isEnabled() {
    return CharacterOptions.meritsFlawsEnabled(context);
  }

  private List<MeritSelection> active() {
    ensureOptionsListener();
    return isEnabled() ? selections : Collections.<MeritSelection>emptyList();
  }

  private void ensureOptionsListener() {
    if (listeningToOptions) {
      return;
    }
    IAdditionalModel options = context.getAdditionalModel(CharacterOptions.TEMPLATE_ID);
    if (options != null) {
      listeningToOptions = true;
      options.addChangeListener(new IChangeListener() {
        @Override
        public void changeOccurred() {
          syncEffects();
          control.announce().changeOccurred();
        }
      });
    }
  }

  /** Applies or withdraws the trait-level effects when the option is switched, so an off option leaves the character untouched. */
  private void syncEffects() {
    boolean wanted = isEnabled();
    if (wanted == effectsApplied) {
      return;
    }
    effectsApplied = wanted;
    for (MeritSelection selection : new ArrayList<>(selections)) {
      applyEffect(selection, wanted ? 1 : -1);
    }
    updateFixedCaps();
  }

  private int sumOfEffect(String effect, boolean usePoints) {
    int sum = 0;
    for (MeritSelection selection : active()) {
      if (selection.getDefinition().getEffect().equals(effect)) {
        sum += usePoints ? selection.getPoints() : 1;
      }
    }
    return sum;
  }

  /** Creation-only Flaws (Weak-Willed, Weak Essence) change starting traits; taken in play they stay informational. */
  private int sumOfCreationEffect(String effect, boolean usePoints) {
    int sum = 0;
    for (MeritSelection selection : active()) {
      if (!selection.isExperienced() && selection.getDefinition().getEffect().equals(effect)) {
        sum += usePoints ? selection.getPoints() : 1;
      }
    }
    return sum;
  }

  private int maxPointsOfEffect(String effect) {
    int max = 0;
    for (MeritSelection selection : active()) {
      if (selection.getDefinition().getEffect().equals(effect)) {
        max = Math.max(max, selection.getPoints());
      }
    }
    return max;
  }

  /** Greater Curse: the Limit track shrinks by one per point (Scroll of Heroes p. 73); Solar and Lunar Limit tracks only. */
  private void updateLimitCap() {
    int wanted = -Math.min(9, sumOfEffect("GreaterCurse", true));
    if (wanted == appliedLimitModifier) {
      return;
    }
    for (String id : LIMIT_MODEL_IDS) {
      IAdditionalModel model = context.getAdditionalModel(id);
      if (model instanceof IDescriptiveVirtueFlawModel) {
        IModifiableCapTrait limit = ((IDescriptiveVirtueFlawModel) model).getVirtueFlaw().getLimitTrait();
        limit.applyCapModifier(wanted - appliedLimitModifier);
        appliedLimitModifier = wanted;
        return;
      }
    }
  }

  /** Weak-Willed: permanent Willpower (two highest Virtues) reduced by one per two points (p. 72). */
  private void updateWillpowerRange() {
    int reduction = sumOfCreationEffect("WillpowerReduction", true) / 2;
    if (reduction == 0 && !willpowerRangeApplied) {
      return;
    }
    IGenericTrait willpower = context.getTraitCollection().getTrait(OtherTraitType.Willpower);
    if (!(willpower instanceof DefaultTrait)) {
      return;
    }
    int[] values = new int[VirtueType.values().length];
    int index = 0;
    for (VirtueType virtue : VirtueType.values()) {
      IGenericTrait trait = context.getTraitCollection().getTrait(virtue);
      values[index++] = trait instanceof DefaultTrait ? ((DefaultTrait) trait).getCreationValue() : trait.getCurrentValue();
    }
    java.util.Arrays.sort(values);
    int base = values[values.length - 1] + values[values.length - 2];
    DefaultTrait trait = (DefaultTrait) willpower;
    int minimum = Math.max(1, Math.min(base, trait.getMaximalValue()) - reduction);
    int upper = Math.max(minimum, Math.min(Math.max(base, 8), trait.getMaximalValue()) - reduction);
    trait.setModifiedCreationRange(minimum, upper);
    willpowerRangeApplied = reduction > 0;
  }

  /** Weak Essence: starting Essence reduced by one, and it may not be raised with bonus points (p. 74). */
  private void updateEssenceRange() {
    boolean weak = sumOfCreationEffect("WeakEssence", false) > 0;
    IGenericTrait essence = context.getTraitCollection().getTrait(OtherTraitType.Essence);
    if (!(essence instanceof DefaultTrait)) {
      return;
    }
    DefaultTrait trait = (DefaultTrait) essence;
    if (weak && essenceOriginalMinimum == null) {
      // Not getMinimalValue: in play that is the saved, already reduced starting Essence
      essenceOriginalMinimum = trait.getAbsoluteMinValue();
      int start = Math.max(1, essenceOriginalMinimum - 1);
      trait.setModifiedCreationRange(start, start);
    } else if (!weak && essenceOriginalMinimum != null) {
      trait.setModifiedCreationRange(essenceOriginalMinimum, trait.getModifiedMaximalValue());
      essenceOriginalMinimum = null;
    }
  }

  public List<MeritSelection> getSelections() {
    return new ArrayList<>(selections);
  }

  public ICharacterType getCharacterType() {
    return context.getBasicCharacterContext().getCharacterType();
  }

  public boolean isCharacterExperienced() {
    return context.getBasicCharacterContext().isExperienced();
  }

  public void addChangeListener(IChangeListener listener) {
    control.addListener(listener);
  }

  public void add(MeritSelection selection) {
    selections.add(selection);
    ensureOptionsListener();
    if (effectsApplied) {
      applyEffect(selection, 1);
    }
    syncEffects();
    updateFixedCaps();
    control.announce().changeOccurred();
  }

  public void remove(MeritSelection selection) {
    if (selections.remove(selection)) {
      if (effectsApplied) {
        applyEffect(selection, -1);
      }
      updateFixedCaps();
      control.announce().changeOccurred();
    }
  }

  public boolean isTaken(MeritDefinition definition, String choice) {
    for (MeritSelection selection : selections) {
      if (selection.getDefinition() == definition && (choice == null || selection.getChoice().equals(choice))) {
        return true;
      }
    }
    return false;
  }

  /** True if the definition can still be added at all (not taken, or repeatable). */
  public boolean canStillBeAdded(MeritDefinition definition) {
    return definition.isRepeatable() || !isTaken(definition, null);
  }

  // ---- requirements -------------------------------------------------------------------------------------------

  /** Unmet requirements, readable; empty if all checkable requirements are met. */
  public List<String> getUnmetRequirements(MeritDefinition definition, String choice) {
    List<String> unmet = new ArrayList<>();
    String require = definition.getRequire();
    if (require.isEmpty()) {
      return unmet;
    }
    for (String clause : require.split(";")) {
      Boolean met = evaluateClause(clause.trim(), choice);
      if (met != null && !met) {
        unmet.add(clause.trim().replace("|", " or ").replace("Choice", choice == null || choice.isEmpty() ? "[choice]" : choice));
      }
    }
    return unmet;
  }

  private Boolean evaluateClause(String clause, String choice) {
    ICharacterType type = getCharacterType();
    if (clause.equals("exalt")) {
      return type.isExaltType();
    }
    if (clause.startsWith("type=")) {
      for (String id : clause.substring(5).split("\\|")) {
        if (id.equals(type.getId())) {
          return true;
        }
      }
      return false;
    }
    if (clause.startsWith("!type=")) {
      return !clause.substring(6).equals(type.getId());
    }
    Boolean result = null;
    for (String alternative : clause.split("\\|")) {
      Boolean met = evaluateComparison(alternative.trim(), choice);
      if (met != null && met) {
        return true;
      }
      if (met != null) {
        result = false;
      }
    }
    return result;
  }

  private Boolean evaluateComparison(String comparison, String choice) {
    String operator = comparison.contains(">=") ? ">=" : comparison.contains("<=") ? "<=" : "=";
    String[] parts = comparison.split(operator);
    String traitName = parts[0].trim();
    if (traitName.equals("Choice")) {
      traitName = choice;
    }
    ITraitType traitType = findTraitType(traitName);
    if (traitType == null) {
      return null;
    }
    IGenericTrait trait = context.getTraitCollection().getTrait(traitType);
    if (trait == null) {
      return null;
    }
    int value = trait.getCurrentValue();
    int limit = Integer.parseInt(parts[1].trim());
    switch (operator) {
      case ">=":
        return value >= limit;
      case "<=":
        return value <= limit;
      default:
        return value == limit;
    }
  }

  public static ITraitType findTraitType(String name) {
    if (name == null || name.isEmpty()) {
      return null;
    }
    for (AttributeType type : AttributeType.values()) {
      if (type.getId().equals(name)) {
        return type;
      }
    }
    for (AbilityType type : AbilityType.values()) {
      if (type.getId().equals(name)) {
        return type;
      }
    }
    for (VirtueType type : VirtueType.values()) {
      if (type.getId().equals(name)) {
        return type;
      }
    }
    for (OtherTraitType type : OtherTraitType.values()) {
      if (type.getId().equals(name)) {
        return type;
      }
    }
    return null;
  }

  // ---- effects ------------------------------------------------------------------------------------------------

  private void applyEffect(MeritSelection selection, int sign) {
    String effect = selection.getDefinition().getEffect();
    ITraitType chosen = findTraitType(selection.getChoice());
    switch (effect) {
      case "AttributeCap":
      case "VirtueCap":
        if (chosen != null) {
          applyCap(chosen, sign);
        }
        break;
      case "FavoredAbility":
        if (chosen != null) {
          applyFavored(chosen, sign);
        }
        break;
      default:
        // informational, fixed caps (recomputed in updateFixedCaps) or bonuses read on demand
    }
  }

  private void applyCap(ITraitType type, int modifier) {
    IGenericTrait trait = context.getTraitCollection().getTrait(type);
    if (trait instanceof DefaultTrait) {
      ((DefaultTrait) trait).applyCapModifier(modifier);
    }
  }

  private void applyFavored(ITraitType type, int sign) {
    IGenericTrait trait = context.getTraitCollection().getTrait(type);
    if (!(trait instanceof IFavorableTrait)) {
      return;
    }
    IFavorableTrait favorable = (IFavorableTrait) trait;
    if (sign > 0 && !favorable.getFavorization().isCasteOrFavored()) {
      favorable.getFavorization().setFavored(true);
    } else if (sign < 0 && favorable.getFavorization().isFavored()) {
      favorable.getFavorization().setFavored(false);
    }
  }

  /** The Abilities chosen for Extra Favored Ability; each is Favored through the Merit, not through a normal pick. */
  private Set<ITraitType> extraFavoredAbilities() {
    Set<ITraitType> types = new HashSet<>();
    for (MeritSelection selection : active()) {
      ITraitType type = findTraitType(selection.getChoice());
      if (type != null && selection.getDefinition().getEffect().equals("FavoredAbility") && !isCaste(type)) {
        types.add(type);
      }
    }
    return types;
  }

  private boolean isCaste(ITraitType type) {
    IGenericTrait trait = context.getTraitCollection().getTrait(type);
    return trait instanceof IFavorableTrait && ((IFavorableTrait) trait).getFavorization().isCaste();
  }

  /** An Ability that stops being a Caste Ability is again Favored through its Merit. */
  private void restoreFavored() {
    for (ITraitType type : extraFavoredAbilities()) {
      applyFavored(type, 1);
    }
  }

  /** Disfigured fixes Appearance at 1 (at 0 when creating with the 5-point version), Barbarian bans Lore: lower the cap to the target, whatever raised it. */
  private void updateFixedCaps() {
    if (updatingFixedCaps) {
      return;
    }
    syncEffects();
    updatingFixedCaps = true;
    try {
      updateLimitCap();
      updateWillpowerRange();
      updateEssenceRange();
      Map<ITraitType, Integer> targets = new HashMap<>();
      boolean startsAtZero = false;
      for (MeritSelection selection : active()) {
        if (selection.getDefinition().getEffect().equals("AppearanceFixed")) {
          startsAtZero = startsWithoutAppearance(selection);
          targets.put(AttributeType.Appearance, startsAtZero ? 0 : 1);
        }
        if (selection.getDefinition().getEffect().equals("LoreBan")) {
          targets.put(AbilityType.Lore, 0);
        }
      }
      List<ITraitType> types = new ArrayList<>(appliedFixedCaps.keySet());
      for (ITraitType type : targets.keySet()) {
        if (!types.contains(type)) {
          types.add(type);
        }
      }
      for (ITraitType type : types) {
        IGenericTrait trait = context.getTraitCollection().getTrait(type);
        if (!(trait instanceof DefaultTrait)) {
          continue;
        }
        DefaultTrait defaultTrait = (DefaultTrait) trait;
        int applied = appliedFixedCaps.containsKey(type) ? appliedFixedCaps.get(type) : 0;
        int wanted = 0;
        if (targets.containsKey(type)) {
          int maximumWithoutUs = defaultTrait.getModifiedMaximalValue() - defaultTrait.getValueBonus() - applied;
          wanted = Math.min(0, targets.get(type) - maximumWithoutUs);
        }
        if (wanted != applied) {
          defaultTrait.applyCapModifier(wanted - applied);
          appliedFixedCaps.put(type, wanted);
          if (defaultTrait.getCurrentValue() > defaultTrait.getModifiedMaximalValue()) {
            defaultTrait.setCurrentValue(defaultTrait.getModifiedMaximalValue());
          }
        }
      }
      updateAppearanceRange(startsAtZero);
    } finally {
      updatingFixedCaps = false;
    }
  }

  /** The 5-point version of Disfigured, taken at creation (Scroll of Heroes p. 68). */
  private boolean startsWithoutAppearance(MeritSelection selection) {
    return selection.getDefinition().getEffect().equals("AppearanceFixed") && !selection.isExperienced() && selection.getPoints() >= 5;
  }

  private void updateAppearanceRange(boolean startsAtZero) {
    IGenericTrait appearance = context.getTraitCollection().getTrait(AttributeType.Appearance);
    if (startsAtZero == appearanceStartsAtZero || !(appearance instanceof DefaultTrait)) {
      return;
    }
    appearanceStartsAtZero = startsAtZero;
    if (startsAtZero) {
      ((DefaultTrait) appearance).setModifiedCreationRange(0, 0);
    } else {
      ((DefaultTrait) appearance).clearModifiedCreationRange();
    }
  }

  // ---- bonuses read by other modules --------------------------------------------------------------------------

  public int getBonus(String key) {
    if (!isEnabled()) {
      return 0;
    }
    switch (key) {
      case ModelBonuses.LANGUAGE_POINTS:
        return sumOfEffect("LanguagePoints", true);
      case ModelBonuses.PAIN_TOLERANCE: {
        // 3 pts: -1 levels count as -0; 5 pts: -2 levels too; 7 pts: no wound penalty at all (p. 51)
        int points = maxPointsOfEffect("PainTolerance");
        return points >= 7 ? 4 : points >= 5 ? 2 : points >= 3 ? 1 : 0;
      }
      case ModelBonuses.DASH_BONUS:
        return 2 * Math.min(3, sumOfEffect("DashBonus", true));
      case ModelBonuses.JOIN_BATTLE: {
        int bonus = 0;
        for (MeritSelection selection : active()) {
          if (selection.getDefinition().getId().equals("DangerSense")) {
            bonus += 2;
          } else if (selection.getDefinition().getId().equals("ImprovedJoinBattle")) {
            bonus += selection.getPoints();
          }
        }
        return bonus;
      }
      case ModelBonuses.PERSONAL_ESSENCE:
        return sumOfEffect("LegendaryBreeding", false) > 0 ? 6 : 0;
      case ModelBonuses.PERIPHERAL_ESSENCE:
        return sumOfEffect("LegendaryBreeding", false) > 0 ? 11 : 0;
      case ModelBonuses.BEACON_OF_POWER:
        return sumOfEffect("BeaconOfPower", false) > 0 ? 1 : 0;
      case ModelBonuses.SORCERY_FOCUS:
        return sumOfEffect("SorceryFocus", false) > 0 ? 1 : 0;
      case ModelBonuses.LOST_SOCIAL_DOTS:
        for (MeritSelection selection : active()) {
          if (startsWithoutAppearance(selection)) {
            return 1;
          }
        }
        return 0;
      case ModelBonuses.EXTRA_FAVORED_ABILITIES:
        return extraFavoredAbilities().size();
      default:
        if (key.startsWith(ModelBonuses.DOUBLE_BACKGROUND_PREFIX)) {
          String background = key.substring(ModelBonuses.DOUBLE_BACKGROUND_PREFIX.length());
          for (MeritSelection selection : active()) {
            String effect = selection.getDefinition().getEffect();
            if (!effect.startsWith("DoubleBackgrounds:")) {
              continue;
            }
            // Known Anathema does not double background costs for Lunars (p. 76)
            if (selection.getDefinition().getId().equals("KnownAnathema") && "Lunar".equals(getCharacterType().getId())) {
              continue;
            }
            for (String id : effect.substring("DoubleBackgrounds:".length()).split(",")) {
              if (id.equals(background)) {
                return 1;
              }
            }
          }
        }
        return 0;
    }
  }

  // ---- costs --------------------------------------------------------------------------------------------------

  public int getCreationMeritCost() {
    int cost = 0;
    for (MeritSelection selection : active()) {
      if (!selection.isExperienced() && !selection.getDefinition().isFlaw()) {
        cost += selection.getPoints();
      }
    }
    return cost;
  }

  private int getFlawPoints(boolean experienced) {
    int points = 0;
    for (MeritSelection selection : active()) {
      if (selection.isExperienced() == experienced && selection.getDefinition().isFlaw()) {
        points += selection.getPoints();
      }
    }
    return points;
  }

  /** Bonus points granted by Flaws taken at creation, capped at 10 (Scroll of Heroes p. 47). */
  public int getCreationFlawGain() {
    return Math.min(MAXIMUM_FLAW_POINTS, getFlawPoints(false));
  }

  public int getUncappedCreationFlawPoints() {
    return getFlawPoints(false);
  }

  /** Option 3 (p. 49): a Merit acquired in play costs twice its cost in experience. Prodigy lowers ability costs. */
  public int getExperienceCost() {
    int cost = 0;
    for (MeritSelection selection : active()) {
      if (selection.isExperienced() && !selection.getDefinition().isFlaw()) {
        cost += 2 * selection.getPoints();
      }
    }
    return cost - getProdigyDiscount();
  }

  /** Option 3 (p. 49): a Flaw acquired in play grants twice its value, never beyond 10 Flaw points in all. */
  public int getExperienceGain() {
    int room = Math.max(0, MAXIMUM_FLAW_POINTS - getFlawPoints(false));
    return 2 * Math.min(room, getFlawPoints(true));
  }

  /**
   * Prodigy: raising a Favored or Caste Ability costs (rating x 1) instead of the standard (rating x 2 - 1).
   * Only dots bought with experience are concerned; the first dot keeps its cost of 3.
   */
  public int getProdigyDiscount() {
    int discount = 0;
    for (MeritSelection selection : active()) {
      if (!selection.getDefinition().getEffect().equals("Prodigy")) {
        continue;
      }
      ITraitType type = findTraitType(selection.getChoice());
      if (type == null || !context.getTraitCollection().isFavoredOrCasteTrait(type)) {
        continue;
      }
      IGenericTrait trait = context.getTraitCollection().getTrait(type);
      if (!(trait instanceof DefaultTrait)) {
        continue;
      }
      DefaultTrait defaultTrait = (DefaultTrait) trait;
      int from = Math.max(1, defaultTrait.getCreationValue());
      for (int rating = from; rating < defaultTrait.getCurrentValue(); rating++) {
        discount += rating - 1;
      }
    }
    return discount;
  }
}
