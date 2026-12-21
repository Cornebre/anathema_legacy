package net.sf.anathema.character.fairfolk.charms;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.template.additional.IAdditionalTemplate;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.IAdditionalModelFactory;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;

public class RakshaCharmModelFactory implements IAdditionalModelFactory {
  @Override
  public IAdditionalModel createModel(IAdditionalTemplate additionalTemplate, ICharacterModelContext context) {
    return new RakshaCharmModel((RakshaCharmTemplate) additionalTemplate, context);
  }
}
