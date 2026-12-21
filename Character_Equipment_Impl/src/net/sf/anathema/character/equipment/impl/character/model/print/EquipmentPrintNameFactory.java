package net.sf.anathema.character.equipment.impl.character.model.print;

import com.google.common.base.Joiner;
import net.sf.anathema.character.equipment.ItemQuality;
import net.sf.anathema.character.equipment.character.model.IEquipmentItem;
import net.sf.anathema.character.generic.equipment.weapon.IEquipmentStats;
import net.sf.anathema.character.generic.equipment.weapon.IWeaponStats;
import net.sf.anathema.lib.resources.Resources;
import net.sf.anathema.lib.util.Identified;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

public class EquipmentPrintNameFactory {
  private final Resources resources;

  public EquipmentPrintNameFactory(Resources resources) {
    this.resources = resources;
  }

  public String create(IEquipmentItem item, IWeaponStats stats) {
    StringBuilder builder = new StringBuilder(item.getTitle());
    appendQuality(builder, item);
    if (item.getStats().length == 1) {
      return builder.toString();
    }
    if (!hasSingleOriginalStat(item)) {
      builder.append(" - ");
      builder.append(stats.getName());
    }
    if (Collections.frequency(getStatNames(item, new ArrayList<Identified>()), stats.getName()) > 1) {
      builder.append(" (");
      builder.append(resources.getString(stats.getTraitType().getId()));
      builder.append(")");
    }
    return builder.toString();
  }

  private void appendQuality(StringBuilder builder, IEquipmentItem item) {
    ItemQuality quality = item.getQuality();
    if (quality.isPlain()) {
      return;
    }
    List<String> labels = new ArrayList<>();
    if (quality.getLevel() != ItemQuality.Level.Mundane) {
      labels.add(resources.getString("Equipment.Quality." + quality.getLevel().name()));
    }
    if (quality.isGossamer()) {
      labels.add(resources.getString("Equipment.Quality.Gossamer"));
    }
    builder.append(" (").append(Joiner.on(", ").join(labels)).append(")");
  }

  private boolean hasSingleOriginalStat(IEquipmentItem item) {
    return getStatNames(item, new HashSet<Identified>()).size() == 1;
  }

  private Collection<Identified> getStatNames(IEquipmentItem item, Collection<Identified> names) {
    for (IEquipmentStats stats : item.getStats()) {
      if (!stats.representsItemForUseInCombat()) {
        continue;
      }
      names.add(stats.getName());
    }
    return names;
  }
}