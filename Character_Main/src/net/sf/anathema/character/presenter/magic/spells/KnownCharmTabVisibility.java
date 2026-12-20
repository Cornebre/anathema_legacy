package net.sf.anathema.character.presenter.magic.spells;

import com.google.common.base.Predicate;
import net.sf.anathema.character.generic.framework.additionaltemplate.listening.DedicatedCharacterChangeAdapter;
import net.sf.anathema.character.generic.magic.ICharm;
import net.sf.anathema.character.model.ICharacter;
import net.sf.anathema.character.model.charm.CharmLearnAdapter;
import net.sf.anathema.framework.view.util.TabVisibility;
import net.sf.anathema.lib.control.IChangeListener;
import org.jmock.example.announcer.Announcer;

/** Shows a tab only while the character knows the charms that satisfy the given test. */
public class KnownCharmTabVisibility implements TabVisibility {

  private final Announcer<IChangeListener> control = Announcer.to(IChangeListener.class);
  private final ICharacter character;
  private final Predicate<ICharm[]> test;

  public KnownCharmTabVisibility(final ICharacter character, Predicate<ICharm[]> test) {
    this.character = character;
    this.test = test;
    character.getCharms().addCharmLearnListener(new CharmLearnAdapter() {
      @Override
      public void charmLearned(ICharm charm) {
        control.announce().changeOccurred();
      }

      @Override
      public void charmForgotten(ICharm charm) {
        control.announce().changeOccurred();
      }
    });
    character.getCharacterContext().getCharacterListening().addChangeListener(new DedicatedCharacterChangeAdapter() {
      @Override
      public void experiencedChanged(boolean experienced) {
        control.announce().changeOccurred();
      }
    });
  }

  @Override
  public boolean isVisible() {
    return test.apply(character.getCharms().getLearnedCharms(character.isExperienced()));
  }

  @Override
  public void addChangeListener(IChangeListener listener) {
    control.addListener(listener);
  }
}
