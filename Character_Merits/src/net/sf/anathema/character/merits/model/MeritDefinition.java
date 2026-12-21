package net.sf.anathema.character.merits.model;

import net.sf.anathema.character.generic.type.ICharacterType;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** One Merit or Flaw of the Scroll of Heroes, as read from data/merits/*.xml. */
public class MeritDefinition {
  public enum Choice {
    None, Attribute, Ability, Virtue, Text
  }

  private final String id;
  private final String name;
  private final boolean flaw;
  private final String category;
  private final String cost;
  private final Map<String, String> typeCosts = new LinkedHashMap<>();
  private final Choice choice;
  private final boolean repeatable;
  private final String effect;
  private final String require;
  private final String page;

  public MeritDefinition(String id, String name, boolean flaw, String category, String cost, Choice choice, boolean repeatable,
                         String effect, String require, String page) {
    this.id = id;
    this.name = name;
    this.flaw = flaw;
    this.category = category;
    this.cost = cost;
    this.choice = choice;
    this.repeatable = repeatable;
    this.effect = effect == null ? "" : effect;
    this.require = require == null ? "" : require;
    this.page = page;
  }

  void addTypeCost(String type, String value) {
    typeCosts.put(type, value);
  }

  public String getId() {
    return id;
  }

  public boolean isFlaw() {
    return flaw;
  }

  public String getCategory() {
    return category;
  }

  public Choice getChoice() {
    return choice;
  }

  public boolean isRepeatable() {
    return repeatable;
  }

  public String getEffect() {
    return effect;
  }

  public String getRequire() {
    return require;
  }

  public String getPage() {
    return page;
  }

  public String getBaseName() {
    return name.replace("[Choice]", "[" + choice.name() + "]");
  }

  public String getDisplayName(String chosen) {
    if (chosen == null || chosen.isEmpty()) {
      return getBaseName();
    }
    if (name.contains("[Choice]")) {
      return name.replace("[Choice]", chosen);
    }
    return name + " (" + chosen + ")";
  }

  public String getCostSpec(ICharacterType type) {
    if (type != null && typeCosts.containsKey(type.getId())) {
      return typeCosts.get(type.getId());
    }
    if (type != null && type.isExaltType() && typeCosts.containsKey("Exalt")) {
      return typeCosts.get("Exalt");
    }
    return cost;
  }

  public int[] getCostOptions(ICharacterType type) {
    String spec = getCostSpec(type);
    List<Integer> values = new ArrayList<>();
    for (String part : spec.split(",")) {
      part = part.trim();
      if (part.contains("-")) {
        String[] bounds = part.split("-");
        int low = Integer.parseInt(bounds[0].trim());
        int high = Integer.parseInt(bounds[1].trim());
        for (int i = low; i <= high; i++) {
          values.add(i);
        }
      } else {
        values.add(Integer.parseInt(part));
      }
    }
    int[] result = new int[values.size()];
    for (int i = 0; i < result.length; i++) {
      result[i] = values.get(i);
    }
    return result;
  }

  public String getTypeLabel() {
    return category + (flaw ? " Flaw" : " Merit");
  }
}
