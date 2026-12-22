package net.sf.anathema.character.equipment.character.view;

import net.sf.anathema.interaction.Tool;
import net.sf.anathema.lib.gui.selection.IListObjectSelectionView;

public interface IEquipmentAdditionalView {

  IListObjectSelectionView<String> getEquipmentTemplatePickList();

  IEquipmentObjectView addEquipmentObjectView();

  void removeEquipmentObjectView(IEquipmentObjectView objectView);

  Tool addToolButton();

  net.sf.anathema.character.generic.framework.filter.ListFilter getTemplateFilter();

  IMagicalMaterialView getMagicMaterialView();

  void revalidateEquipmentViews();
}