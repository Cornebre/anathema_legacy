package net.sf.anathema.character.presenter;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ConditionallyVisibleModel;
import net.sf.anathema.framework.view.util.TabVisibility;
import net.sf.anathema.lib.control.IChangeListener;

/** Shows the tab of an additional model while the model says so. */
public class ModelTabVisibility implements TabVisibility {

  private final IAdditionalModel model;
  private final ConditionallyVisibleModel visible;

  public ModelTabVisibility(IAdditionalModel model, ConditionallyVisibleModel visible) {
    this.model = model;
    this.visible = visible;
  }

  @Override
  public boolean isVisible() {
    return visible.isTabVisible();
  }

  @Override
  public void addChangeListener(IChangeListener listener) {
    model.addChangeListener(listener);
  }
}
