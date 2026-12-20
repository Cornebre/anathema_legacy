package net.sf.anathema.character.fairfolk.graces;

import net.sf.anathema.character.library.intvalue.IIconToggleButtonProperties;
import net.sf.anathema.character.library.intvalue.IToggleButtonTraitView;
import net.sf.anathema.character.library.overview.IOverviewCategory;
import net.sf.anathema.framework.value.IntegerViewFactory;

public interface IGraceView {

  void startGroup(String groupLabel);

  IToggleButtonTraitView<?> addGraceView(String label, IntegerViewFactory factory, IIconToggleButtonProperties properties, boolean selected);

  void setOverview(IOverviewCategory overview);

  IOverviewCategory createOverview(String borderLabel);
}
