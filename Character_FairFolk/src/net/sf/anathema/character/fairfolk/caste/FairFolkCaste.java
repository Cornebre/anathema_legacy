package net.sf.anathema.character.fairfolk.caste;

import net.sf.anathema.character.generic.caste.ICasteType;

import java.util.ArrayList;
import java.util.List;

/** Commoner castes (one per Grace) and noble castes (ascendant and shadowed commoner caste). */
public enum FairFolkCaste implements ICasteType {

  Diplomat, Entertainer, Warrior, Worker,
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
  Strategos("Worker", "Warrior");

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

  public boolean isNoble() {
    return ascendant != null;
  }

  public static FairFolkCaste[] commonerValues() {
    return new FairFolkCaste[]{Diplomat, Entertainer, Warrior, Worker};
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

  /** The noble castes combining the two commoner castes, ascendant one first. */
  public static List<FairFolkCaste> noblesOf(FairFolkCaste first, FairFolkCaste second) {
    List<FairFolkCaste> result = new ArrayList<>();
    for (FairFolkCaste caste : nobleValues()) {
      if (caste.ascendant.equals(first.name()) && caste.shadowed.equals(second.name())) {
        result.add(0, caste);
      } else if (caste.ascendant.equals(second.name()) && caste.shadowed.equals(first.name())) {
        result.add(caste);
      }
    }
    return result;
  }
}
