package net.sf.anathema.character.fairfolk.assumption;

import net.miginfocom.layout.CC;
import net.miginfocom.layout.LC;
import net.miginfocom.swing.MigLayout;
import net.sf.anathema.character.generic.magic.ICharm;
import net.sf.anathema.character.mutations.model.IMutation;
import net.sf.anathema.framework.swing.IView;
import net.sf.anathema.lib.resources.Resources;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.HierarchyEvent;
import java.awt.event.HierarchyListener;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Set;

/** A list of forms on the left, the content of the selected one on the right. */
public class AssumptionView implements IView {

  private final AssumptionModel model;
  private final Resources resources;
  private final JPanel content = new JPanel(new MigLayout(new LC().fill(), new net.miginfocom.layout.AC().size("180!").gap().grow().gap().grow()));
  private final DefaultListModel<AssumptionForm> listModel = new DefaultListModel<>();
  private final JList<AssumptionForm> list = new JList<>(listModel);
  private final JTextField name = new JTextField();
  private final JTextArea notes = new JTextArea(4, 40);
  private final JPanel charms = new JPanel(new MigLayout(new LC().wrapAfter(1).gridGapY("0")));
  private final JPanel mutations = new JPanel(new MigLayout(new LC().wrapAfter(1).gridGapY("0")));
  private final JButton remove;
  private boolean updating = false;

  public AssumptionView(AssumptionModel model, Resources resources) {
    this.model = model;
    this.resources = resources;
    list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    JButton add = new JButton(resources.getString("FairFolk.Assumptions.New"));
    remove = new JButton(resources.getString("FairFolk.Assumptions.Remove"));
    JPanel left = new JPanel(new MigLayout(new LC().insets("0").fill().wrapAfter(2)));
    left.add(new JScrollPane(list), new CC().spanX().grow().pushY());
    left.add(add);
    left.add(remove);
    content.add(left, new CC().spanY(5).grow());
    content.add(new JLabel(resources.getString("FairFolk.Assumptions.Name")), new CC().split(2).spanX());
    content.add(name, new CC().growX().pushX().wrap());
    content.add(new JLabel(resources.getString("FairFolk.Assumptions.Charms")));
    content.add(new JLabel(resources.getString("FairFolk.Assumptions.Mutations")), new CC().wrap());
    content.add(scroll(charms), new CC().grow().pushY());
    content.add(scroll(mutations), new CC().grow().pushY().wrap());
    content.add(new JLabel(resources.getString("FairFolk.Assumptions.Notes")), new CC().spanX());
    content.add(new JScrollPane(notes), new CC().spanX().growX().height("80:80:"));
    notes.setLineWrap(true);
    notes.setWrapStyleWord(true);
    initListening(add);
    for (AssumptionForm form : model.getForms()) {
      listModel.addElement(form);
    }
    if (!listModel.isEmpty()) {
      list.setSelectedIndex(0);
    }
    showSelection();
  }

  private JScrollPane scroll(JPanel panel) {
    JScrollPane pane = new JScrollPane(panel);
    pane.getVerticalScrollBar().setUnitIncrement(16);
    return pane;
  }

  private void initListening(JButton add) {
    add.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent event) {
        AssumptionForm form = new AssumptionForm();
        form.name = resources.getString("FairFolk.Assumptions.DefaultName") + " " + (listModel.size() + 1);
        model.getForms().add(form);
        listModel.addElement(form);
        list.setSelectedIndex(listModel.size() - 1);
        model.fireChanged();
      }
    });
    remove.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent event) {
        AssumptionForm form = list.getSelectedValue();
        if (form == null) {
          return;
        }
        model.getForms().remove(form);
        listModel.removeElement(form);
        if (!listModel.isEmpty()) {
          list.setSelectedIndex(0);
        }
        model.fireChanged();
      }
    });
    list.addListSelectionListener(new ListSelectionListener() {
      @Override
      public void valueChanged(ListSelectionEvent event) {
        showSelection();
      }
    });
    DocumentListener textListener = new DocumentListener() {
      @Override
      public void insertUpdate(DocumentEvent event) {
        store();
      }

      @Override
      public void removeUpdate(DocumentEvent event) {
        store();
      }

      @Override
      public void changedUpdate(DocumentEvent event) {
        store();
      }
    };
    name.getDocument().addDocumentListener(textListener);
    notes.getDocument().addDocumentListener(textListener);
    // Charms may have been learned since the tab was last shown
    content.addHierarchyListener(new HierarchyListener() {
      @Override
      public void hierarchyChanged(HierarchyEvent event) {
        if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && content.isShowing()) {
          showSelection();
        }
      }
    });
  }

  private void store() {
    AssumptionForm form = list.getSelectedValue();
    if (updating || form == null) {
      return;
    }
    form.name = name.getText();
    form.notes = notes.getText();
    list.repaint();
    model.fireChanged();
  }

  private void showSelection() {
    AssumptionForm form = list.getSelectedValue();
    updating = true;
    name.setText(form == null ? "" : form.name);
    notes.setText(form == null ? "" : form.notes);
    updating = false;
    name.setEnabled(form != null);
    notes.setEnabled(form != null);
    remove.setEnabled(form != null);
    charms.removeAll();
    mutations.removeAll();
    if (form != null) {
      for (ICharm charm : model.getFormCharms()) {
        addBox(charms, resources.getString(charm.getId()), charm.getId(), form.charmIds);
      }
      if (charms.getComponentCount() == 0) {
        charms.add(new JLabel(resources.getString("FairFolk.Assumptions.NoCharms")));
      }
      IMutation[] all = AssumptionModel.getMutations();
      Arrays.sort(all, new Comparator<IMutation>() {
        @Override
        public int compare(IMutation first, IMutation second) {
          return mutationName(first).compareTo(mutationName(second));
        }
      });
      for (IMutation mutation : all) {
        addBox(mutations, mutationName(mutation) + " (" + mutation.getCost() + ")", mutation.getId(), form.mutationIds);
      }
    }
    content.revalidate();
    content.repaint();
  }

  private String mutationName(IMutation mutation) {
    return resources.getString("Mutations.Mutation." + mutation.getId());
  }

  private void addBox(JPanel panel, String label, final String id, final Set<String> selection) {
    final JCheckBox box = new JCheckBox(label, selection.contains(id));
    box.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent event) {
        if (box.isSelected()) {
          selection.add(id);
        } else {
          selection.remove(id);
        }
        model.fireChanged();
      }
    });
    panel.add(box);
  }

  @Override
  public JComponent getComponent() {
    return content;
  }
}
