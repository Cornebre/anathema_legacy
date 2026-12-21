package net.sf.anathema.character.merits;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.framework.ICharacterGenerics;
import net.sf.anathema.character.generic.framework.additionaltemplate.IAdditionalViewFactory;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.IAdditionalModelFactory;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.framework.additionaltemplate.persistence.IAdditionalPersister;
import net.sf.anathema.character.generic.framework.additionaltemplate.persistence.IAdditionalPersisterFactory;
import net.sf.anathema.character.generic.framework.module.CharacterModule;
import net.sf.anathema.character.generic.framework.module.CharacterModuleAdapter;
import net.sf.anathema.character.generic.template.additional.IAdditionalTemplate;
import net.sf.anathema.character.generic.type.ICharacterType;
import net.sf.anathema.character.merits.model.MeritsAdditionalModel;
import net.sf.anathema.character.merits.persistence.MeritsPersister;
import net.sf.anathema.character.merits.view.MeritsView;
import net.sf.anathema.framework.messaging.IMessaging;
import net.sf.anathema.framework.swing.IView;
import net.sf.anathema.lib.resources.Resources;

/** Merits & Flaws (Scroll of Heroes), shown under Miscellaneous like Mutations. */
@CharacterModule
public class MeritsModule extends CharacterModuleAdapter {
  @Override
  public void addAdditionalTemplateData(ICharacterGenerics characterGenerics) {
    String id = MeritsTemplate.ID;
    characterGenerics.getAdditionalModelFactoryRegistry().register(id, new IAdditionalModelFactory() {
      @Override
      public IAdditionalModel createModel(IAdditionalTemplate template, ICharacterModelContext context) {
        return new MeritsAdditionalModel(template, context);
      }
    });
    characterGenerics.getAdditionalViewFactoryRegistry().register(id, new IAdditionalViewFactory() {
      @Override
      public IView createView(IAdditionalModel model, Resources resources, ICharacterType type) {
        return new MeritsView(((MeritsAdditionalModel) model).getModel(), resources);
      }
    });
    characterGenerics.getAdditonalPersisterFactoryRegistry().register(id, new IAdditionalPersisterFactory() {
      @Override
      public IAdditionalPersister createPersister(IMessaging messaging) {
        return new MeritsPersister();
      }
    });
    characterGenerics.getGlobalAdditionalTemplateRegistry().add(new MeritsTemplate());
  }
}
