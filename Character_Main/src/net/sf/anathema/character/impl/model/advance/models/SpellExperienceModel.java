package net.sf.anathema.character.impl.model.advance.models;

import net.sf.anathema.character.generic.additionaltemplate.ModelBonuses;
import net.sf.anathema.character.generic.IBasicCharacterData;
import net.sf.anathema.character.generic.magic.ISpell;
import net.sf.anathema.character.impl.model.advance.IPointCostCalculator;
import net.sf.anathema.character.model.ICharacter;
import net.sf.anathema.character.model.traits.ICoreTraitConfiguration;

public class SpellExperienceModel extends AbstractIntegerValueModel {
  private final ICharacter character;
  private final IPointCostCalculator calculator;
  private final IBasicCharacterData basicCharacter;
  private final ICoreTraitConfiguration traitConfiguration;

  public SpellExperienceModel(ICharacter character, IPointCostCalculator calculator, IBasicCharacterData basicCharacter,
                              ICoreTraitConfiguration traitConfiguration) {
    super("Experience", "Spells");
    this.character = character;
    this.calculator = calculator;
    this.basicCharacter = basicCharacter;
    this.traitConfiguration = traitConfiguration;
  }

  @Override
  public Integer getValue() {
    return getSpellCosts();
  }

  private int getSpellCosts() {
    int experienceCosts = 0;
    for (ISpell spell : character.getSpells().getLearnedSpells(true)) {
      if (!character.getSpells().isLearnedOnCreation(spell)) {
        int cost = calculator.getSpellCosts(spell, basicCharacter, traitConfiguration);
        // Sorcery Focus Merit halves spell costs (Scroll of Heroes p. 63)
        if (ModelBonuses.get(character.getExtendedConfiguration().getAdditionalModel(ModelBonuses.MERITS_AND_FLAWS),
                ModelBonuses.SORCERY_FOCUS) > 0) {
          cost = (cost + 1) / 2;
        }
        experienceCosts += cost;
      }
    }
    return experienceCosts;
  }
}