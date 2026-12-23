package net.sf.anathema.character.impl.model.charm;

import net.sf.anathema.character.generic.magic.ICharm;
import net.sf.anathema.character.generic.magic.ICharmData;
import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.generic.traits.types.AttributeType;
import net.sf.anathema.character.library.trait.specialties.ISpecialtiesConfiguration;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Opens the specialties of the Attributes whose Charm with the attribute AttributeSpecialties is learned. */
class AttributeSpecialtyGrants {

  private Set<ITraitType> grantedAtCreation = new HashSet<>();
  private Set<ITraitType> granted = new HashSet<>();

  void update(ISpecialtiesConfiguration specialties, ICharm[] creationCharms, ICharm[] allCharms) {
    Set<ITraitType> previousAtCreation = grantedAtCreation;
    Set<ITraitType> previous = granted;
    //remembered first: a change of the specialties leads back here
    grantedAtCreation = getAttributes(creationCharms);
    granted = getAttributes(allCharms);
    Set<ITraitType> currentAtCreation = grantedAtCreation;
    Set<ITraitType> current = granted;
    for (AttributeType attribute : AttributeType.values()) {
      int creationDots = count(currentAtCreation, attribute) - count(previousAtCreation, attribute);
      int dots = count(current, attribute) - count(previous, attribute);
      if (creationDots != 0 || dots != 0) {
        specialties.addSpecialtyBonus(attribute, creationDots, dots);
      }
    }
  }

  private Set<ITraitType> getAttributes(ICharm[] charms) {
    List<AttributeType> attributes = Arrays.asList(AttributeType.values());
    Set<ITraitType> types = new HashSet<>();
    for (ICharm charm : charms) {
      if (charm.hasAttribute(ICharmData.ATTRIBUTE_SPECIALTIES_ATTRIBUTE) && attributes.contains(charm.getPrimaryTraitType())) {
        types.add(charm.getPrimaryTraitType());
      }
    }
    return types;
  }

  private int count(Set<ITraitType> attributes, ITraitType attribute) {
    return attributes.contains(attribute) ? 1 : 0;
  }
}
