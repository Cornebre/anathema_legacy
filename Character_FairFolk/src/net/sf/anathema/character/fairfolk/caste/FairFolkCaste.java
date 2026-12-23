package net.sf.anathema.character.fairfolk.caste;

import net.sf.anathema.character.generic.caste.ICasteType;

import java.util.ArrayList;
import java.util.List;

/** Commoner castes (one per Grace) and noble castes (ascendant and shadowed commoner caste). */
public enum FairFolkCaste implements ICasteType {

  Diplomat, Entertainer, Warrior, Worker, Guide,
  Courtier("Diplomat", "Entertainer"),
  ImperialRaksha("Diplomat", "Warrior"),
  Scribe("Diplomat", "Worker"),
  Luminary("Entertainer", "Diplomat"),
  Eshu("Entertainer", "Warrior"),
  OrnamentalRaksha("Entertainer", "Worker"),
  Anarch("Warrior", "Diplomat"),
  Xia("Warrior", "Entertainer"),
  Cataphract("Warrior", "Worker"),
  Panjandrum("Worker", "Diplomat"),
  Artisan("Worker", "Entertainer"),
  Strategos("Worker", "Warrior"),
  Harbinger("Way", "Diplomat"),
  Vagabond("Way", "Entertainer"),
  Nomad("Way", "Warrior"),
  Ferryman("Way", "Worker"),
  Herald("Diplomat", "Way"),
  Skald("Entertainer", "Way"),
  Dragoon("Warrior", "Way"),
  Attendant("Worker", "Way");

  private final String ascendant;
  private final String shadowed;

  FairFolkCaste() {
    this(null, null);
  }

  FairFolkCaste(String ascendant, String shadowed) {
    this.ascendant = ascendant;
    this.shadowed = shadowed;
  }

  @Override
  public String getId() {
    return name();
  }

  /** The commoner caste of the ascendant Grace, or null for commoner castes. */
  public FairFolkCaste ascendantCommoner() {
    return commonerOf(ascendant);
  }

  /** The commoner caste of the shadowed Grace, or null for commoner castes. */
  public FairFolkCaste shadowedCommoner() {
    return commonerOf(shadowed);
  }

  private static FairFolkCaste commonerOf(String grace) {
    if (grace == null) {
      return null;
    }
    return "Way".equals(grace) ? Guide : valueOf(grace);
  }

  public boolean isNoble() {
    return ascendant != null;
  }

  public boolean involves(FairFolkCaste commoner) {
    String grace = commoner == Guide ? "Way" : commoner.name();
    return grace.equals(ascendant) || grace.equals(shadowed);
  }

  /** The noble caste with ascendant and shadowed Grace swapped, or null for commoner castes. */
  public FairFolkCaste inverse() {
    for (FairFolkCaste caste : nobleValues()) {
      if (isNoble() && caste.ascendant.equals(shadowed) && caste.shadowed.equals(ascendant)) {
        return caste;
      }
    }
    return null;
  }

  public static FairFolkCaste[] commonerValues() {
    return new FairFolkCaste[]{Diplomat, Entertainer, Warrior, Worker, Guide};
  }

  public static FairFolkCaste[] nobleValues() {
    List<FairFolkCaste> result = new ArrayList<>();
    for (FairFolkCaste caste : values()) {
      if (caste.isNoble()) {
        result.add(caste);
      }
    }
    return result.toArray(new FairFolkCaste[result.size()]);
  }

  private static String graceName(FairFolkCaste commoner) {
    return commoner == Guide ? "Way" : commoner.name();
  }

  /** The noble castes combining the two commoner castes, ascendant one first. */
  public static List<FairFolkCaste> noblesOf(FairFolkCaste first, FairFolkCaste second) {
    List<FairFolkCaste> result = new ArrayList<>();
    for (FairFolkCaste caste : nobleValues()) {
      if (caste.ascendant.equals(graceName(first)) && caste.shadowed.equals(graceName(second))) {
        result.add(0, caste);
      } else if (caste.ascendant.equals(graceName(second)) && caste.shadowed.equals(graceName(first))) {
        result.add(caste);
      }
    }
    return result;
  }
}
