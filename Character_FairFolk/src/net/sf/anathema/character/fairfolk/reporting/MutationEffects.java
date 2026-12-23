package net.sf.anathema.character.fairfolk.reporting;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The numbers the mutations of a form change: Attributes, health levels, natural soak, movement and natural attacks.
 * Sources: Exalted p.288-290, Compass of the Wyld p.144-148, Manual of Exalted Power - Lunars p.207-209,
 * Compass of the West p.152, Lands of Creation p.131.
 */
class MutationEffects {

  private final int baseStrength;
  private final int baseDexterity;
  private final int baseStamina;
  private final int baseAppearance;
  private final Set<String> mutations;

  private int strength;
  private int dexterity;
  private int stamina;
  private int appearance;

  MutationEffects(int strength, int dexterity, int stamina, int appearance, Set<String> mutations) {
    this.baseStrength = strength;
    this.baseDexterity = dexterity;
    this.baseStamina = stamina;
    this.baseAppearance = appearance;
    this.mutations = mutations;
    this.strength = strength + bonus("Large", 1) + bonus("Small", -1) + bonus("Huge", 2) + bonus("Giant", 3)
            + bonus("Gargantuan", 4) + bonus("Tiny", -2) + bonus("Miniscule", -3);
    this.stamina = stamina + bonus("Large", 1) + bonus("Small", -1) + bonus("Huge", 2) + bonus("Giant", 3)
            + bonus("Gargantuan", 4) + bonus("Tiny", -1) + bonus("Miniscule", -2) + bonus("StoneBody", 1);
    this.dexterity = dexterity + bonus("Tiny", 1) + bonus("Rotundity", -1) + bonus("StoneBody", -1);
    this.appearance = appearance + bonus("Ugly", -2);
    this.strength = Math.max(1, this.strength);
    this.stamina = Math.max(1, this.stamina);
    this.dexterity = Math.max(1, this.dexterity);
    this.appearance = Math.max(1, this.appearance);
  }

  private boolean has(String id) {
    return mutations.contains(id);
  }

  private int bonus(String id, int value) {
    return has(id) ? value : 0;
  }

  List<String> attributes() {
    List<String> lines = new ArrayList<>();
    change(lines, "Strength", baseStrength, strength);
    change(lines, "Dexterity", baseDexterity, dexterity);
    change(lines, "Stamina", baseStamina, stamina);
    change(lines, "Appearance", baseAppearance, appearance);
    if (has("Atrophy")) {
      lines.add("one Attribute -1 (Atrophy)");
    }
    return lines;
  }

  private void change(List<String> lines, String name, int before, int after) {
    if (before != after) {
      lines.add(name + " " + before + " > " + after);
    }
  }

  List<String> health() {
    int zero = bonus("Large", 1) + bonus("Huge", 1) + bonus("Giant", 1) + bonus("Gargantuan", 2) + bonus("Miniscule", -1)
            + bonus("SupernaturalFortitudeAffliction", 1) + bonus("SupernaturalFortitudeAbomination", 2);
    int one = bonus("Huge", 1) + bonus("Giant", 2) + bonus("Gargantuan", 4) + bonus("Tiny", -1) + bonus("Miniscule", -1)
            + bonus("SupernaturalFortitudePox", 1);
    int two = bonus("Giant", 2) + bonus("Gargantuan", 4) + bonus("Small", -1) + bonus("Tiny", -1) + bonus("Miniscule", -2)
            + bonus("SupernaturalFortitudeBlight", 2);
    List<String> lines = new ArrayList<>();
    levels(lines, "-0", zero);
    levels(lines, "-1", one);
    levels(lines, "-2", two);
    return lines;
  }

  private void levels(List<String> lines, String level, int count) {
    if (count != 0) {
      lines.add((count > 0 ? "+" : "") + count + " x " + level);
    }
  }

