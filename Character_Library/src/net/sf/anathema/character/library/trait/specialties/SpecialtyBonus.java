package net.sf.anathema.character.library.trait.specialties;

import java.util.ArrayList;
import java.util.List;

/** Specialty dots a Charm grants to one Ability: free, and on top of the usual limit. All Crafts share those of Craft. */
class SpecialtyBonus {

  private final List<SpecialtiesContainer> containers = new ArrayList<>();
  private int creationDots = 0;
  private int dots = 0;

  void addContainer(SpecialtiesContainer container) {
    containers.add(container);
  }

  void removeContainer(SpecialtiesContainer container) {
    containers.remove(container);
  }

  /** Dots granted by Charms learned at creation. */
  int getCreationDots() {
    return creationDots;
  }

  int getDots() {
    return dots;
  }

  int getLimit(SpecialtiesContainer container) {
    int available = dots;
    for (SpecialtiesContainer other : containers) {
      if (other != container) {
        available -= Math.max(0, other.getCurrentDotTotal() - SpecialtiesContainer.ALLOWED_SPECIALTY_COUNT);
      }
    }
    return SpecialtiesContainer.ALLOWED_SPECIALTY_COUNT + Math.max(0, available);
  }

  /** How far the bonus raises the maximum of a single specialty. */
  int getCapModifier() {
    return dots;
  }

  void add(int additionalCreationDots, int additionalDots) {
    int previousCapModifier = getCapModifier();
    creationDots += additionalCreationDots;
    dots += additionalDots;
    for (SpecialtiesContainer container : new ArrayList<>(containers)) {
      container.bonusChanged(additionalDots, getCapModifier() - previousCapModifier);
    }
  }
}
