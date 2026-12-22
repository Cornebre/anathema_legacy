package net.sf.anathema.character.merits.view;

import net.miginfocom.layout.CC;
import net.miginfocom.layout.LC;
import net.miginfocom.swing.MigLayout;
import net.sf.anathema.character.generic.traits.types.AbilityType;
import net.sf.anathema.character.generic.traits.types.AttributeType;
import net.sf.anathema.character.generic.traits.types.VirtueType;
import net.sf.anathema.character.merits.model.MeritDefinition;
import net.sf.anathema.character.merits.model.MeritLibrary;
import net.sf.anathema.character.merits.model.MeritSelection;
import net.sf.anathema.character.merits.model.MeritsModel;
import net.sf.anathema.character.generic.framework.filter.ListFilter;
import net.sf.anathema.framework.presenter.resources.BasicUi;
import net.sf.anathema.framework.swing.IView;
import net.sf.anathema.lib.gui.icon.ImageProvider;
import net.sf.anathema.lib.control.IChangeListener;
import net.sf.anathema.lib.resources.Resources;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.Color;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MeritsView implements IView {
  private static final List<String> CATEGORY_ORDER = java.util.Arrays.asList("Physical", "Social", "Mental", "Spiritual", "Background",
          "Combat", "Supernatural", "Stunt");
  private final MeritsModel model;
  private final Resources resources;
  private final DefaultListModel<MeritDefinition> availableModel = new DefaultListModel<>();
  private final DefaultListModel<MeritSelection> selectedModel = new DefaultListModel<>();
  private final JList<MeritDefinition> availableList = new JList<>(availableModel);
  private final JList<MeritSelection> selectedList = new JList<>(selectedModel);
  private final JButton addButton = new JButton(new ImageProvider().getImageIcon(new BasicUi().getRightArrowIconPath()));
  private final JButton removeButton = new JButton(new ImageProvider().getImageIcon(new BasicUi().getLeftArrowIconPath()));
  private final JLabel bonusSpent = new JLabel();
  private final JLabel bonusGained = new JLabel();
  private final JLabel experienceSpent = new JLabel();
  private final JLabel experienceGained = new JLabel();
  private JPanel content;
  private ListFilter.Criteria filterCriteria = ListFilter.Criteria.NONE;

  public MeritsView(MeritsModel model, Resources resources) {
    this.model = model;
    this.resources = resources;
  }

  private String text(String key, String fallback) {
    try {
      String value = resources.getString(key);
      return value == null || value.startsWith("##") ? fallback : value;
    } catch (RuntimeException e) {
      return fallback;
    }
  }

  @Override
  public JComponent getComponent() {
    if (content != null) {
      return content;
    }
    content = new JPanel(new MigLayout(new LC().fill().wrapAfter(4)));
    availableList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    selectedList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    availableList.setCellRenderer(new AvailableRenderer());
    selectedList.setCellRenderer(new SelectedRenderer());
    JPanel buttons = new JPanel(new MigLayout("insets 0, wrap 1, gapy 4", "[fill]"));
    ListFilter filter = new ListFilter(text("MeritsAndFlaws.Tooltips.Filter", "Filter"));
    filter.setChoices(java.util.Arrays.asList("Merit", "Flaw"), CATEGORY_ORDER);
    filter.setListener(criteria -> {
      filterCriteria = criteria;
      refresh();
    });
    buttons.add(addButton);
    buttons.add(removeButton);
    buttons.add(filter.getButton());
    addButton.setToolTipText(text("MeritsAndFlaws.Tooltips.Add", "Add Merit or Flaw"));
    removeButton.setToolTipText(text("MeritsAndFlaws.Tooltips.Remove", "Remove Merit or Flaw"));
    content.add(new JScrollPane(availableList), new CC().grow().push().minWidth("260"));
    content.add(buttons, new CC().alignY("center"));
    content.add(new JScrollPane(selectedList), new CC().grow().push().minWidth("260"));
    content.add(createOverview(), new CC().alignY("top"));
    addButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        addSelected();
      }
    });
    removeButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        removeSelected();
      }
    });
    availableList.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        if (e.getClickCount() == 2) {
          addSelected();
        }
      }
    });
    selectedList.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        if (e.getClickCount() == 2) {
          removeSelected();
        }
      }
    });
    ListSelectionListener buttonUpdater = new ListSelectionListener() {
      @Override
      public void valueChanged(ListSelectionEvent e) {
        updateButtons();
      }
    };
    availableList.addListSelectionListener(buttonUpdater);
    selectedList.addListSelectionListener(buttonUpdater);
    model.addChangeListener(new IChangeListener() {
      @Override
      public void changeOccurred() {
        refresh();
      }
    });
    refresh();
    return content;
  }

  private JComponent createOverview() {
    JPanel panel = new JPanel(new MigLayout(new LC().wrapAfter(2).insets("4")));
    panel.setBorder(BorderFactory.createTitledBorder(text("MeritsAndFlaws.Overview", "Overview")));
    panel.add(new JLabel(text("MeritsAndFlaws.Overview.BonusSpent", "BP Spent")));
    panel.add(bonusSpent, new CC().alignX("right"));
    panel.add(new JLabel(text("MeritsAndFlaws.Overview.BonusGained", "BP Gained (max 10)")));
    panel.add(bonusGained, new CC().alignX("right"));
    panel.add(new JLabel(text("MeritsAndFlaws.Overview.ExperienceSpent", "XP Spent")));
    panel.add(experienceSpent, new CC().alignX("right"));
    panel.add(new JLabel(text("MeritsAndFlaws.Overview.ExperienceGained", "XP Gained")));
    panel.add(experienceGained, new CC().alignX("right"));
    return panel;
  }

  private void refresh() {
    MeritDefinition previous = availableList.getSelectedValue();
    availableModel.clear();
    List<MeritDefinition> definitions = new ArrayList<>(MeritLibrary.getDefinitions());
    Collections.sort(definitions, new Comparator<MeritDefinition>() {
      @Override
      public int compare(MeritDefinition a, MeritDefinition b) {
        if (a.isFlaw() != b.isFlaw()) {
          return a.isFlaw() ? 1 : -1;
        }
        int category = CATEGORY_ORDER.indexOf(a.getCategory()) - CATEGORY_ORDER.indexOf(b.getCategory());
        return category != 0 ? category : a.getBaseName().compareTo(b.getBaseName());
      }
    });
    for (MeritDefinition definition : definitions) {
      if (model.canStillBeAdded(definition) && (filterCriteria.isEmpty() || filterCriteria.matches(filterEntry(definition)))) {
        availableModel.addElement(definition);
      }
    }
    if (previous != null) {
      availableList.setSelectedValue(previous, true);
    }
    selectedModel.clear();
    for (MeritSelection selection : model.getSelections()) {
      selectedModel.addElement(selection);
    }
    int flawPoints = model.getUncappedCreationFlawPoints();
    bonusSpent.setText(String.valueOf(model.getCreationMeritCost()));
    bonusGained.setText(model.getCreationFlawGain() + (flawPoints > MeritsModel.MAXIMUM_FLAW_POINTS ? " (" + flawPoints + ")" : ""));
    experienceSpent.setText(String.valueOf(model.getExperienceCost()));
    experienceGained.setText(String.valueOf(model.getExperienceGain()));
    updateButtons();
  }

  private ListFilter.Entry filterEntry(MeritDefinition definition) {
    String description = definition.getTypeLabel() + " " + definition.getRequire().replace(";", ", ").replace("|", " or ") + " "
            + definition.getEffect();
    return new ListFilter.Entry(definition.getBaseName(), description, ListFilter.Entry.setOf(definition.isFlaw() ? "Flaw" : "Merit"),
            ListFilter.Entry.setOf(definition.getCategory()));
  }

  private void updateButtons() {
    addButton.setEnabled(availableList.getSelectedValue() != null);
    removeButton.setEnabled(selectedList.getSelectedValue() != null);
  }

  private void removeSelected() {
    MeritSelection selection = selectedList.getSelectedValue();
    if (selection != null) {
      model.remove(selection);
    }
  }

  private void addSelected() {
    MeritDefinition definition = availableList.getSelectedValue();
    if (definition == null) {
      return;
    }
    int[] costs = definition.getCostOptions(model.getCharacterType());
    JPanel panel = new JPanel(new MigLayout(new LC().wrapAfter(2)));
    panel.add(new JLabel(definition.getBaseName() + "  \u2014  " + definition.getTypeLabel() + ", Scroll of Heroes p. " + definition.getPage()),
            new CC().spanX(2));
    JComboBox<String> choiceBox = null;
    JTextField choiceField = null;
    if (definition.getChoice() == MeritDefinition.Choice.Text) {
      choiceField = new JTextField(20);
      panel.add(new JLabel(text("MeritsAndFlaws.Dialog.Detail", "Detail")));
      panel.add(choiceField);
    } else if (definition.getChoice() != MeritDefinition.Choice.None) {
      choiceBox = new JComboBox<>(getChoices(definition.getChoice()));
      panel.add(new JLabel(definition.getChoice().name()));
      panel.add(choiceBox);
    }
    JComboBox<Integer> costBox = new JComboBox<>();
    for (int cost : costs) {
      costBox.addItem(cost);
    }
    if (costs.length > 1) {
      panel.add(new JLabel(definition.isFlaw() ? text("MeritsAndFlaws.Dialog.Value", "Value (points)") : text("MeritsAndFlaws.Dialog.Cost",
              "Cost (points)")));
      panel.add(costBox);
    } else {
      panel.add(new JLabel((definition.isFlaw() ? "Value: " : "Cost: ") + costs[0] + " pt."), new CC().spanX(2));
    }
    boolean experienced = model.isCharacterExperienced();
    panel.add(new JLabel(experienced ? "Experienced: a Merit costs 2\u00d7 its cost in XP, a Flaw grants 2\u00d7 its value (p. 49)."
            : "Character creation: bonus points (Flaws grant at most 10)."), new CC().spanX(2));
    int answer = JOptionPane.showConfirmDialog(content, panel, definition.getBaseName(), JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);
    if (answer != JOptionPane.OK_OPTION) {
      return;
    }
    String choice = choiceBox != null ? (String) choiceBox.getSelectedItem() : choiceField != null ? choiceField.getText().trim() : "";
    if (definition.getEffect().endsWith("Cap") && model.isTaken(definition, choice)) {
      JOptionPane.showMessageDialog(content, definition.getDisplayName(choice) + " is already taken.");
      return;
    }
    List<String> unmet = model.getUnmetRequirements(definition, choice);
    if (!unmet.isEmpty()) {
      int confirm = JOptionPane.showConfirmDialog(content, "Requirements not met: " + join(unmet) + "\nAdd anyway (Storyteller approval)?",
              definition.getBaseName(), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
      if (confirm != JOptionPane.YES_OPTION) {
        return;
      }
    }
    model.add(new MeritSelection(definition, (Integer) costBox.getSelectedItem(), choice, experienced));
  }

  private static String join(List<String> parts) {
    StringBuilder builder = new StringBuilder();
    for (String part : parts) {
      if (builder.length() > 0) {
        builder.append(", ");
      }
      builder.append(part);
    }
    return builder.toString();
  }

  private String[] getChoices(MeritDefinition.Choice choice) {
    List<String> ids = new ArrayList<>();
    switch (choice) {
      case Attribute:
        for (AttributeType type : AttributeType.values()) {
          ids.add(type.getId());
        }
        break;
      case Ability:
        for (AbilityType type : AbilityType.values()) {
          ids.add(type.getId());
        }
        break;
      case Virtue:
        for (VirtueType type : VirtueType.values()) {
          ids.add(type.getId());
        }
        break;
      default:
    }
    return ids.toArray(new String[ids.size()]);
  }

  private String tooltip(MeritDefinition definition) {
    StringBuilder builder = new StringBuilder("<html>");
    builder.append(definition.getTypeLabel()).append(" \u2014 Scroll of Heroes p. ").append(definition.getPage());
    builder.append("<br>").append(definition.isFlaw() ? "Value: " : "Cost: ").append(definition.getCostSpec(model.getCharacterType())).append(
            " pt.");
    if (!definition.getRequire().isEmpty()) {
      builder.append("<br>Requires: ").append(definition.getRequire().replace(";", ", ").replace("|", " or "));
    }
    if (!definition.getEffect().isEmpty()) {
      builder.append("<br>Applied in Anathema: ").append(definition.getEffect());
    }
    return builder.append("</html>").toString();
  }

  private class AvailableRenderer extends DefaultListCellRenderer {
    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
      MeritDefinition definition = (MeritDefinition) value;
      String label = "(" + definition.getTypeLabel() + ") " + definition.getBaseName() + "  [" + definition.getCostSpec(
              model.getCharacterType()) + "]";
      JLabel component = (JLabel) super.getListCellRendererComponent(list, label, index, isSelected, cellHasFocus);
      boolean choiceDependent = definition.getRequire().contains("Choice");
      if (!choiceDependent && !model.getUnmetRequirements(definition, "").isEmpty()) {
        component.setForeground(isSelected ? Color.LIGHT_GRAY : Color.GRAY);
      }
      component.setToolTipText(tooltip(definition));
      return component;
    }
  }

  private class SelectedRenderer extends DefaultListCellRenderer {
    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
      MeritSelection selection = (MeritSelection) value;
      String label = (selection.getDefinition().isFlaw() ? "Flaw: " : "") + selection.getDisplayName() + "  (" + selection.getPoints() + " pt" + (
              selection.getPoints() > 1 ? "s" : "") + (selection.isExperienced() ? ", XP" : ", BP") + ")";
      JLabel component = (JLabel) super.getListCellRendererComponent(list, label, index, isSelected, cellHasFocus);
      component.setToolTipText(tooltip(selection.getDefinition()));
      return component;
    }
  }
}
