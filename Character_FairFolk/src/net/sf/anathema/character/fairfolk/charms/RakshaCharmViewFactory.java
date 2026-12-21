package net.sf.anathema.character.fairfolk.charms;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.IAdditionalViewFactory;
import net.sf.anathema.character.generic.type.ICharacterType;
import net.sf.anathema.framework.swing.IView;
import net.sf.anathema.lib.resources.Resources;

public class RakshaCharmViewFactory implements IAdditionalViewFactory {
  @Override
  public IView createView(IAdditionalModel model, Resources resources, ICharacterType type) {
    RakshaCharmView view = RakshaCharmPresenter.createView(resources);
    new RakshaCharmPresenter(resources, (IRakshaCharmModel) model, view).initPresentation();
    return view;
  }
}
