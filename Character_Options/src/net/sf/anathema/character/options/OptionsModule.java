package net.sf.anathema.character.options;

import net.sf.anathema.character.generic.framework.ICharacterGenerics;
import net.sf.anathema.character.generic.framework.module.CharacterModule;
import net.sf.anathema.character.generic.framework.module.CharacterModuleAdapter;

@CharacterModule
public class OptionsModule extends CharacterModuleAdapter {

  @Override
  public void addAdditionalTemplateData(ICharacterGenerics characterGenerics) {
    String templateId = OptionsTemplate.ID;
    characterGenerics.getAdditionalModelFactoryRegistry().register(templateId, new OptionsModelFactory());
    characterGenerics.getAdditionalViewFactoryRegistry().register(templateId, new OptionsViewFactory());
    characterGenerics.getAdditonalPersisterFactoryRegistry().register(templateId, new OptionsPersisterFactory());
    characterGenerics.getGlobalAdditionalTemplateRegistry().add(new OptionsTemplate());
  }
}
