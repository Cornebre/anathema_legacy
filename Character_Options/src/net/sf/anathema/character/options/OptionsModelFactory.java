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
    //Fae-Blooded are filed with the Fair Folk, but are not raksha
    boolean fairFolk = "FairFolk".equals(type.getCharacterType().getId());
    boolean faeBlooded = fairFolk && "FaeBlooded".equals(subType);
    boolean raksha = fairFolk && !faeBlooded;
    boolean commoner = raksha && ("Commoner".equals(subType) || "HeroicCommoner".equals(subType));
    return new OptionsModel(raksha, commoner, faeBlooded);
  }
}
