package net.sf.anathema.character.fairfolk.graces;

import net.miginfocom.layout.LC;
import net.miginfocom.swing.MigLayout;
import net.sf.anathema.character.impl.view.GroupedFavorableTraitConfigurationView;
import net.sf.anathema.character.library.intvalue.IIconToggleButtonProperties;
import net.sf.anathema.character.library.intvalue.IToggleButtonTraitView;
import net.sf.anathema.character.library.intvalue.IntValueDisplayFactoryPrototype;
import net.sf.anathema.character.library.trait.IModifiableCapTrait;
import net.sf.anathema.character.generic.type.ICharacterType;
import net.sf.anathema.framework.swing.IView;

import javax.swing.JComponent;
import javax.swing.JPanel;

/** The same grouped, editable trait view as the Abilities tab. */
public class GraceView implements IView, IGraceView {

  private JPanel content;
  private final GroupedFavorableTraitConfigurationView traitView;

  public GraceView(ICharacterType type) {
    traitView = new GroupedFavorableTraitConfigurationView(new JPanel(), 3,
            IntValueDisplayFactoryPrototype.createWithMarkerForCharacterType(type),
            IntValueDisplayFactoryPrototype.createWithoutMarkerForCharacterType(type));
  }

  private final javax.swing.JButton inversionButton = new javax.swing.JButton();

  @Override
  public void addInversionButton(String label, final Runnable action) {
    inversionButton.setText(label);
    inversionButton.addActionListener(new java.awt.event.ActionListener() {
      @Override
      public void actionPerformed(java.awt.event.ActionEvent e) {
        action.run();
      }
    });
    getComponent().add(inversionButton);
  }

  @Override
  public void setInversionEnabled(boolean enabled) {
    inversionButton.setEnabled(enabled);
  }

  @Override
  public javax.swing.JButton addNobleButton(String label, final Runnable action) {
    javax.swing.JButton button = new javax.swing.JButton(label);
    button.addActionListener(new java.awt.event.ActionListener() {
      @Override
      public void actionPerformed(java.awt.event.ActionEvent e) {
        action.run();
      }
    });
    button.setVisible(false);
    getComponent().add(button);
    return button;
  }

  private JPanel feedingPanel;

  @Override
  public javax.swing.JCheckBox addFeedingBox(String label, final Runnable onChange) {
    if (feedingPanel == null) {
      feedingPanel = new JPanel(new net.miginfocom.swing.MigLayout(new net.miginfocom.layout.LC().insets("4 0 0 0")));
      feedingPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(feedingTitle));
      getComponent().add(feedingPanel);
    }
    final javax.swing.JCheckBox box = new javax.swing.JCheckBox(label);
    box.addActionListener(new java.awt.event.ActionListener() {
      @Override
      public void actionPerformed(java.awt.event.ActionEvent e) {
        onChange.run();
      }
    });
    feedingPanel.add(box);
    return box;
  }

  @Override
  public javax.swing.JPanel addCasteAbilityPanel(String title) {
    JPanel panel = new JPanel(new net.miginfocom.swing.MigLayout(new net.miginfocom.layout.LC().insets("4 0 0 0").wrapAfter(5)));
    panel.setBorder(javax.swing.BorderFactory.createTitledBorder(title));
    panel.setVisible(false);
    getComponent().add(panel);
    return panel;
  }

  private String feedingTitle = "";

  @Override
  public void setFeedingTitle(String title) {
    feedingTitle = title;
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
    }
    return content;
  }

  @Override
  public IToggleButtonTraitView<?> addGraceView(String label, int value, int maxValue, IModifiableCapTrait trait, boolean selected,
                                                IIconToggleButtonProperties properties) {
    return traitView.addTraitView(label, value, maxValue, trait, selected, properties);
  }
}
