package net.sf.anathema.character.equipment.character.view;

import net.sf.anathema.interaction.Tool;
import net.sf.anathema.lib.model.BooleanModel;

public interface IEquipmentObjectView {

  void setItemTitle(String title);

  void setItemDescription(String text);
  
  void clearContents();

  /** Removes the action buttons (quality, remove, ...), so that they can be added again. */
  void clearActions();
  
  BooleanModel addStats(String description);
  
  BooleanModel addOptionFlag(BooleanModel base, String description);

  void setEnabled(BooleanModel model, boolean enabled);

  Tool addAction();
}