package net.sf.anathema.character.impl.model.traits.essence;

import net.sf.anathema.character.generic.additionalrules.IAdditionalEssencePool;
import net.sf.anathema.character.generic.additionalrules.IAdditionalRules;
import net.sf.anathema.character.generic.additionaltemplate.ModelBonuses;
import net.sf.anathema.character.generic.character.IGenericTraitCollection;
import net.sf.anathema.character.generic.character.IMagicCollection;
import net.sf.anathema.character.generic.framework.additionaltemplate.listening.GlobalCharacterChangeAdapter;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.CharacterOptions;
import net.sf.anathema.character.generic.framework.essence.IEssencePoolModifier;
import net.sf.anathema.character.generic.magic.ICharm;
import net.sf.anathema.character.generic.magic.IExtendedCharmData;
import net.sf.anathema.character.generic.template.essence.FactorizedTrait;
import net.sf.anathema.character.generic.template.essence.FactorizedTraitSumCalculator;
import net.sf.anathema.character.generic.template.essence.IEssenceTemplate;
import net.sf.anathema.character.generic.template.magic.IGenericCharmConfiguration;
import net.sf.anathema.character.generic.traits.IGenericTrait;
import net.sf.anathema.character.generic.traits.types.OtherTraitType;
import net.sf.anathema.character.generic.traits.types.VirtueType;
import net.sf.anathema.character.model.traits.essence.IEssencePoolStrategy;
import net.sf.anathema.lib.control.IChangeListener;
import net.sf.anathema.lib.util.Identified;
import net.sf.anathema.lib.util.IdentifiedInteger;
import org.jmock.example.announcer.Announcer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class EssencePoolStrategy implements IEssencePoolStrategy {

  private final Announcer<IChangeListener> control = Announcer.to(IChangeListener.class);
  private final IEssenceTemplate essenceTemplate;
  private final IAdditionalRules additionalRules;
  private final IGenericTraitCollection traitCollection;
  private final IMagicCollection magicCollection;
  private final IGenericCharmConfiguration charmConfiguration;
  private final ICharacterModelContext context;

  public EssencePoolStrategy(IEssenceTemplate essenceTemplate, ICharacterModelContext context, IGenericTraitCollection traitCollection,
                             IMagicCollection magicCollection, IGenericCharmConfiguration charmConfiguration, IAdditionalRules additionalRules) {
    this.traitCollection = traitCollection;
    this.magicCollection = magicCollection;
    this.charmConfiguration = charmConfiguration;
    this.additionalRules = additionalRules;
    context.getCharacterListening().addChangeListener(new GlobalCharacterChangeAdapter() {
      @Override
      public void characterChanged() {
        control.announce().changeOccurred();
      }
    });
    this.context = context;
    this.essenceTemplate = essenceTemplate;
  }

  @Override
  public void addPoolChangeListener(IChangeListener listener) {
    control.addListener(listener);
  }

  @Override
  public int getFullPersonalPool() {
    int additionalPool = 0;
    for (IAdditionalEssencePool pool : additionalRules.getAdditionalEssencePools()) {
      additionalPool += pool.getAdditionalPersonalPool(traitCollection, magicCollection);
    }
    return getUnmodifiedPersonalPool() + additionalPool;
  }

  @Override
  public int getExtendedPersonalPool() {
    int additionalPool = 0;
    for (IAdditionalEssencePool pool : additionalRules.getAdditionalEssencePools()) {
      if (!pool.modifiesBasePool()) {
        additionalPool += pool.getAdditionalPersonalPool(traitCollection, magicCollection);
      }
    }
    return getStandardPersonalPool() + additionalPool;
  }

  @Override
  public int getStandardPersonalPool() {
    int personal = getUnmodifiedPersonalPool();
    for (IAdditionalEssencePool pool : additionalRules.getAdditionalEssencePools()) {
      if (pool.modifiesBasePool()) {
        personal += pool.getAdditionalPersonalPool(traitCollection, magicCollection);
      }
    }
    return personal - Math.max(0, getAttunementExpenditures() - getUnmodifiedPeripheralPool());
  }

  @Override
  public int getUnmodifiedPersonalPool() {
    // Beacon of Power merges the Personal pool into the Peripheral one (Merits & Flaws)
    if (meritBonus(ModelBonuses.BEACON_OF_POWER) > 0) {
      return 0;
    }
    return getBasePersonalPool();
  }

  private int getBasePersonalPool() {
    return getPool(essenceTemplate.getPersonalTraits(getWillpower(), getVirtues(), getEssence()))
            + meritBonus(ModelBonuses.PERSONAL_ESSENCE);
  }

  private int meritBonus(String key) {
    return ModelBonuses.get(context.getAdditionalModel(ModelBonuses.MERITS_AND_FLAWS), key);
  }

  @Override
  public int getFullPeripheralPool() {
    int additionalPool = 0;
    for (IAdditionalEssencePool pool : additionalRules.getAdditionalEssencePools()) {
      additionalPool += pool.getAdditionalPeripheralPool(traitCollection, magicCollection);
    }
    return getUnmodifiedPeripheralPool() + additionalPool;
  }

  @Override
  public int getExtendedPeripheralPool() {
    int additionalPool = 0;
    for (IAdditionalEssencePool pool : additionalRules.getAdditionalEssencePools()) {
      if (!pool.modifiesBasePool()) {
        additionalPool += pool.getAdditionalPeripheralPool(traitCollection, magicCollection);
      }
    }
    return getStandardPeripheralPool() + additionalPool;
  }

  @Override
  public int getStandardPeripheralPool() {
    int peripheral = getUnmodifiedPeripheralPool();
    for (IAdditionalEssencePool pool : additionalRules.getAdditionalEssencePools()) {
      if (pool.modifiesBasePool()) {
        peripheral += pool.getAdditionalPeripheralPool(traitCollection, magicCollection);
      }
    }
    return Math.max(0, peripheral - getAttunementExpenditures());
  }

  @Override
  public int getUnmodifiedPeripheralPool() {
    int peripheral = getPool(essenceTemplate.getPeripheralTraits(getWillpower(), getVirtues(), getEssence()))
            + meritBonus(ModelBonuses.PERIPHERAL_ESSENCE);
    if (meritBonus(ModelBonuses.BEACON_OF_POWER) > 0) {
      peripheral += getBasePersonalPool();
    }
    return peripheral;
  }

  @Override
  public int getOverdrivePool() {
    return getOverdrive(IExtendedCharmData.OVERDRIVE_ATTRIBUTE);
  }

  @Override
  public int getOverdrivePersonalPool() {
    return getOverdrive(IExtendedCharmData.OVERDRIVE_PERSONAL_ATTRIBUTE);
  }

  private int getOverdrive(Identified attribute) {
    int overdrive = 0;
    for (ICharm charm : charmConfiguration.getLearnedCharms()) {
      if (charm.hasAttribute(attribute)) {
        int pool = 10;
        String value = charm.getAttributeValue(attribute);
        if (value != null) {
          try {
            pool = Integer.valueOf(value);
          } catch (NumberFormatException e) {
            System.err.println("WARNING: could not parse Overdrive value for charm " + charm.getId() + "; ignoring keyword");
            continue;
          }
        }
        overdrive += pool;
      }
    }
    return Math.min(overdrive, CharacterOptions.maximumOverdrive(context));
  }

  @Override
  public IdentifiedInteger[] getComplexPools() {
    Map<String, Integer> complexPools = new HashMap<>();
    for (IAdditionalEssencePool pool : additionalRules.getAdditionalEssencePools()) {
      for (IdentifiedInteger complexPool : pool.getAdditionalComplexPools(traitCollection, magicCollection)) {
        String id = complexPool.getId();
        int value = complexPool.getValue();
        if (complexPools.containsKey(id)) {
          value += complexPools.get(id);
        }
        complexPools.put(id, value);
      }
    }
    IdentifiedInteger[] r = new IdentifiedInteger[complexPools.size()];
    int i = 0;
    for (Entry<String, Integer> entry : complexPools.entrySet()) {
      r[i] = new IdentifiedInteger(entry.getKey(), entry.getValue());
      i++;
    }
    return r;
  }

  @Override
  public int getComplexPoolTotal(boolean personal) {
    int total = 0;
    for (IAdditionalEssencePool pool : additionalRules.getAdditionalEssencePools()) {
      for (IdentifiedInteger complexPool : pool.getAdditionalComplexPools(traitCollection, magicCollection)) {
        if (pool.isPersonalComplexPool(complexPool.getId()) == personal) {
          total += complexPool.getValue();
        }
      }
    }
    return total;
  }

  @Override
  public int getAttunementExpenditures() {
    List<IEssencePoolModifier> modifiers = context.getAllRegistered(IEssencePoolModifier.class);
    int expenditure = 0;
    for (IEssencePoolModifier modifier : modifiers) {
      expenditure += modifier.getMotesExpended();
    }
    return expenditure;
  }

  private IGenericTrait[] getVirtues() {
    return new IGenericTrait[]{traitCollection.getTrait(VirtueType.Compassion), traitCollection.getTrait(VirtueType.Conviction),
            traitCollection.getTrait(VirtueType.Temperance), traitCollection.getTrait(VirtueType.Valor)};
  }

  private IGenericTrait getWillpower() {
    return traitCollection.getTrait(OtherTraitType.Willpower);
  }

  private IGenericTrait getEssence() {
    return traitCollection.getTrait(OtherTraitType.Essence);
  }

  private int getPool(FactorizedTrait[] factorizedTraits) {
    return new FactorizedTraitSumCalculator().calculateSum(factorizedTraits);
  }
}