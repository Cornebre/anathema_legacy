package net.sf.anathema.character.presenter;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.CharacterOptions;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterOptions;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.IOptionGatedModel;
import net.sf.anathema.framework.view.util.TabVisibility;
import net.sf.anathema.lib.control.IChangeListener;
import org.jmock.example.announcer.Announcer;

/** Shows the tab of an option-gated model only while the character's options enable it; follows option changes live. */
public class OptionGatedTabVisibility implements TabVisibility {
  private final Announcer<IChangeListener> control = Announcer.to(IChangeListener.class);
  private final IOptionGatedModel gated;
  private final IAdditionalModel optionsModel;

  public OptionGatedTabVisibility(IOptionGatedModel gated, IAdditionalModel optionsModel) {
    this.gated = gated;
    this.optionsModel = optionsModel;
    if (optionsModel != null) {
      optionsModel.addChangeListener(new IChangeListener() {
        @Override
        public void changeOccurred() {
          control.announce().changeOccurred();
        }
      });
    }
  }

  @Override
  public boolean isVisible() {
    ICharacterOptions options = CharacterOptions.of(optionsModel);
    return options != null && gated.isEnabledBy(options);
  }

  @Override
  public void addChangeListener(IChangeListener listener) {
    control.addListener(listener);
  }
}
