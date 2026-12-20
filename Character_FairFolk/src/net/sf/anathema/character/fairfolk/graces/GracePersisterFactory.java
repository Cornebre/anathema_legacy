package net.sf.anathema.character.fairfolk.graces;

import net.sf.anathema.character.generic.framework.additionaltemplate.persistence.IAdditionalPersister;
import net.sf.anathema.character.generic.framework.additionaltemplate.persistence.IAdditionalPersisterFactory;
import net.sf.anathema.framework.messaging.IMessaging;

public class GracePersisterFactory implements IAdditionalPersisterFactory {
  @Override
  public IAdditionalPersister createPersister(IMessaging messaging) {
    return new GracePersister();
  }
}
