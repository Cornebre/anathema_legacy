package net.sf.anathema.character.fairfolk.wyld;

import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.generic.traits.types.AbilityType;
import net.sf.anathema.character.generic.traits.types.AttributeType;
import net.sf.anathema.character.generic.traits.types.GraceType;
import net.sf.anathema.character.generic.traits.types.VirtueType;

/** The Graces of shaping combat with the traits their attacks, soak and health use (Graceful Wicked Masques, ch. 5). */
public enum ShapingGrace {
  Cup(GraceType.Cup, VirtueType.Compassion, AttributeType.Manipulation, AttributeType.Manipulation, AttributeType.Manipulation, AttributeType.Appearance,
          AbilityType.Investigation, AbilityType.Larceny, AbilityType.Medicine, AbilityType.Performance, AbilityType.Stealth),
  Ring(GraceType.Ring, VirtueType.Temperance, AttributeType.Intelligence, AttributeType.Intelligence, AttributeType.Perception, AttributeType.Wits,
          AbilityType.Bureaucracy, AbilityType.Craft, AbilityType.Integrity, AbilityType.Lore, AbilityType.Resistance),
  Staff(GraceType.Staff, VirtueType.Conviction, AttributeType.Intelligence, AttributeType.Intelligence, AttributeType.Charisma, AttributeType.Appearance,
          AbilityType.Linguistics, AbilityType.Occult, AbilityType.Ride, AbilityType.Socialize, AbilityType.Thrown),
  Sword(GraceType.Sword, VirtueType.Valor, AttributeType.Dexterity, AttributeType.Dexterity, AttributeType.Strength, AttributeType.Stamina,
          AbilityType.Archery, AbilityType.MartialArts, AbilityType.Melee, AbilityType.Presence, AbilityType.War),
  /** Errata, ch. 9 (p. 66): the Way has no Virtue; its health track is Willpower / 2 (down) + Way. */
  Way(GraceType.Way, null, AttributeType.Perception, AttributeType.Dexterity, AttributeType.Wits, AttributeType.Wits,
          AbilityType.Integrity, AbilityType.Linguistics, AbilityType.Sail, AbilityType.Stealth, AbilityType.Survival);

  private final GraceType grace;
  private final VirtueType virtue;
  private final ITraitType attackAttribute;
  private final ITraitType defenceAttribute;
  private final ITraitType damageAttribute;
  private final ITraitType soakAttribute;
  private final ITraitType[] abilities;

  ShapingGrace(GraceType grace, VirtueType virtue, ITraitType attackAttribute, ITraitType defenceAttribute, ITraitType damageAttribute, ITraitType soakAttribute,
               ITraitType... abilities) {
    this.grace = grace;
    this.virtue = virtue;
    this.attackAttribute = attackAttribute;
    this.defenceAttribute = defenceAttribute;
    this.damageAttribute = damageAttribute;
    this.soakAttribute = soakAttribute;
    this.abilities = abilities;
  }

  /** The Attributes a basic shaping action of this Grace may use (Graceful Wicked Masques ch. 5, Errata for the Way). */
  public ITraitType[] getShapingAttributes() {
    switch (this) {
      case Cup:
        return new ITraitType[]{AttributeType.Charisma, AttributeType.Manipulation, AttributeType.Appearance};
      case Ring:
      case Way:
        return new ITraitType[]{AttributeType.Perception, AttributeType.Intelligence, AttributeType.Wits};
      case Staff:
        return new ITraitType[]{AttributeType.Charisma, AttributeType.Appearance, AttributeType.Intelligence};
      default:
        return new ITraitType[]{AttributeType.Strength, AttributeType.Dexterity, AttributeType.Stamina};
    }
  }

  public GraceType getGrace() {
    return grace;
  }

  /** The Virtue of the health track; null for the Way. */
  public VirtueType getVirtue() {
    return virtue;
  }

  /** Attribute of the shaping DV. */
  public ITraitType getDefenceAttribute() {
    return defenceAttribute;
  }

  /** Attribute of the attack pool. */
  public ITraitType getAttackAttribute() {
    return attackAttribute;
  }

  public ITraitType getDamageAttribute() {
    return damageAttribute;
  }

  public ITraitType getSoakAttribute() {
    return soakAttribute;
  }

  /** The Abilities of the caste group this Grace shapes with. */
  public ITraitType[] getAbilities() {
    return abilities;
  }
}
