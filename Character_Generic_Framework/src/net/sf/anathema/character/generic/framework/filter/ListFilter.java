package net.sf.anathema.character.generic.framework.filter;

import net.miginfocom.swing.MigLayout;

import javax.swing.ButtonGroup;
import javax.swing.Icon;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;

/**
 * A magnifier toggle button. Pressing it opens a form (name, description, types, tags) whose result is handed to the listener
 * as {@link Criteria}. The button stays pressed while a filter is active.
 */
public class ListFilter {

  /** What a list entry looks like to the filter. */
  public static class Entry {
    private final String name;
    private final String description;
    private final Set<String> types;
    private final Set<String> tags;

    public Entry(String name, String description, Set<String> types, Set<String> tags) {
      this.name = name == null ? "" : name;
      this.description = description == null ? "" : description;
      this.types = types;
      this.tags = tags;
    }

    public Set<String> tags() {
      return tags;
    }

    public static Set<String> setOf(String... values) {
      Set<String> set = new LinkedHashSet<>();
      Collections.addAll(set, values);
      return set;
    }
  }

  public static class Criteria {
    public static final Criteria NONE = new Criteria("", "", Collections.<String>emptySet(), Collections.<String>emptySet(), false);
    private final String name;
    private final String description;
    private final Set<String> types;
    private final Set<String> tags;
    private final boolean allTags;

    public Criteria(String name, String description, Set<String> types, Set<String> tags, boolean allTags) {
      this.name = name.trim();
      this.description = description.trim();
      this.types = types;
      this.tags = tags;
      this.allTags = allTags;
    }

    public boolean isEmpty() {
      return name.isEmpty() && description.isEmpty() && types.isEmpty() && tags.isEmpty();
    }

    public boolean matches(Entry entry) {
      if (!containsAllWords(entry.name, name) || !containsAllWords(entry.description, description)) {
        return false;
      }
      if (!types.isEmpty() && Collections.disjoint(types, entry.types)) {
        return false;
      }
      if (!tags.isEmpty()) {
        return allTags ? entry.tags.containsAll(tags) : !Collections.disjoint(tags, entry.tags);
      }
      return true;
    }

    private static boolean containsAllWords(String text, String words) {
      String haystack = text.toLowerCase(Locale.ROOT);
      for (String word : words.toLowerCase(Locale.ROOT).split("\\s+")) {
        if (!word.isEmpty() && !haystack.contains(word)) {
          return false;
        }
      }
      return true;
    }

    String summary() {
      List<String> parts = new ArrayList<>();
      if (!name.isEmpty()) {
        parts.add("name: " + name);
      }
      if (!description.isEmpty()) {
        parts.add("text: " + description);
      }
      if (!types.isEmpty()) {
        parts.add("type: " + String.join("/", types));
      }
      if (!tags.isEmpty()) {
        parts.add("tags (" + (allTags ? "all" : "any") + "): " + String.join(", ", tags));
      }
      return String.join("; ", parts);
    }
  }

  private final JToggleButton button = new JToggleButton(new MagnifierIcon());
  private final String tooltip;
  private List<String> types = Collections.emptyList();
  private List<String> tags = Collections.emptyList();
  private Criteria criteria = Criteria.NONE;
  private Consumer<Criteria> listener = c -> { };

  public ListFilter(String tooltip) {
    this.tooltip = tooltip;
    button.setToolTipText(tooltip);
    button.addActionListener(e -> showDialog());
  }

  /** The values offered in the form; the tag section is left out when there are no tags. */
  public void setChoices(List<String> types, List<String> tags) {
    this.types = types;
    List<String> sortedTags = new ArrayList<>(tags);
    sortedTags.sort(String.CASE_INSENSITIVE_ORDER);
    this.tags = sortedTags;
  }

  public JToggleButton getButton() {
    return button;
  }

  public void setListener(Consumer<Criteria> listener) {
    this.listener = listener;
  }

  public Criteria getCriteria() {
    return criteria;
  }

  private void apply(Criteria newCriteria) {
    criteria = newCriteria;
    button.setSelected(!criteria.isEmpty());
    button.setToolTipText(criteria.isEmpty() ? tooltip : tooltip + " \u2014 " + criteria.summary());
    listener.accept(criteria);
  }

  private void showDialog() {
    button.setSelected(!criteria.isEmpty());
    JTextField nameField = new JTextField(criteria.name, 20);
    JTextField descriptionField = new JTextField(criteria.description, 20);
    JPanel panel = new JPanel(new MigLayout("wrap 2", "[][grow,fill]"));
    panel.add(new JLabel("Name"));
    panel.add(nameField);
    panel.add(new JLabel("Text"));
    panel.add(descriptionField);
    descriptionField.setToolTipText("Searches descriptions, effects and requirements");
    List<JCheckBox> typeBoxes = new ArrayList<>();
    if (!types.isEmpty()) {
      JPanel typePanel = new JPanel(new MigLayout("insets 0, wrap 3"));
      for (String type : types) {
        JCheckBox box = new JCheckBox(type, criteria.types.contains(type));
        typeBoxes.add(box);
        typePanel.add(box);
      }
      panel.add(new JLabel("Type"), "top");
      panel.add(typePanel);
    }
    JList<String> tagList = new JList<>(tags.toArray(new String[0]));
    JRadioButton allTags = new JRadioButton("All selected tags", criteria.allTags);
    JRadioButton anyTag = new JRadioButton("Any selected tag", !criteria.allTags);
    if (!tags.isEmpty()) {
      tagList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
      tagList.setVisibleRowCount(6);
      for (int i = 0; i < tags.size(); i++) {
        if (criteria.tags.contains(tags.get(i))) {
          tagList.addSelectionInterval(i, i);
        }
      }
      JScrollPane scroll = new JScrollPane(tagList);
      scroll.setPreferredSize(new Dimension(200, 120));
      ButtonGroup group = new ButtonGroup();
      group.add(allTags);
      group.add(anyTag);
      panel.add(new JLabel("Tags"), "top");
      panel.add(scroll);
      panel.add(new JLabel());
      JPanel mode = new JPanel(new MigLayout("insets 0"));
      mode.add(anyTag);
      mode.add(allTags);
      panel.add(mode);
    }
    Object[] options = {"Apply", "Clear", "Cancel"};
    int answer = JOptionPane.showOptionDialog(button, panel, tooltip, JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null,
            options, options[0]);
    if (answer == 1) {
      apply(Criteria.NONE);
    } else if (answer == 0) {
      Set<String> chosenTypes = new LinkedHashSet<>();
      for (JCheckBox box : typeBoxes) {
        if (box.isSelected()) {
          chosenTypes.add(box.getText());
        }
      }
      apply(new Criteria(nameField.getText(), descriptionField.getText(), chosenTypes, new LinkedHashSet<>(tagList.getSelectedValuesList()),
              allTags.isSelected()));
    }
    button.setSelected(!criteria.isEmpty());
  }

  private static class MagnifierIcon implements Icon {
    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
      Graphics2D g2 = (Graphics2D) g.create();
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g2.setColor(c.getForeground());
      g2.setStroke(new BasicStroke(1.8f));
      g2.drawOval(x + 2, y + 2, 8, 8);
      g2.drawLine(x + 9, y + 9, x + 14, y + 14);
      g2.dispose();
    }

    @Override
    public int getIconWidth() {
      return 16;
    }

    @Override
    public int getIconHeight() {
      return 16;
    }
  }
}
