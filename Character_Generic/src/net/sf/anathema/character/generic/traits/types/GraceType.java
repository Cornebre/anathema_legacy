package net.sf.anathema.character.generic.traits.types;

import net.sf.anathema.character.generic.traits.ITraitType;

/** The Graces of the Fair Folk (raksha). Cup, Ring, Staff and Sword are tied to a Virtue, Way to Perception. */
public enum GraceType implements ITraitType {
  Cup, Ring, Staff, Sword, Way, Heart;

  @Override
  public String getId() {
    return name();
  }

  @Override
  public void accept(ITraitTypeVisitor visitor) {
    visitor.visitCustomTraitType(this);
  }

  @Override
  public String toString() {
    return getId();
  }
}
