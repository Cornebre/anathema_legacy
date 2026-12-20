package net.sf.anathema.character.impl.model.traits.essence;

import com.google.common.base.Preconditions;
import net.sf.anathema.character.generic.additionalrules.IAdditionalEssencePool;
import net.sf.anathema.character.generic.additionalrules.IAdditionalRules;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.template.essence.IEssenceTemplate;
import net.sf.anathema.character.model.traits.essence.IEssencePoolConfiguration;
import net.sf.anathema.character.model.traits.essence.IEssencePoolStrategy;
import net.sf.anathema.lib.control.IChangeListener;
import net.sf.anathema.lib.util.IdentifiedInteger;

public class EssencePoolConfiguration implements IEssencePoolConfiguration {

  private IEssencePoolStrategy poolStrategy = null;
  private final IAdditionalRules additionalRules;
  private final IEssenceTemplate essenceTemplate;

  public EssencePoolConfiguration(IEssenceTemplate essenceTemplate, IAdditionalRules additionalRules, ICharacterModelContext context) {
    this.additionalRules = additionalRules;
    this.essenceTemplate = essenceTemplate;
    if (!isEssenceUser()) {
      return;
    }
    poolStrategy = new EssencePoolStrategy(essenceTemplate, context, context.getTraitCollection(), context.getMagicCollection(),
            context.getCharmContext().getCharmConfiguration(), additionalRules);
  }

  @Override
  public String getPersonalPool() {
    Preconditions.checkArgument(isEssenceUser());
    int standard = poolStrategy.getStandardPersonalPool();
    int extension = poolStrategy.getExtendedPersonalPool() - standard;
    return standard + formatConditionalPools(extension, poolStrategy.getOverdrivePersonalPool());
  }

  @Override
  public int getPersonalPoolValue() {
    return poolStrategy.getFullPersonalPool();
  }

  @Override
  public String getPeripheralPool() {
    Preconditions.checkArgument(hasPeripheralPool());
    int standard = poolStrategy.getStandardPeripheralPool();
    int extension = poolStrategy.getExtendedPeripheralPool() - standard + getComplexPoolTotal();
    return standard + formatConditionalPools(extension, poolStrategy.getOverdrivePool());
  }

  /*Named pools (e.g. Immanent Solar Glory) are listed separately on the extended sheet; the simple sheet counts them as extension motes.*/
  private int getComplexPoolTotal() {
    int total = 0;
    for (IdentifiedInteger pool : poolStrategy.getComplexPools()) {
      total += pool.getValue();
    }
    return total;
  }

  /*Conditional pools are shown in parentheses: E = extension pools, O = overdrive pool.*/
  private String formatConditionalPools(int extension, int overdrive) {
    StringBuilder text = new StringBuilder();
    if (extension > 0) {
      text.append("E:").append(extension);
    }
    if (overdrive > 0) {
      text.append(text.length() > 0 ? " / " : "").append("O:").append(overdrive);
    }
    return text.length() == 0 ? "" : " (" + text + ")";
  }

  @Override
  public int getPeripheralPoolValue() {
    return poolStrategy.getFullPeripheralPool();
  }

  @Override
  public int getOverdrivePoolValue() {
    return poolStrategy.getOverdrivePool();
  }

  @Override
  public IdentifiedInteger[] getComplexPools() {
    return poolStrategy.getComplexPools();
  }

  @Override
  public String getAttunedPool() {
    return "" + poolStrategy.getAttunementExpenditures();
  }

  @Override
  public int getAttunedPoolValue() {
    return poolStrategy.getAttunementExpenditures();
  }

  @Override
  public boolean isEssenceUser() {
    return essenceTemplate.isEssenceUser();
  }

  @Override
  public boolean hasPeripheralPool() {
    return isEssenceUser() && (poolStrategy.getExtendedPeripheralPool() != 0 || poolStrategy.getUnmodifiedPeripheralPool() != 0);
  }

  @Override
  public void addPoolChangeListener(IChangeListener listener) {
    poolStrategy.addPoolChangeListener(listener);
  }
}