package net.sf.anathema.character.presenter.magic.detail;

import net.sf.anathema.character.presenter.magic.IContentPresenter;
import net.sf.anathema.framework.presenter.view.ContentView;
import net.sf.anathema.framework.presenter.view.SimpleViewContentView;
import net.sf.anathema.framework.view.CollapsibleView;
import net.sf.anathema.framework.view.util.ContentProperties;
import net.sf.anathema.framework.view.util.TabVisibility;

public class MagicAndDetailPresenter implements IContentPresenter {

  private String tabTitle;
  private TabVisibility tabVisibility;

  private class OpenCharmDetailListener implements ShowMagicDetailListener {

    @Override
    public void showDetail(String magicId) {
      MagicDetailModel model = detailPresenter.getModel();
      if (!model.isActive(magicId)) {
        return;
      }
      model.setDetailFor(magicId);
      collapsibleView.setCollapsibleTitle(detailPresenter.getDetailTitle());
      collapsibleView.expandCollapsible();
    }
  }

  private final DetailDemandingMagicPresenter mainPresenter;
  private final MagicDetailPresenter detailPresenter;
  private final CollapsibleView collapsibleView = new CollapsibleView();

  public MagicAndDetailPresenter(String tabTitle, MagicDetailPresenter detailPresenter, DetailDemandingMagicPresenter mainPresenter) {
    this.tabTitle = tabTitle;
    this.detailPresenter = detailPresenter;
    this.mainPresenter = mainPresenter;
  }

  public void setTabVisibility(TabVisibility tabVisibility) {
    this.tabVisibility = tabVisibility;
  }

  @Override
  public ContentView getTabContent() {
    ContentProperties properties = new ContentProperties(tabTitle);
    properties.setVisibility(tabVisibility);
    return new SimpleViewContentView(properties, collapsibleView);
  }

  @Override
  public void initPresentation() {
    mainPresenter.initPresentation();
    detailPresenter.initPresentation();
    initDetailPresentation();
  }

  private void initDetailPresentation() {
    mainPresenter.addShowDetailListener(new OpenCharmDetailListener());
    collapsibleView.setMainContent(mainPresenter.getView().getComponent());
    collapsibleView.setCollapsibleContainer(detailPresenter.getView().getComponent());
  }
}
