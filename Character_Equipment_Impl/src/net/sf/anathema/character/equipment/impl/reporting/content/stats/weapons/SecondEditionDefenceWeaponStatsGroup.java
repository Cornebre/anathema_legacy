package net.sf.anathema.character.equipment.impl.reporting.content.stats.weapons;

import net.sf.anathema.character.equipment.character.IEquipmentCharacterDataProvider;
import net.sf.anathema.character.equipment.character.IEquipmentCharacterOptionProvider;
import net.sf.anathema.character.equipment.character.model.IEquipmentStatsOption;
import net.sf.anathema.character.generic.character.IGenericCharacter;
import net.sf.anathema.character.generic.character.IGenericTraitCollection;
import net.sf.anathema.character.generic.equipment.weapon.IWeaponStats;
import net.sf.anathema.character.generic.magic.ICharm;
import net.sf.anathema.character.generic.magic.ICharmData;
import net.sf.anathema.character.generic.traits.types.AbilityType;
import net.sf.anathema.character.generic.traits.types.AttributeType;
import net.sf.anathema.lib.resources.Resources;

public class SecondEditionDefenceWeaponStatsGroup extends AbstractDefenceWeaponStatsGroup {

  private final IEquipmentCharacterDataProvider provider;
  private IEquipmentCharacterOptionProvider optionProvider;

  public SecondEditionDefenceWeaponStatsGroup(Resources resources, IGenericCharacter character,
                                              IGenericTraitCollection traitCollection,
                                              IEquipmentCharacterDataProvider provider,
                                              IEquipmentCharacterOptionProvider optionProvider) {
    super(resources, character, traitCollection);
    this.provider = provider;
    this.optionProvider = optionProvider;
  }

  @Override
  protected int getDefenceValue(IWeaponStats weapon) {
    IGenericTraitCollection traitCollection = getTraitCollection();
    double finalValue = calculateFinalValue(weapon.getDefence() + getOptionModifiers(weapon),
            traitCollection.getTrait(AttributeType.Dexterity), traitCollection.getTrait(weapon.getTraitType()));
    boolean isMortal = !getCharacter().getTemplate().getTemplateType().getCharacterType().isEssenceUser();
    if (isMortal) {
      finalValue = Math.floor(finalValue / 2);
    } else {
      finalValue = Math.ceil(finalValue / 2);
    }
    return (int) finalValue + getCharmParryBonus(weapon);
  }

  /** Permanent Parry DV bonuses of learned charms (attribute ParryBonus, value = bonus), for Melee and Martial Arts parries. */
  private int getCharmParryBonus(IWeaponStats weapon) {
    if (!AbilityType.Melee.equals(weapon.getTraitType()) && !AbilityType.MartialArts.equals(weapon.getTraitType())) {
      return 0;
    }
    int bonus = 0;
    for (ICharm charm : getCharacter().getLearnedCharms()) {
      String value = charm.getAttributeValue(ICharmData.PARRY_BONUS_ATTRIBUTE);
      if (value != null) {
        bonus += Integer.parseInt(value);
      }
    }
    return bonus;
  }

  private int getOptionModifiers(IWeaponStats stats) {
    if (provider == null) return 0;
    int mod = 0;
    for (IEquipmentStatsOption option : optionProvider.getEnabledStatOptions(stats))
      mod += option.getDefenseModifier();
    return mod;
  }
}
