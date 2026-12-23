package net.sf.anathema.character.impl.model.creation.bonus.ability;

import net.sf.anathema.character.generic.template.creation.IGenericSpecialty;
import net.sf.anathema.character.library.trait.favorable.IFavorableTrait;
import net.sf.anathema.character.library.trait.specialties.ISpecialtiesConfiguration;
import net.sf.anathema.character.library.trait.subtrait.ISubTrait;

import java.util.ArrayList;
import java.util.List;

/** The specialty dots taken at creation, one entry per dot, without those a Charm gives for free. */
final class PaidSpecialties {

  static IGenericSpecialty[] collect(ISpecialtiesConfiguration configuration, IFavorableTrait[] traits) {
    List<IGenericSpecialty> specialties = new ArrayList<>();
    for (IFavorableTrait trait : traits) {
      int dots = -configuration.getFreeCreationDots(trait.getType());
      for (ISubTrait specialty : configuration.getSpecialtiesContainer(trait.getType()).getSubTraits()) {
        dots += specialty.getCalculationValue();
      }
      for (int index = 0; index < dots; index++) {
        specialties.add(new GenericSpecialty(trait));
      }
    }
    return specialties.toArray(new IGenericSpecialty[specialties.size()]);
  }

  private PaidSpecialties() {
    // static methods only
  }
}
