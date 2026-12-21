package net.sf.anathema.character.fairfolk.charms;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.lib.control.IChangeListener;

import java.util.Set;

public interface IRakshaCharmModel extends IAdditionalModel {

  ICharacterModelContext getContext();

  boolean isLearned(RakshaCharm charm);

  /** Prerequisite charms learned and trait minimums met. */
  boolean isLearnable(RakshaCharm charm);

  /** Learns the charm if it can be, forgets it if nothing learned depends on it. */
  void toggleLearned(RakshaCharm charm);

  Set<String> getLearnedIds();

  int getCharmCount();

  /** The number of free charm picks. */
  int getCharmAllotment();

  void addLearnListener(IChangeListener listener);
}
