package net.sf.anathema.character.fairfolk.charms;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.persistence.IAdditionalPersister;
import net.sf.anathema.character.generic.framework.additionaltemplate.persistence.IAdditionalPersisterFactory;
import net.sf.anathema.framework.messaging.IMessaging;
import net.sf.anathema.lib.exception.PersistenceException;
import org.dom4j.Element;

public class RakshaCharmPersisterFactory implements IAdditionalPersisterFactory {
  @Override
  public IAdditionalPersister createPersister(IMessaging messaging) {
    return new IAdditionalPersister() {
      @Override
      public void save(Element parent, IAdditionalModel model) {
        Element charms = parent.addElement("rakshaCharms");
        for (String id : ((IRakshaCharmModel) model).getLearnedIds()) {
          charms.addElement("charm").addAttribute("id", id);
        }
      }

      @Override
      public void load(Element parent, IAdditionalModel model) throws PersistenceException {
        Element charms = parent.element("rakshaCharms");
        if (charms == null) {
          return;
        }
        for (Object object : charms.elements("charm")) {
          ((RakshaCharmModel) model).restoreLearned(((Element) object).attributeValue("id"));
        }
      }
    };
  }
}
