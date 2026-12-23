package net.sf.anathema.character.fairfolk.graces;

import net.miginfocom.layout.CC;
import net.miginfocom.layout.LC;
import net.miginfocom.swing.MigLayout;
import net.sf.anathema.character.fairfolk.caste.FairFolkCaste;
import net.sf.anathema.character.fairfolk.grace.GraceLinks;
import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.generic.traits.types.GraceType;
import net.sf.anathema.lib.resources.Resources;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Asks a commoner's player what the noble they become will be: second Major Grace, caste and Abilities. */
class NobleConversionDialog {

  private static final int FAVORED_LIMIT = 3;

  private final Resources resources;
  private final IGraceModel model;
  private final JComboBox<Named> graceBox = new JComboBox<>();
  private final JComboBox<Named> casteBox = new JComboBox<>();
  private final JPanel castePanel = panel("FairFolk.Noble.CasteAbilities");
  private final JPanel favoredPanel = panel("FairFolk.Noble.Favored");
  private final Map<ITraitType, JCheckBox> casteAbilities = new LinkedHashMap<>();
  private final Map<ITraitType, JCheckBox> favored = new LinkedHashMap<>();
  private final JButton confirm = new JButton();
  private GraceType ascendantMajor;

  NobleConversionDialog(Resources resources, IGraceModel model) {
    this.resources = resources;
    this.model = model;
  }

