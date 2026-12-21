package net.sf.anathema.character.fairfolk.wyld;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.IAdditionalModelFactory;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.framework.additionaltemplate.persistence.IAdditionalPersister;
import net.sf.anathema.character.generic.framework.additionaltemplate.persistence.IAdditionalPersisterFactory;
import net.sf.anathema.character.generic.template.additional.IAdditionalTemplate;
import net.sf.anathema.framework.messaging.IMessaging;
import net.sf.anathema.lib.exception.PersistenceException;
import org.dom4j.Element;

/** Model, view and (empty) persister factories of the Wyld combat page: it only shows derived values. */
public class WyldCombatFactories {

  public static class Model implements IAdditionalModelFactory {
    @Override
    public IAdditionalModel createModel(IAdditionalTemplate template, ICharacterModelContext context) {
      return new WyldCombatModel((WyldCombatTemplate) template, context);
    }
  }

  public static class Persister implements IAdditionalPersisterFactory {
    @Override
    public IAdditionalPersister createPersister(IMessaging messaging) {
      return new IAdditionalPersister() {
        @Override
        public void save(Element parent, IAdditionalModel model) {
        }

        @Override
        public void load(Element parent, IAdditionalModel model) throws PersistenceException {
        }
      };
    }
  }
}
