package net.sf.anathema.character.equipment;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Craftsmanship of a mundane weapon or armour (Exalted 2nd ed. pp. 364-365) plus the gossamer enchantment
 * (Graceful Wicked Masques p. 194). Bonuses are chosen by the player within the budget of the level.
 */
public class ItemQuality {

  public enum Level {Mundane, Fine, Exceptional, Perfect}

  /** Weapon characteristics first, then armour characteristics. Mobility and Fatigue are reductions of the penalty. */
  public enum Bonus {
    Accuracy, Damage, Defence, Rate, Range, Soak, Mobility, Fatigue;

    public boolean isWeapon() {
      return ordinal() <= Range.ordinal();
    }
  }

  private Level level = Level.Mundane;
  private boolean gossamer;
  private final Map<Bonus, Integer> picks = new EnumMap<>(Bonus.class);
  private final Set<Bonus> gossamerPicks = EnumSet.noneOf(Bonus.class);

  public ItemQuality copy() {
    ItemQuality copy = new ItemQuality();
    copy.level = level;
    copy.gossamer = gossamer;
    copy.picks.putAll(picks);
    copy.gossamerPicks.addAll(gossamerPicks);
    return copy;
  }

  public void copyFrom(ItemQuality other) {
    level = other.level;
    gossamer = other.gossamer;
    picks.clear();
    picks.putAll(other.picks);
    gossamerPicks.clear();
    gossamerPicks.addAll(other.gossamerPicks);
  }

  public boolean isPlain() {
    return level == Level.Mundane && !gossamer;
  }

  public Level getLevel() {
    return level;
  }

  public void setLevel(Level level) {
    this.level = level;
    picks.clear();
  }

  public boolean isGossamer() {
    return gossamer;
  }

  public void setGossamer(boolean gossamer) {
    this.gossamer = gossamer;
    if (!gossamer) {
      gossamerPicks.clear();
    }
  }

  /** Characteristic improved by the player's choice (0, 1 or 2). */
  public int getPick(Bonus bonus) {
    Integer value = picks.get(bonus);
    return value == null ? 0 : value;
  }

  public boolean isGossamerPick(Bonus bonus) {
    return gossamerPicks.contains(bonus);
  }

  /** Number of +1 and +2 choices the level allows for weapons or armour. */
  public int getAllowedOnes(boolean weapon) {
    switch (level) {
      case Fine:
        return weapon ? 1 : 0;
      case Exceptional:
        return weapon ? 3 : 2;
      case Perfect:
        return 2;
      default:
        return 0;
    }
  }

  public int getAllowedTwos(boolean weapon) {
    return weapon && level == Level.Perfect ? 1 : 0;
  }

  public boolean isAllowed(Bonus bonus, int value) {
    if (value == 0) {
      return true;
    }
    if (level == Level.Mundane || level == Level.Fine && !bonus.isWeapon()) {
      return false;
    }
    if (bonus == Bonus.Rate && (level == Level.Fine || value == 2)) {
      return false;
    }
    return value == 1 || value == 2 && getAllowedTwos(bonus.isWeapon()) > 0;
  }

  /** Sets a choice; returns false (and changes nothing) if it breaks the budget of the level. */
  public boolean setPick(Bonus bonus, int value) {
    if (!isAllowed(bonus, value)) {
      return false;
    }
    Integer previous = picks.get(bonus);
    if (value == 0) {
      picks.remove(bonus);
      return true;
    }
    picks.put(bonus, value);
    if (count(bonus.isWeapon(), 1) > getAllowedOnes(bonus.isWeapon())
            || count(bonus.isWeapon(), 2) > getAllowedTwos(bonus.isWeapon())) {
      if (previous == null) {
        picks.remove(bonus);
      } else {
        picks.put(bonus, previous);
      }
      return false;
    }
    return true;
  }

  private int count(boolean weapon, int value) {
    int count = 0;
    for (Map.Entry<Bonus, Integer> entry : picks.entrySet()) {
      if (entry.getKey().isWeapon() == weapon && entry.getValue() == value) {
        count++;
      }
    }
    return count;
  }

  /** Gossamer weapons add +1 to two of Accuracy, Damage, Defence or Rate. */
  public boolean setGossamerPick(Bonus bonus, boolean selected) {
    if (!selected) {
      gossamerPicks.remove(bonus);
      return true;
    }
    if (!gossamer || bonus.ordinal() > Bonus.Rate.ordinal() || gossamerPicks.size() >= 2) {
      return false;
    }
    gossamerPicks.add(bonus);
    return true;
  }

  /** Total improvement of a characteristic, from level, choices and gossamer. */
  public int getBonus(Bonus bonus) {
    int total = getPick(bonus) + (gossamerPicks.contains(bonus) ? 1 : 0);
    if (level == Level.Fine && bonus == Bonus.Soak) {
      total++;
    }
    if (level == Level.Perfect && (bonus == Bonus.Mobility || bonus == Bonus.Fatigue)) {
      total++;
    }
    return total;
  }

  /** Gossamer armour has no mobility or fatigue penalty. */
  public boolean removesArmourPenalties() {
    return gossamer;
  }
}