  /** The chosen conversion, or null if the player cancels. */
  NobleConversion show(JComponent parent) {
    ascendantMajor = model.getCommonerGrace();
    GraceType second = null;
    for (GraceType type : GraceLinks.PURCHASABLE) {
      if (type != ascendantMajor) {
        graceBox.addItem(new Named(type.getId(), resources.getString(type.getId())));
        if (model.isMajorGrace(type)) {
          second = type;
        }
      }
    }
    if (second != null) {
      graceBox.setSelectedItem(new Named(second.getId(), ""));
    }
    for (final ITraitType ability : model.getAbilities()) {
      JCheckBox box = new JCheckBox(resources.getString(ability.getId()), model.isFavoredAbility(ability));
      box.addActionListener(refresh());
      favored.put(ability, box);
      favoredPanel.add(box);
    }
    graceBox.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        updateCastes();
      }
    });

    JPanel content = new JPanel(new MigLayout(new LC().wrapAfter(1).insets("4")));
    content.add(new JLabel(resources.getString("FairFolk.Noble.Major")), new CC().split(2));
    content.add(graceBox);
    content.add(new JLabel(resources.getString("FairFolk.Noble.Caste")), new CC().split(2));
    content.add(casteBox);
    content.add(castePanel, new CC().growX());
    content.add(favoredPanel, new CC().growX());
    content.add(new JLabel(resources.getString("FairFolk.Noble.Effects")));
    updateCastes();

    confirm.setText(resources.getString("FairFolk.Noble.Confirm"));
    final JButton cancel = new JButton(resources.getString("FairFolk.Noble.Cancel"));
    final JOptionPane pane = new JOptionPane(content, JOptionPane.PLAIN_MESSAGE, JOptionPane.DEFAULT_OPTION, null,
            new Object[]{confirm, cancel}, cancel);
    for (final JButton button : new JButton[]{confirm, cancel}) {
      button.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
          pane.setValue(button);
        }
      });
    }
    Window window = SwingUtilities.getWindowAncestor(parent);
    pane.createDialog(window, resources.getString("FairFolk.Noble.Title")).setVisible(true);
    if (pane.getValue() != confirm) {
      return null;
    }
    JOptionPane.showMessageDialog(window, resources.getString("FairFolk.Noble.GapingReminder"),
            resources.getString("FairFolk.Noble.Title"), JOptionPane.INFORMATION_MESSAGE);
    return createConversion();
  }

  private JPanel panel(String titleKey) {
    JPanel panel = new JPanel(new MigLayout(new LC().wrapAfter(5).insets("2")));
    return panel;
  }

  private GraceType chosenGrace() {
    return GraceType.valueOf(((Named) graceBox.getSelectedItem()).id);
  }

  private void updateCastes() {
    castePanel.setBorder(BorderFactory.createTitledBorder(resources.getString("FairFolk.Noble.CasteAbilities")));
    favoredPanel.setBorder(BorderFactory.createTitledBorder(resources.getString("FairFolk.Noble.Favored")));
    FairFolkCaste first = model.getCasteOfGrace(ascendantMajor);
    FairFolkCaste second = model.getCasteOfGrace(chosenGrace());
    DefaultComboBoxModel<Named> castes = new DefaultComboBoxModel<>();
    for (FairFolkCaste caste : FairFolkCaste.noblesOf(first, second)) {
      castes.addElement(new Named(caste.getId(), resources.getString("Caste." + caste.getId())));
    }
    casteBox.setModel(castes);
    List<ITraitType> chosen = new ArrayList<>();
    for (Map.Entry<ITraitType, JCheckBox> entry : casteAbilities.entrySet()) {
      if (entry.getValue().isSelected()) {
        chosen.add(entry.getKey());
      }
    }
    boolean firstTime = casteAbilities.isEmpty();
    casteAbilities.clear();
    castePanel.removeAll();
    for (ITraitType ability : model.getAbilities()) {
      boolean current = model.isAbilityOfCaste(ability, first);
      if (!current && !model.isAbilityOfCaste(ability, second)) {
        continue;
      }
      JCheckBox box = new JCheckBox(resources.getString(ability.getId()), firstTime ? current : chosen.contains(ability));
      box.addActionListener(refresh());
      casteAbilities.put(ability, box);
      castePanel.add(box);
    }
    updateState();
    castePanel.revalidate();
    castePanel.repaint();
  }

  private ActionListener refresh() {
    return new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        updateState();
      }
    };
  }

  /** Five Caste Abilities exactly, at most three others Favored. */
  private void updateState() {
    int casteCount = selected(casteAbilities).size();
    for (Map.Entry<ITraitType, JCheckBox> entry : favored.entrySet()) {
      JCheckBox casteBoxOfAbility = casteAbilities.get(entry.getKey());
      if (casteBoxOfAbility != null && casteBoxOfAbility.isSelected()) {
        entry.getValue().setSelected(false);
      }
    }
    int favoredCount = selected(favored).size();
    for (Map.Entry<ITraitType, JCheckBox> entry : casteAbilities.entrySet()) {
      entry.getValue().setEnabled(entry.getValue().isSelected() || casteCount < CasteAbilityChoice.LIMIT);
    }
    for (Map.Entry<ITraitType, JCheckBox> entry : favored.entrySet()) {
      JCheckBox casteBoxOfAbility = casteAbilities.get(entry.getKey());
      boolean isCaste = casteBoxOfAbility != null && casteBoxOfAbility.isSelected();
      entry.getValue().setEnabled(!isCaste && (entry.getValue().isSelected() || favoredCount < FAVORED_LIMIT));
    }
    confirm.setEnabled(casteCount == CasteAbilityChoice.LIMIT && casteBox.getItemCount() > 0);
  }

  private static List<String> selected(Map<ITraitType, JCheckBox> boxes) {
    List<String> result = new ArrayList<>();
    for (Map.Entry<ITraitType, JCheckBox> entry : boxes.entrySet()) {
      if (entry.getValue().isSelected()) {
        result.add(entry.getKey().getId());
      }
    }
    return result;
  }

  private NobleConversion createConversion() {
    List<String> majors = new ArrayList<>();
    majors.add(ascendantMajor.getId());
    majors.add(chosenGrace().getId());
    return new NobleConversion(((Named) casteBox.getSelectedItem()).id, majors, selected(casteAbilities), selected(favored));
  }

  private static class Named {
    private final String id;
    private final String label;

    Named(String id, String label) {
      this.id = id;
      this.label = label;
    }

    @Override
    public String toString() {
      return label;
    }

    @Override
    public boolean equals(Object other) {
      return other instanceof Named && ((Named) other).id.equals(id);
    }

    @Override
    public int hashCode() {
      return id.hashCode();
    }
  }
}
