package net.sf.anathema.character.fairfolk.graces;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.IAdditionalViewFactory;
import net.sf.anathema.character.generic.type.ICharacterType;
import net.sf.anathema.framework.swing.IView;
import net.sf.anathema.lib.resources.Resources;

public class GraceViewFactory implements IAdditionalViewFactory {
  @Override
  public IView createView(IAdditionalModel model, Resources resources, ICharacterType type) {
    GraceView view = new GraceView(type);
    new GracePresenter(resources, view, (IGraceModel) model).initPresentation();
    return view;
  }
}
