package net.sf.anathema.character.fairfolk.stasis;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.IAdditionalViewFactory;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.IAdditionalModelFactory;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.template.additional.IAdditionalTemplate;
import net.sf.anathema.character.generic.type.ICharacterType;
import net.sf.anathema.character.library.intvalue.IntValueDisplayFactoryPrototype;
import net.sf.anathema.character.library.virtueflaw.presenter.IDescriptiveVirtueFlawView;
import net.sf.anathema.character.library.virtueflaw.presenter.IVirtueFlawModel;
import net.sf.anathema.character.library.virtueflaw.view.DescriptiveVirtueFlawView;
import net.sf.anathema.framework.swing.IView;
import net.sf.anathema.lib.resources.Resources;

public class StasisFactories {

  public static class Model implements IAdditionalModelFactory {
    @Override
    public IAdditionalModel createModel(IAdditionalTemplate template, ICharacterModelContext context) {
      return new StasisModel(context, template);
    }
  }

  public static class View implements IAdditionalViewFactory {
    @Override
    public IView createView(IAdditionalModel model, Resources resources, ICharacterType type) {
      IDescriptiveVirtueFlawView view = new DescriptiveVirtueFlawView(
              IntValueDisplayFactoryPrototype.createWithMarkerForCharacterType(type));
      new StasisPresenter(resources, view, (IVirtueFlawModel) model).initPresentation();
      return view;
    }
  }
}
