package net.sf.anathema.character.impl.model.traits.backgrounds;

import net.sf.anathema.character.generic.character.ILimitationContext;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.CharacterOptions;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.template.ITraitLimitation;
import net.sf.anathema.character.generic.traits.ITraitTemplate;
import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.generic.traits.LowerableState;

/** Replaces the template's fixed maximum with the character's "Maximum Background Level" option. */
public class OptionLimitedTraitTemplate implements ITraitTemplate {
  private final ITraitTemplate template;
  private final ITraitLimitation limitation;

  public OptionLimitedTraitTemplate(ITraitTemplate template, final ICharacterModelContext context) {
    this.template = template;
    this.limitation = new OptionLimitation(context);
  }

  @Override
  public ITraitLimitation getLimitation() {
    return limitation;
  }

  @Override
  public LowerableState getLowerableState() {
    return template.getLowerableState();
  }

  @Override
  public int getStartValue() {
    return template.getStartValue();
  }

  @Override
  public int getZeroLevelValue() {
    return template.getZeroLevelValue();
  }

  @Override
  public boolean isRequiredFavored() {
    return template.isRequiredFavored();
  }

  @Override
  public int getMinimumValue(ILimitationContext context) {
    return template.getMinimumValue(context);
  }

  @Override
  public int getCalculationMinValue(ILimitationContext context, ITraitType type) {
    return template.getCalculationMinValue(context, type);
  }

  @Override
  public String getTag() {
    return template.getTag();
  }

  private static class OptionLimitation implements ITraitLimitation {
    private final ICharacterModelContext context;

    private OptionLimitation(ICharacterModelContext context) {
      this.context = context;
    }

    @Override
    public int getAbsoluteLimit(ILimitationContext limitationContext) {
      return CharacterOptions.maximumBackgroundLevel(context);
    }

    @Override
    public int getCurrentMaximum(ILimitationContext limitationContext, boolean modified) {
      return CharacterOptions.maximumBackgroundLevel(context);
    }

    @Override
    public ITraitLimitation clone() {
      return new OptionLimitation(context);
    }
  }
}
