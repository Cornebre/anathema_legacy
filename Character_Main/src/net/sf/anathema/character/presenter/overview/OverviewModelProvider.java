package net.sf.anathema.character.presenter.overview;

/** Implemented by additional models that add their own lines to the creation overview. */
public interface OverviewModelProvider {
  IOverviewModel[] getOverviewModels();
}
