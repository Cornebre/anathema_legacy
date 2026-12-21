package net.sf.anathema.character.fairfolk.wyld;

import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.generic.traits.types.AbilityType;
import net.sf.anathema.character.generic.traits.types.AttributeType;

/** The five shaping Graces with the traits their shaping attack and defence use (Graceful Wicked Masques, ch. 5). */
public enum ShapingGrace {
  Cup(AttributeType.Manipulation, AttributeType.Manipulation, AbilityType.Investigation, AbilityType.Larceny, AbilityType.Medicine, AbilityType.Performance, AbilityType.Stealth),
  Ring(AttributeType.Intelligence, AttributeType.Intelligence, AbilityType.Bureaucracy, AbilityType.Craft, AbilityType.Integrity, AbilityType.Lore, AbilityType.Resistance),
  Staff(AttributeType.Intelligence, AttributeType.Intelligence, AbilityType.Linguistics, AbilityType.Occult, AbilityType.Ride, AbilityType.Socialize, AbilityType.Thrown),
  Sword(AttributeType.Dexterity, AttributeType.Dexterity, AbilityType.Archery, AbilityType.MartialArts, AbilityType.Melee, AbilityType.Presence, AbilityType.War),
  Heart(null, null);

  private final ITraitType attackAttribute;
  private final ITraitType defenceAttribute;
  private final ITraitType[] abilities;

  ShapingGrace(ITraitType attackAttribute, ITraitType defenceAttribute, ITraitType... abilities) {
    this.attackAttribute = attackAttribute;
    this.defenceAttribute = defenceAttribute;
    this.abilities = abilities;
  }

  public boolean canAttack() {
    return attackAttribute != null;
  }

  public ITraitType getAttackAttribute() {
    return attackAttribute;
  }

  public ITraitType getDefenceAttribute() {
    return defenceAttribute;
  }

  public ITraitType[] getAbilities() {
    return abilities;
  }
}
