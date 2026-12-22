package net.sf.anathema.character.equipment.impl.character.model.stats;

import com.google.common.base.Objects;
import net.sf.anathema.character.equipment.ItemQuality;
import net.sf.anathema.character.equipment.ItemQuality.Bonus;
import net.sf.anathema.character.equipment.impl.character.model.stats.modification.BaseMaterial;
import net.sf.anathema.character.equipment.impl.character.model.stats.modification.FatigueModification;
import net.sf.anathema.character.equipment.impl.character.model.stats.modification.HardnessModification;
import net.sf.anathema.character.equipment.impl.character.model.stats.modification.MobilityPenaltyModification;
import net.sf.anathema.character.equipment.impl.character.model.stats.modification.SoakModification;
import net.sf.anathema.character.equipment.impl.character.model.stats.modification.StatModifier;
import net.sf.anathema.character.equipment.impl.character.model.stats.modification.StatsModification;
import net.sf.anathema.character.equipment.impl.character.model.stats.modification.material.MaterialFatigueModifier;
import net.sf.anathema.character.equipment.impl.character.model.stats.modification.material.MaterialHardnessModifier;
import net.sf.anathema.character.equipment.impl.character.model.stats.modification.material.MaterialMobilityPenaltyModifier;
import net.sf.anathema.character.equipment.impl.character.model.stats.modification.material.MaterialSoakModifier;
import net.sf.anathema.character.equipment.impl.character.model.stats.modification.modifier.AttunementModifier;
import net.sf.anathema.character.generic.equipment.weapon.IArmourStats;
import net.sf.anathema.character.generic.health.HealthType;
import net.sf.anathema.character.generic.util.IProxy;
import net.sf.anathema.lib.util.Identified;

public class ProxyArmourStats extends AbstractStats implements IArmourStats, IProxy<IArmourStats> {

  private final IArmourStats delegate;
  private final BaseMaterial material;

  private final ItemQuality quality;

  public ProxyArmourStats(IArmourStats stats, BaseMaterial material) {
    this(stats, material, new ItemQuality());
  }

  public ProxyArmourStats(IArmourStats stats, BaseMaterial material, ItemQuality quality) {
    this.quality = quality;
    this.delegate = stats;
    this.material = material;
  }

  @Override
  public IArmourStats getUnderlying() {
    return this.delegate;
  }

  @Override
  public Integer getFatigue() {
    Integer fatigue = delegate.getFatigue();
    StatModifier modifier = createAttunementModifier(new MaterialFatigueModifier(material, fatigue));
    return reducePenalty(getModifiedValue(new FatigueModification(modifier), fatigue), Bonus.Fatigue);
  }

  @Override
  public Integer getHardness(HealthType type) {
    Integer hardness = delegate.getHardness(type);
    StatModifier modifier = createAttunementModifier(new MaterialHardnessModifier(material));
    return getModifiedValue(new HardnessModification(modifier), hardness);
  }

  @Override
  public Integer getMobilityPenalty() {
    Integer mobilityPenalty = delegate.getMobilityPenalty();
    StatModifier modifier = createAttunementModifier(new MaterialMobilityPenaltyModifier(material, mobilityPenalty));
    return reducePenalty(getModifiedValue(new MobilityPenaltyModification(modifier), mobilityPenalty), Bonus.Mobility);
  }

  @Override
  public Integer getSoak(HealthType type) {
    Integer soak = delegate.getSoak(type);
    StatModifier modifier = createAttunementModifier(new MaterialSoakModifier(material, type));
    Integer modified = getModifiedValue(new SoakModification(modifier), soak);
    return modified != null && type != HealthType.Aggravated ? modified + quality.getBonus(Bonus.Soak) : modified;
  }

  /** Penalties are stored with either sign (mobility negative, fatigue positive); reduce the magnitude. */
  private Integer reducePenalty(Integer penalty, Bonus bonus) {
    if (penalty == null || penalty == 0) {
      return penalty;
    }
    if (quality.removesArmourPenalties()) {
      return 0;
    }
    int magnitude = Math.max(0, Math.abs(penalty) - quality.getBonus(bonus));
    return penalty < 0 ? -magnitude : magnitude;
  }

  private AttunementModifier createAttunementModifier(StatModifier modifier) {
    return new AttunementModifier(modifier);
  }

  @Override
  public Identified getName() {
    return delegate.getName();
  }

  @Override
  public boolean equals(Object obj) {
    if (!(obj instanceof ProxyArmourStats)) {
      return false;
    }
    ProxyArmourStats other = (ProxyArmourStats) obj;
    return Objects.equal(delegate, other.delegate) && Objects.equal(material, other.material);
  }

  @Override
  public int hashCode() {
    return delegate.hashCode();
  }

  @Override
  public String getId() {
    return getName().getId();
  }

  @Override
  public boolean representsItemForUseInCombat() {
    return delegate.representsItemForUseInCombat();
  }

  private Integer getModifiedValue(StatsModification modification, Integer original) {
    if (original == null) {
      return null;
    }
    return modification.getModifiedValue(original);
  }
}
