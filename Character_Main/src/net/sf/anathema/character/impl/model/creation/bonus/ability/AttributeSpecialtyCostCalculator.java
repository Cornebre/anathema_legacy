package net.sf.anathema.character.impl.model.creation.bonus.ability;

import net.sf.anathema.character.generic.template.creation.IGenericSpecialty;
import net.sf.anathema.character.generic.template.experience.AbilityPointCosts;
import net.sf.anathema.character.generic.traits.groups.TraitTypeGroup;
import net.sf.anathema.character.impl.model.creation.bonus.additional.IAdditionalSpecialtyBonusPointManagement;
import net.sf.anathema.character.library.trait.favorable.IFavorableTrait;
import net.sf.anathema.character.model.traits.ICoreTraitConfiguration;

/** Attribute specialties cost as much as those of Abilities, but the free specialties of the creation do not pay for them. */
public class AttributeSpecialtyCostCalculator {

  private final ICoreTraitConfiguration traitConfiguration;
  private final IFavorableTrait[] attributes;
  private final AbilityPointCosts costs;
  private final IAdditionalSpecialtyBonusPointManagement additionalPools;
  private final SpecialtyCalculator calculator;
  private int bonusPointCosts = 0;

  public AttributeSpecialtyCostCalculator(ICoreTraitConfiguration traitConfiguration, AbilityPointCosts costs,
                                          IAdditionalSpecialtyBonusPointManagement additionalPools) {
    this.traitConfiguration = traitConfiguration;
    this.attributes = traitConfiguration.getFavorableTraits(TraitTypeGroup.getAllTraitTypes(traitConfiguration.getAttributeTypeGroups()));
    this.costs = costs;
    this.additionalPools = additionalPools;
    this.calculator = new SpecialtyCalculator(traitConfiguration, 0);
  }

  public void calculateCosts() {
    IGenericSpecialty[] specialties = PaidSpecialties.collect(traitConfiguration.getSpecialtyConfiguration(), attributes);
    bonusPointCosts = calculator.getSpecialtyCosts(specialties);
    additionalPools.spendOn(specialties, costs);
  }

  public int getBonusPointCosts() {
    return bonusPointCosts;
  }
}
