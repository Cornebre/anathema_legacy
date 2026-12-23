package net.sf.anathema.character.fairfolk.graces;

import net.sf.anathema.character.library.intvalue.IIconToggleButtonProperties;
import net.sf.anathema.character.library.intvalue.IToggleButtonTraitView;
import net.sf.anathema.character.library.trait.IModifiableCapTrait;

public interface IGraceView {

  void addInversionButton(String label, Runnable action);

  void setInversionEnabled(boolean enabled);

  javax.swing.JCheckBox addFeedingBox(String label, Runnable onChange);

  void setFeedingTitle(String title);

  /** A bordered, initially hidden panel for the presenter to fill. */
  javax.swing.JPanel addCasteAbilityPanel(String title);

  void startGroup(String groupLabel);

  IToggleButtonTraitView<?> addGraceView(String label, int value, int maxValue, IModifiableCapTrait trait, boolean selected,
                                         IIconToggleButtonProperties properties);
}
