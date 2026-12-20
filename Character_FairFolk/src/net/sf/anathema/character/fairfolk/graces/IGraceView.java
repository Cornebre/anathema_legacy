package net.sf.anathema.character.fairfolk.graces;

import net.sf.anathema.character.library.intvalue.IIconToggleButtonProperties;
import net.sf.anathema.character.library.intvalue.IToggleButtonTraitView;
import net.sf.anathema.character.library.overview.IOverviewCategory;
import net.sf.anathema.character.library.trait.IModifiableCapTrait;

public interface IGraceView {

  void startGroup(String groupLabel);

  IToggleButtonTraitView<?> addGraceView(String label, int value, int maxValue, IModifiableCapTrait trait, boolean selected,
                                         IIconToggleButtonProperties properties);

  void setOverview(IOverviewCategory overview);

  IOverviewCategory createOverview(String borderLabel);
}