  /** Natural soak (bashing / lethal, lethal from half Stamina), shown only if the form changes it. */
  List<String> soak() {
    int armour = bonus("FurFeathersLeavesScales", 1) + bonus("ThickSkin", 2) + bonus("ArmoredHide", 4) + bonus("StoneBody", 6);
    List<String> lines = new ArrayList<>();
    if (armour != 0 || stamina != baseStamina) {
      lines.add((stamina + armour) + "B / " + (stamina / 2 + armour) + "L");
    }
    if (has("Fragile")) {
      lines.add("half of bashing damage becomes lethal");
    }
    return lines;
  }

  List<String> movement() {
    int paces = has("CheetahsPace") ? 6 : has("GazellesPace") ? 4 : has("WolfsPace") ? 2 : 0;
    int running = dexterity + paces + bonus("SerpentsBody", 4);
    int legs = bonus("ExtraArmLegHead", 5);
    int move = running + legs;
    int dash = running + 6 + legs;
    if (has("Tiny")) {
      move = running - 1;
      dash = running + 4;
    }
    if (has("Rotundity")) {
      dash = running + 4;
    }
    if (has("Miniscule")) {
      move = 1;
      dash = running;
    }
    List<String> lines = new ArrayList<>();
    if (move != baseDexterity || dash != baseDexterity + 6) {
      lines.add("Move " + move + ", Dash " + dash + (has("ExtraArmLegHead") ? " (extra legs)" : ""));
    }
    if (paces > 0) {
      lines.add("jumps as Strength " + (strength + paces));
    }
    if (has("Wings")) {
      lines.add("flight " + 2 * dash + " (dive " + 10 * dash + ", climb " + dash + ")");
    }
    if (has("Glider")) {
      lines.add("glide " + 3 * stamina + " (climb " + stamina + ", dive " + 10 * stamina + ")");
    }
    if (has("WallWalking")) {
      lines.add("on walls " + (dexterity + 8));
    }
    if (has("FishBody")) {
      lines.add("swim x4 (tentacles x2), half speed on land");
    }
    if (has("Lame")) {
      lines.add("lame leg");
    }
    return lines;
  }

  /** Damage includes the Strength of the form; kicks are Strength + 3. */
  List<String> attacks() {
    List<String> lines = new ArrayList<>();
    boolean talons = has("TalonsTusksHorns");
    boolean claws = has("Claws") || has("StoneHands");
    boolean quills = has("Quills");
    boolean hooves = has("Hooves") || has("GreatHooves");
    if (talons || claws || quills) {
      int punch = strength + (talons ? 2 : 0) + (quills ? 1 : 0);
      lines.add("Punch " + punch + (talons || claws || quills ? "L" : "B") + (quills ? ", Accuracy +1, Rate 3, +1 to parry" : ""));
    }
    if (talons || claws || hooves) {
      int kick = strength + 3 + (talons ? 2 : 0) + (hooves ? 2 : 0);
      lines.add("Kick " + kick + (talons || claws || has("GreatHooves") ? "L" : "B"));
    }
    if (has("Fangs")) {
      lines.add("Bite " + strength + "L");
    }
    if (has("FrogTongue")) {
      lines.add("Tongue: range 3y, with Dexterity " + (dexterity + 2) + " and Strength " + (strength + 1));
    }
    if (has("ScorpionsTail")) {
      lines.add("Tail: Speed 5, Acc +2, Dmg " + (strength + 2) + "L, Def +2, Rate 2");
    }
    if (has("HideousMaw")) {
      lines.add("Maw: Speed 5, Acc +1, Dmg " + (strength + 5) + "L, Rate 1");
    }
    if (has("SerpentineHair")) {
      lines.add("Hair: Speed 4, Acc +3, Dmg " + (strength + 2) + "L, Def +2, Rate 4, venom");
    }
    if (has("Tentacles")) {
      lines.add("Tentacles: constrict " + (strength + 3) + "B, Dexterity " + Math.max(0, dexterity - 3) + " for fine work");
    }
    if (has("PrehensileBodyHair")) {
      lines.add("Body hair: holds a grapple with Strength " + (strength + 3));
    }
    if (has("DragonsBreath")) {
      lines.add("Breath: " + (stamina) + " + Essence L, range 10y");
    }
    if (has("Toxin")) {
      lines.add("Venom: 5L/action, Toxicity 2, penalty -2");
    }
    return lines;
  }
}
