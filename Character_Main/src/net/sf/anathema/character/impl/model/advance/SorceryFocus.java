package net.sf.anathema.character.impl.model.advance;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.additionaltemplate.ModelBonuses;
import net.sf.anathema.character.generic.magic.ICharm;

import java.util.HashSet;
import java.util.Set;

/**
 * The Sorcery Focus Merit (Scroll of Heroes p. 63), for bonus and experience points alike: spells cost half,
 * Charms double, except Ox-Body Technique and the Charms that require a Circle of Sorcery.
 */
public final class SorceryFocus {

  private SorceryFocus() {
  }

  public static int spellCost(IAdditionalModel merits, int cost) {
    return isActive(merits) ? (cost + 1) / 2 : cost;
  }

  public static int charmCost(IAdditionalModel merits, ICharm charm, int cost) {
    return isActive(merits) && !isExempt(charm) ? cost * 2 : cost;
  }

  private static boolean isActive(IAdditionalModel merits) {
    return ModelBonuses.get(merits, ModelBonuses.SORCERY_FOCUS) > 0;
  }

  private static boolean isExempt(ICharm charm) {
    return charm.getId().contains("OxBodyTechnique") || requiresSorceryInitiation(charm, new HashSet<ICharm>());
  }

  private static boolean requiresSorceryInitiation(ICharm charm, Set<ICharm> visited) {
    for (ICharm parent : charm.getParentCharms()) {
      if (!visited.add(parent)) {
        continue;
      }
      String id = parent.getId();
      if (id.contains("TerrestrialCircleSorcery") || id.contains("CelestialCircleSorcery") || id.contains("SolarCircleSorcery")
              || requiresSorceryInitiation(parent, visited)) {
        return true;
      }
    }
    return false;
  }
}
