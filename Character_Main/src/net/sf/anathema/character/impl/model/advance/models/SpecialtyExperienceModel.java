package net.sf.anathema.character.impl.model.advance.models;

import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.generic.traits.groups.TraitTypeGroup;
import net.sf.anathema.character.impl.model.advance.IPointCostCalculator;
import net.sf.anathema.character.library.trait.favorable.IFavorableTrait;
import net.sf.anathema.character.library.trait.specialties.ISpecialtiesConfiguration;
import net.sf.anathema.character.model.traits.ICoreTraitConfiguration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SpecialtyExperienceModel extends AbstractIntegerValueModel {

  private final IPointCostCalculator calculator;
  private final ICoreTraitConfiguration configuration;

  public SpecialtyExperienceModel(ICoreTraitConfiguration configuration, IPointCostCalculator calculator) {
    super("Experience", "Specialties");
    this.configuration = configuration;
    this.calculator = calculator;
  }

  @Override
  public Integer getValue() {
    return getSpecialtyCosts();
  }

  private int getSpecialtyCosts() {
    int experienceCosts = 0;
    ISpecialtiesConfiguration specialtyConfiguration = configuration.getSpecialtyConfiguration();
    for (ITraitType type : getAllTypes()) {
      IFavorableTrait trait = configuration.getFavorableTrait(type);
      experienceCosts += specialtyConfiguration.getPaidExperienceDots(type) * calculator.getSpecialtyCosts(trait.getFavorization().isCasteOrFavored());
    }
    return experienceCosts;
  }

  private List<ITraitType> getAllTypes() {
    List<ITraitType> types = new ArrayList<>();
    Collections.addAll(types, TraitTypeGroup.getAllTraitTypes(configuration.getAbilityTypeGroups()));
    Collections.addAll(types, TraitTypeGroup.getAllTraitTypes(configuration.getAttributeTypeGroups()));
    return types;
  }
}