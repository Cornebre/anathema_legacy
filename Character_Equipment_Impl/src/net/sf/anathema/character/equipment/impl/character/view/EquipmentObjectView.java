package net.sf.anathema.character.equipment.impl.character.view;

import net.miginfocom.swing.MigLayout;
import net.sf.anathema.character.equipment.character.view.IEquipmentObjectView;
import net.sf.anathema.character.impl.view.magic.AddToTaskPane;
import net.sf.anathema.character.library.taskpane.ITaskPaneGroupView;
import net.sf.anathema.interaction.Tool;
import net.sf.anathema.lib.gui.action.ActionWidgetFactory;
import net.sf.anathema.lib.gui.action.SmartToggleAction;
import net.sf.anathema.lib.gui.layout.LayoutUtils;
import net.sf.anathema.lib.model.BooleanModel;
import net.sf.anathema.swing.interaction.ActionInteraction;
import org.jdesktop.swingx.JXTaskPane;

import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.util.HashMap;
import java.util.Map;

public class EquipmentObjectView implements IEquipmentObjectView, ITaskPaneGroupView {
  private final JXTaskPane taskGroup = new JXTaskPane();
  private final JLabel descriptionLabel = new JLabel();
  private final Map<BooleanModel, JCheckBox> boxes = new HashMap<>();
  private final Map<BooleanModel, JPanel> boxPanels = new HashMap<>();
  private final java.util.List<java.awt.Component> actionComponents = new java.util.ArrayList<>();

  public EquipmentObjectView() {
    taskGroup.add(descriptionLabel);
  }

  @Override
  public void setItemTitle(String title) {
    taskGroup.setTitle(title);
  }

  @Override
  public void setItemDescription(String text) {
    descriptionLabel.setText(text);
    net.sf.anathema.lib.gui.swing.GuiUtilities.revalidate(taskGroup);
  }

  @Override
  public void clearContents() {
    for (JPanel panel : boxPanels.values()) {
      taskGroup.remove(panel);
    }
    boxes.clear();
    boxPanels.clear();
    net.sf.anathema.lib.gui.swing.GuiUtilities.revalidate(taskGroup);
  }

  @Override
  public void clearActions() {
    for (java.awt.Component action : actionComponents) {
      taskGroup.remove(action);
    }
    actionComponents.clear();
  }

  @Override
  public BooleanModel addStats(String description) {
    BooleanModel isSelectedModel = new BooleanModel();
    JCheckBox box = createCheckBox(isSelectedModel, description);
    boxes.put(isSelectedModel, box);
    JPanel panel = new JPanel(new MigLayout(LayoutUtils.withoutInsets().wrapAfter(1).gridGapY("0")));
    panel.add(box);
    taskGroup.add(panel, taskGroup.getContentPane().getComponentCount() - actionComponents.size());
    boxPanels.put(isSelectedModel, panel);
    return isSelectedModel;
  }

  @Override
  public BooleanModel addOptionFlag(BooleanModel base, String description) {
    BooleanModel isSelectedModel = new BooleanModel();
    JPanel basePanel = boxPanels.get(base);
    if (basePanel != null) {
      JPanel optionPanel = new JPanel(new MigLayout(LayoutUtils.withoutInsets().wrapAfter(2)));
      optionPanel.add(new JLabel("   ..."));
      JCheckBox box = createCheckBox(isSelectedModel, description);
      boxes.put(isSelectedModel, box);
      optionPanel.add(box);
      basePanel.add(optionPanel);
    }
    return isSelectedModel;
  }

  @Override
  public void setEnabled(BooleanModel model, boolean enabled) {
    boxes.get(model).setEnabled(enabled);
  }

  @Override
  public JXTaskPane getTaskGroup() {
    return taskGroup;
  }

  @Override
  public Tool addAction() {
    ActionInteraction tool = new ActionInteraction();
    java.util.List<java.awt.Component> before = java.util.Arrays.asList(taskGroup.getContentPane().getComponents());
    tool.addTo(new AddToTaskPane(taskGroup));
    for (java.awt.Component component : taskGroup.getContentPane().getComponents()) {
      if (!before.contains(component)) {
        actionComponents.add(component);
      }
    }
    return tool;
  }

  private JCheckBox createCheckBox(BooleanModel selectedModel, String description) {
    return ActionWidgetFactory.createCheckBox(
            new SmartToggleAction(selectedModel, description.replaceAll("&", "&&")));
  }
}