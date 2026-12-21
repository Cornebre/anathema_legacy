package net.sf.anathema.character.merits.model;

/** A Merit or Flaw taken by the character, with its rating and choice. */
public class MeritSelection {
  private final MeritDefinition definition;
  private final int points;
  private final String choice;
  private final boolean experienced;

  public MeritSelection(MeritDefinition definition, int points, String choice, boolean experienced) {
    this.definition = definition;
    this.points = points;
    this.choice = choice == null ? "" : choice;
    this.experienced = experienced;
  }

  public MeritDefinition getDefinition() {
    return definition;
  }

  public int getPoints() {
    return points;
  }

  public String getChoice() {
    return choice;
  }

  /** True when acquired while the character was experienced (paid with XP instead of bonus points). */
  public boolean isExperienced() {
    return experienced;
  }

  public String getDisplayName() {
    return definition.getDisplayName(choice);
  }

  @Override
  public String toString() {
    return getDisplayName() + " (" + points + ")";
  }
}
