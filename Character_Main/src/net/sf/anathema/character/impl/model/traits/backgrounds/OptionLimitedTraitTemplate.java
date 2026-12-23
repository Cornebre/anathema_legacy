package net.sf.anathema.character.impl.model.traits.backgrounds;

import net.sf.anathema.character.generic.character.ILimitationContext;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.CharacterOptions;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterOptions;
import net.sf.anathema.character.generic.template.ITraitLimitation;
import net.sf.anathema.character.generic.traits.ITraitTemplate;
import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.generic.traits.LowerableState;

/** The character's "Maximum Background Level" option; left at its default, a higher limit of the template still counts. */
public class OptionLimitedTraitTemplate implements ITraitTemplate {
  private final ITraitTemplate template;
  private final ITraitLimitation limitation;

  public OptionLimitedTraitTemplate(ITraitTemplate template, final ICharacterModelContext context) {
    this.template = template;
    this.limitation = new OptionLimitation(template.getLimitation(), context);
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
    private final ITraitLimitation templateLimitation;
    private final ICharacterModelContext context;

    private OptionLimitation(ITraitLimitation templateLimitation, ICharacterModelContext context) {
      this.templateLimitation = templateLimitation;
      this.context = context;
    }

    @Override
    public int getAbsoluteLimit(ILimitationContext limitationContext) {
      return limit(templateLimitation.getAbsoluteLimit(limitationContext));
    }

    @Override
    public int getCurrentMaximum(ILimitationContext limitationContext, boolean modified) {
      return limit(templateLimitation.getCurrentMaximum(limitationContext, modified));
    }

    private int limit(int templateLimit) {
      int option = CharacterOptions.maximumBackgroundLevel(context);
      return option == ICharacterOptions.DEFAULT_MAXIMUM_BACKGROUND_LEVEL ? Math.max(option, templateLimit) : option;
    }

    @Override
    public ITraitLimitation clone() {
      return new OptionLimitation(templateLimitation.clone(), context);
    }
  }
}
