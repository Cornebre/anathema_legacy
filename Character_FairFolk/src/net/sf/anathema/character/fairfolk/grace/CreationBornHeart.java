package net.sf.anathema.character.fairfolk.grace;

/** The equivalent Heart Grace of Creation-born: 2, or 3 with Essence 5 or higher. */
public final class CreationBornHeart {
  public static final int MINIMUM = 2;
  public static final int MAXIMUM = 3;
  /** An unshaped raksha has Heart 5. */
  public static final int MAXIMUM_FOR_RAKSHA = 5;

  private CreationBornHeart() {
  }

  public static int forEssence(int essence) {
    return essence >= 5 ? MAXIMUM : MINIMUM;
  }
}
