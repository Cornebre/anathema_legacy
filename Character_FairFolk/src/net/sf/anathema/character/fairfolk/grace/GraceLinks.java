package net.sf.anathema.character.fairfolk.grace;

import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.generic.traits.types.AttributeType;
import net.sf.anathema.character.generic.traits.types.GraceType;
import net.sf.anathema.character.generic.traits.types.VirtueType;

/** The trait each Grace is tied to: its rating can never exceed it, and a Major Grace equals it. */
public class GraceLinks {

  /** Graces a player can buy and favor. Heart is fixed by the template. */
  public static final GraceType[] PURCHASABLE = {GraceType.Cup, GraceType.Ring, GraceType.Staff, GraceType.Sword, GraceType.Way};

  public static ITraitType linkedTrait(GraceType grace) {
    switch (grace) {
      case Cup:
        return VirtueType.Compassion;
      case Ring:
        return VirtueType.Temperance;
      case Staff:
        return VirtueType.Conviction;
      case Sword:
        return VirtueType.Valor;
      case Way:
        return AttributeType.Perception;
      default:
        return null;
    }
  }
}
