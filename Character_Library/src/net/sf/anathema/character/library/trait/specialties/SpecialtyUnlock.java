package net.sf.anathema.character.library.trait.specialties;

/** Attributes only have specialties once a Charm grants a free one, which counts towards the usual limit. */
class SpecialtyUnlock extends SpecialtyBonus {

  @Override
  int getLimit(SpecialtiesContainer container) {
    return getDots() > 0 ? SpecialtiesContainer.ALLOWED_SPECIALTY_COUNT : 0;
  }

  @Override
  int getCapModifier() {
    return 0;
  }
}
