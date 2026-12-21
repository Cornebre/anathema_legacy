package net.sf.anathema.character.equipment.item.quality;

import net.sf.anathema.character.equipment.ItemQuality;
import net.sf.anathema.character.equipment.ItemQuality.Bonus;
import net.sf.anathema.character.equipment.ItemQuality.Level;
import net.sf.anathema.character.equipment.character.model.IEquipmentItem;
import net.sf.anathema.character.generic.equipment.weapon.IArmourStats;
import net.sf.anathema.character.generic.equipment.weapon.IEquipmentStats;
import net.sf.anathema.character.generic.equipment.weapon.IWeaponStats;
import net.sf.anathema.lib.resources.Resources;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.Component;
import java.awt.FlowLayout;
import java.text.MessageFormat;

/** Lets the player pick the quality of a mundane weapon or armour and spend the bonuses it grants. */
public class EquipmentQualityDialog {

  private static final String PREFIX = "Equipment.Quality.";
  private final Resources resources;
  private final IEquipmentItem item;
  private final ItemQuality quality;
  private final boolean weapon;
  private final boolean armour;
  private final boolean ranged;
  private final JPanel content = new JPanel();

  public EquipmentQualityDialog(Resources resources, IEquipmentItem item) {
    this.resources = resources;
    this.item = item;
    this.quality = item.getQuality().copy();
    boolean hasWeapon = false;
    boolean hasArmour = false;
    boolean hasRanged = false;
    for (IEquipmentStats stats : item.getStats()) {
      if (stats instanceof IWeaponStats) {
        hasWeapon = true;
        hasRanged = hasRanged || ((IWeaponStats) stats).isRangedCombat();
      }
      hasArmour = hasArmour || stats instanceof IArmourStats;
    }
    this.weapon = hasWeapon;
    this.armour = hasArmour;
    this.ranged = hasRanged;
    content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
  }

  /** Shows the dialog and stores the result in the item if confirmed. */
  public void show(Component parent) {
    rebuild();
    String title = MessageFormat.format(resources.getString(PREFIX + "Title"), item.getTitle());
    int result = JOptionPane.showConfirmDialog(parent, content, title, JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);
    if (result == JOptionPane.OK_OPTION) {
      item.setQuality(quality);
    }
  }

  private void rebuild() {
    content.removeAll();
    final JComboBox<Level> level = new JComboBox<>(Level.values());
    level.setSelectedItem(quality.getLevel());
    level.setRenderer(new LabelRenderer(resources, PREFIX));
    level.addActionListener(e -> {
      quality.setLevel((Level) level.getSelectedItem());
      rebuild();
    });
    content.add(row(new JLabel(resources.getString(PREFIX + "Level")), level));

    if (quality.getLevel() != Level.Mundane) {
      if (weapon) {
        addPicks(true);
      }
      if (armour) {
        addPicks(false);
      }
    }
    final JCheckBox gossamer = new JCheckBox(resources.getString(PREFIX + "Gossamer"), quality.isGossamer());
    gossamer.addActionListener(e -> {
      quality.setGossamer(gossamer.isSelected());
      rebuild();
    });
    content.add(row(gossamer));
    if (quality.isGossamer()) {
      if (weapon) {
        content.add(row(new JLabel(resources.getString(PREFIX + "GossamerWeapon"))));
        Bonus[] gossamerBonuses = {Bonus.Accuracy, Bonus.Damage, Bonus.Defence, Bonus.Rate};
        JPanel boxes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (final Bonus bonus : gossamerBonuses) {
          final JCheckBox box = new JCheckBox(label(bonus), quality.isGossamerPick(bonus));
          box.addActionListener(e -> {
            if (!quality.setGossamerPick(bonus, box.isSelected())) {
              box.setSelected(quality.isGossamerPick(bonus));
            }
          });
          boxes.add(box);
        }
        content.add(boxes);
      }
      if (armour) {
        content.add(row(new JLabel(resources.getString(PREFIX + "GossamerArmour"))));
      }
    }
    JTextArea note = new JTextArea(resources.getString(PREFIX + "Note"), 4, 40);
    note.setLineWrap(true);
    note.setWrapStyleWord(true);
    note.setEditable(false);
    note.setOpaque(false);
    content.add(note);
    content.revalidate();
    content.repaint();
    java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(content);
    if (window != null) {
      window.pack();
    }
  }

  private void addPicks(boolean forWeapon) {
    Bonus[] bonuses = forWeapon
            ? (ranged ? new Bonus[]{Bonus.Accuracy, Bonus.Damage, Bonus.Defence, Bonus.Rate, Bonus.Range}
            : new Bonus[]{Bonus.Accuracy, Bonus.Damage, Bonus.Defence, Bonus.Rate})
            : new Bonus[]{Bonus.Soak, Bonus.Mobility, Bonus.Fatigue};
    int ones = quality.getAllowedOnes(forWeapon);
    int twos = quality.getAllowedTwos(forWeapon);
    if (ones == 0 && twos == 0) {
      return;
    }
    content.add(row(new JLabel(MessageFormat.format(resources.getString(PREFIX + "Budget"), ones, twos))));
    for (final Bonus bonus : bonuses) {
      final JComboBox<Integer> pick = new JComboBox<>(new Integer[]{0, 1, 2});
      pick.setSelectedItem(quality.getPick(bonus));
      pick.setRenderer(new PlusRenderer());
      pick.addActionListener(e -> {
        if (!quality.setPick(bonus, (Integer) pick.getSelectedItem())) {
          pick.setSelectedItem(quality.getPick(bonus));
        }
      });
      content.add(row(new JLabel(label(bonus)), pick));
    }
  }

  private String label(Bonus bonus) {
    return resources.getString(PREFIX + "Bonus." + bonus.name());
  }

  private JPanel row(JComponent... components) {
    JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    panel.setBorder(BorderFactory.createEmptyBorder());
    for (JComponent component : components) {
      panel.add(component);
    }
    return panel;
  }

  private static class LabelRenderer extends javax.swing.DefaultListCellRenderer {
    private final Resources resources;
    private final String prefix;

    LabelRenderer(Resources resources, String prefix) {
      this.resources = resources;
      this.prefix = prefix;
    }

    @Override
    public Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index,
                                                  boolean isSelected, boolean cellHasFocus) {
      return super.getListCellRendererComponent(list, resources.getString(prefix + value), index, isSelected,
              cellHasFocus);
    }
  }

  private static class PlusRenderer extends javax.swing.DefaultListCellRenderer {
    @Override
    public Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index,
                                                  boolean isSelected, boolean cellHasFocus) {
      int number = (Integer) value;
      return super.getListCellRendererComponent(list, number == 0 ? "-" : "+" + number, index, isSelected,
              cellHasFocus);
    }
  }
}
