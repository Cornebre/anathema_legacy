package net.sf.anathema.character.equipment.character.model;

import net.sf.anathema.character.generic.equipment.weapon.IArmourStats;
import net.sf.anathema.character.generic.equipment.weapon.IWeaponStats;
import net.sf.anathema.lib.resources.Resources;

public interface IEquipmentPrintModel {
  /** Armour of the sheet's normal list: stats not named "Shaping". */
  IArmourStats[] getPrintArmours();

  /** Armour stats named "Shaping" (soak adds to Willpower for shaping soak); printed on the Wyld page only. */
  IArmourStats[] getPrintShapingArmours();

  IArmourStats getEffectivePrintArmour(Resources resources, int lineCount);

  /** Weapons of the sheet's normal list: attacks without a shaping tag. */
  IWeaponStats[] getPrintWeapons(Resources resources);

  /** Attacks carrying at least one shaping tag (CupShaping ... WayShaping); printed on the Wyld page only. */
  IWeaponStats[] getPrintShapingWeapons(Resources resources);

  boolean isShapingWeapon(IWeaponStats stats);
}