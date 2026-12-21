package net.sf.anathema.character.fairfolk.charms;

import net.sf.anathema.character.generic.traits.ITraitType;

import java.util.ArrayList;
import java.util.List;

/** A Fair Folk charm. Not an engine Charm: Fair Folk charms have their own rules, costs and forms. */
public class RakshaCharm {

  /** Waking or Dreaming (or any other named form) with its own stats, kept as display text for now. */
  public static class Form {
    public final String id;
    public final String cost;
    public final String type;
    public final String duration;

    public Form(String id, String cost, String type, String duration) {
      this.id = id;
      this.cost = cost;
      this.type = type;
      this.duration = duration;
    }
  }

  public static class TraitRequirement {
    public final ITraitType trait;
    public final int value;

    public TraitRequirement(ITraitType trait, int value) {
      this.trait = trait;
      this.value = value;
    }
  }

  private final String id;
  private final String group;
  private final List<TraitRequirement> traits = new ArrayList<>();
  private final List<String> charmPrerequisites = new ArrayList<>();
  private final List<Form> forms = new ArrayList<>();

  public RakshaCharm(String id, String group) {
    this.id = id;
    this.group = group;
  }

  public String getId() {
    return id;
  }

  /** The tree the charm is shown in (the Grace it belongs to). */
  public String getGroup() {
    return group;
  }

  public List<TraitRequirement> getTraitRequirements() {
    return traits;
  }

  public List<String> getCharmPrerequisites() {
    return charmPrerequisites;
  }

  public List<Form> getForms() {
    return forms;
  }
}
