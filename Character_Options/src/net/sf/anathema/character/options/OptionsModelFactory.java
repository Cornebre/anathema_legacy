package net.sf.anathema.character.options;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.IAdditionalModelFactory;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.template.ITemplateType;
import net.sf.anathema.character.generic.template.additional.IAdditionalTemplate;

public class OptionsModelFactory implements IAdditionalModelFactory {
  @Override
  public IAdditionalModel createModel(IAdditionalTemplate additionalTemplate, ICharacterModelContext context) {
    ITemplateType type = context.getBasicCharacterContext().getTemplateType();
    String subType = type.getSubType().getId();
    boolean commoner = "FairFolk".equals(type.getCharacterType().getId())
            && ("Commoner".equals(subType) || "HeroicCommoner".equals(subType));
    return new OptionsModel(commoner);
  }
}
