package net.sf.anathema.character.equipment.impl.character.model.print;

import net.sf.anathema.character.equipment.character.model.IEquipmentItem;
import net.sf.anathema.character.equipment.character.model.IEquipmentItemCollection;
import net.sf.anathema.character.equipment.character.model.IEquipmentPrintModel;
import net.sf.anathema.character.equipment.impl.character.model.natural.EffectiveArmour;
import net.sf.anathema.character.generic.equipment.weapon.IArmourStats;
import net.sf.anathema.character.generic.equipment.weapon.IEquipmentStats;
import net.sf.anathema.character.generic.equipment.weapon.IWeaponStats;
import net.sf.anathema.lib.resources.Resources;

import java.util.ArrayList;
import java.util.List;

public class EquipmentPrintModel implements IEquipmentPrintModel {

  private final IEquipmentItemCollection collection;
  private final IArmourStats naturalArmour;

  public EquipmentPrintModel(IEquipmentItemCollection collection, IArmourStats naturalArmour) {
    this.collection = collection;
    this.naturalArmour = naturalArmour;
  }

  @Override
  public IArmourStats[] getPrintArmours() {
    List<IArmourStats> printStats = getNaturalArmourList();
    printStats.addAll(getPrintedArmours(false));
    return printStats.toArray(new IArmourStats[printStats.size()]);
  }

  @Override
  public IArmourStats[] getPrintShapingArmours() {
    List<IArmourStats> printStats = getPrintedArmours(true);
    return printStats.toArray(new IArmourStats[printStats.size()]);
  }

  /** Armour stats are told apart before the print decoration renames them: shaping armour is the stat named "Shaping". */
  private List<IArmourStats> getPrintedArmours(boolean shaping) {
    ArmourStatsDecorationFactory factory = new ArmourStatsDecorationFactory();
    List<IArmourStats> printStats = new ArrayList<>();
    for (IEquipmentItem item : collection.getEquipmentItems()) {
      for (IArmourStats stats : getPrintedStats(item, IArmourStats.class)) {
        boolean isShaping = stats.getName() != null && "Shaping".equals(stats.getName().getId());
        if (isShaping == shaping) {
          printStats.add(factory.createRenamedPrintDecoration(item, stats));
        }
      }
    }
    return printStats;
  }

  private List<IArmourStats> getNaturalArmourList() {
    List<IArmourStats> printStats = new ArrayList<>();
    printStats.add(naturalArmour);
    return printStats;
  }

  @Override
  public IWeaponStats[] getPrintWeapons(Resources resources) {
    List<IWeaponStats> printStats = getNaturalWeaponList();
    for (IWeaponStats stats : getPrintEquipmentList(IWeaponStats.class, new WeaponStatsDecorationFactory(resources))) {
      if (!isShapingWeapon(stats)) {
        printStats.add(stats);
      }
    }
    return printStats.toArray(new IWeaponStats[printStats.size()]);
  }

  @Override
  public IWeaponStats[] getPrintShapingWeapons(Resources resources) {
    List<IWeaponStats> printStats = new ArrayList<>();
    for (IWeaponStats stats : getPrintEquipmentList(IWeaponStats.class, new WeaponStatsDecorationFactory(resources))) {
      if (isShapingWeapon(stats)) {
        printStats.add(stats);
      }
    }
    return printStats.toArray(new IWeaponStats[printStats.size()]);
  }

  @Override
  public boolean isShapingWeapon(IWeaponStats stats) {
    for (net.sf.anathema.lib.util.Identified tag : stats.getTags()) {
      if (tag.getId().endsWith("Shaping")) {
        return true;
      }
    }
    return false;
  }

  private List<IWeaponStats> getNaturalWeaponList() {
    List<IWeaponStats> printStats = new ArrayList<>();
    for (IEquipmentItem item : collection.getNaturalWeapons()) {
      printStats.addAll(getPrintedStats(item, IWeaponStats.class));
    }
    return printStats;
  }

  private <K extends IEquipmentStats> List<K> getPrintEquipmentList(
      Class<K> printedClass,
      IEquipmentStatsDecorationFactory<K> factory) {
    List<K> printStats = new ArrayList<>();
    for (IEquipmentItem item : collection.getEquipmentItems()) {
      for (K stats : getPrintedStats(item, printedClass)) {
        printStats.add(factory.createRenamedPrintDecoration(item, stats));
      }
    }
    return printStats;
  }

  @SuppressWarnings("unchecked")
  private <K> List<K> getPrintedStats(IEquipmentItem item, Class<K> printedClass) {
    List<K> printedStats = new ArrayList<>();
    for (IEquipmentStats stats : item.getStats()) {
      if (doPrint(item, stats, printedClass)) {
        printedStats.add((K) stats);
      }
    }
    return printedStats;
  }

  private <K> boolean doPrint(IEquipmentItem item, IEquipmentStats stats, Class<K> printedClass) {
    return printedClass.isInstance(stats) && item.isPrintEnabled(stats);
  }

  @Override
  public final IArmourStats getEffectivePrintArmour(Resources resources, int lineCount) {
    EffectiveArmour armour = new EffectiveArmour();
    IArmourStats[] printArmours = getPrintArmours();
    for (int index = 0; index < Math.min(lineCount, printArmours.length); index++) {
      armour.addArmour(printArmours[index]);
    }
    IWeaponStats[] printWeapons = getPrintWeapons(resources);
    for (IWeaponStats stats : printWeapons)
    	armour.modifyMobilityPenalty(stats.getMobilityPenalty());
    return armour;
  }
}