package net.sf.anathema.character.fairfolk.graces;

import net.miginfocom.layout.LC;
import net.miginfocom.swing.MigLayout;
import net.sf.anathema.character.impl.view.GroupedFavorableTraitConfigurationView;
import net.sf.anathema.character.library.intvalue.IIconToggleButtonProperties;
import net.sf.anathema.character.library.intvalue.IToggleButtonTraitView;
import net.sf.anathema.character.library.intvalue.IntValueDisplayFactoryPrototype;
import net.sf.anathema.character.library.overview.IOverviewCategory;
import net.sf.anathema.character.library.overview.OverviewCategory;
import net.sf.anathema.character.library.trait.IModifiableCapTrait;
import net.sf.anathema.character.generic.type.ICharacterType;
import net.sf.anathema.framework.swing.IView;

import javax.swing.JComponent;
import javax.swing.JPanel;

/** The same grouped, editable trait view as the Abilities tab, plus an overview of the Major Graces. */
public class GraceView implements IView, IGraceView {

  private JPanel content;
  private final JPanel overviewPanel = new JPanel();
  private final GroupedFavorableTraitConfigurationView traitView;

  public GraceView(ICharacterType type) {
    traitView = new GroupedFavorableTraitConfigurationView(new JPanel(), 3,
            IntValueDisplayFactoryPrototype.createWithMarkerForCharacterType(type),
            IntValueDisplayFactoryPrototype.createWithoutMarkerForCharacterType(type));
  }

  @Override
  public void startGroup(String groupLabel) {
    traitView.startNewTraitGroup(groupLabel);
  }

  @Override
  public JComponent getComponent() {
    if (content == null) {
      content = new JPanel(new MigLayout(new LC().wrapAfter(1)));
      content.add(traitView.getComponent());
      content.add(overviewPanel);
    }
    return content;
  }

  @Override
  public IToggleButtonTraitView<?> addGraceView(String label, int value, int maxValue, IModifiableCapTrait trait, boolean selected,
                                                IIconToggleButtonProperties properties) {
    return traitView.addTraitView(label, value, maxValue, trait, selected, properties);
  }

  @Override
  public IOverviewCategory createOverview(String borderLabel) {
    return new OverviewCategory(overviewPanel, borderLabel, false);
  }

  @Override
  public void setOverview(IOverviewCategory overview) {
    overviewPanel.removeAll();
    overviewPanel.add(overview.getComponent());
  }
}
