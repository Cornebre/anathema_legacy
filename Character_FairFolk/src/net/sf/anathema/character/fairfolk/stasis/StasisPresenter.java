package net.sf.anathema.character.fairfolk.stasis;

import net.sf.anathema.character.library.virtueflaw.presenter.IDescriptiveVirtueFlawView;
import net.sf.anathema.character.library.virtueflaw.presenter.IVirtueFlawModel;
import net.sf.anathema.character.library.virtueflaw.presenter.VirtueFlawPresenter;
import net.sf.anathema.lib.workflow.textualdescription.ITextView;
import net.sf.anathema.lib.resources.Resources;
import net.sf.anathema.lib.workflow.textualdescription.TextualPresentation;

public class StasisPresenter extends VirtueFlawPresenter {

  private final IDescriptiveVirtueFlawView view;

  public StasisPresenter(Resources resources, IDescriptiveVirtueFlawView view, IVirtueFlawModel model) {
    super(resources, view, model);
    this.view = view;
  }

  @Override
  protected void initBasicPresentation() {
    initRootPresentation(getModel().getVirtueFlaw(), "FairFolk.Lure.Virtue");
    ITextView lureView = view.addTextView(getResources().getString("FairFolk.Lure"), 30, 3);
    new TextualPresentation().initView(lureView, getModel().getVirtueFlaw().getName());
  }
}
