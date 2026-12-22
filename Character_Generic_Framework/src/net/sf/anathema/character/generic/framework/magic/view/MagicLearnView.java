package net.sf.anathema.character.generic.framework.magic.view;

import net.miginfocom.layout.CC;
import net.sf.anathema.interaction.Command;
import net.sf.anathema.interaction.Tool;
import net.sf.anathema.lib.file.RelativePath;
import net.sf.anathema.lib.gui.list.ComponentEnablingListSelectionListener;
import net.sf.anathema.lib.util.Identified;
import net.sf.anathema.swing.interaction.ActionInteraction;
import net.sf.anathema.view.interaction.AddToButton;
import org.jmock.example.announcer.Announcer;

import net.sf.anathema.character.generic.framework.filter.ListFilter;

import javax.swing.AbstractButton;
import javax.swing.Action;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

import static javax.swing.ListSelectionModel.SINGLE_SELECTION;

public class MagicLearnView implements IMagicLearnView {

  private final Announcer<IMagicViewListener> control = Announcer.to(IMagicViewListener.class);
  private final DefaultListModel allOptions = new DefaultListModel();
  private final JList learnOptionsList = new JList(new DefaultListModel());
  private ListFilter filter;
  private Function<Object, ListFilter.Entry> entryProvider;
  private final JList learnedList = new JList(new DefaultListModel());
  private final List<AbstractButton> centerButtons = new ArrayList<>();
  private final List<JButton> endButtons = new ArrayList<>();

  public void init(final IMagicLearnProperties properties) {
    learnOptionsList.setCellRenderer(properties.getAvailableMagicRenderer());
    learnOptionsList.setSelectionMode(SINGLE_SELECTION);
    learnedList.setCellRenderer(properties.getLearnedMagicRenderer());
    final JButton addButton = createAddMagicButton(properties.getAddButtonIconPath(), properties.getAddButtonToolTip());
    addOptionListListener(new ListSelectionListener() {
      @Override
      public void valueChanged(ListSelectionEvent e) {
        addButton.setEnabled(properties.isMagicSelectionAvailable(learnOptionsList.getSelectedValue()));
      }
    });
    JButton removeButton = createRemoveMagicButton(properties.getRemoveButtonIconPath(),
            properties.getRemoveButtonToolTip());
    centerButtons.add(addButton);
    centerButtons.add(removeButton);
    addSelectionListListener(createLearnedListListener(removeButton, learnedList));
  }

  protected ListSelectionListener createLearnedListListener(JButton button, JList list) {
    return new ComponentEnablingListSelectionListener(button, list);
  }

  private JButton createAddMagicButton(RelativePath icon, String tooltip) {
    Command command = new Command() {
      @Override
      public void execute() {
        fireMagicAdded(learnOptionsList.getSelectedValuesList());
      }
    };
    return createButtonFromInteraction(icon, tooltip, command);
  }

  private JButton createRemoveMagicButton(RelativePath icon, String tooltip) {
    Command command = new Command() {
      @Override
      public void execute() {
        fireMagicRemoved(learnedList.getSelectedValuesList());
      }
    };
    return createButtonFromInteraction(icon, tooltip, command);
  }

  private JButton createButtonFromInteraction(RelativePath icon, String tooltip, Command command) {
    ActionInteraction interaction = new ActionInteraction();
    interaction.setIcon(icon);
    interaction.setTooltip(tooltip);
    interaction.setCommand(command);
    return createButton(interaction);
  }

  private JButton createButton(ActionInteraction tool) {
    tool.disable();
    JButton jButton = new JButton();
    tool.addTo(new AddToButton(jButton));
    return jButton;
  }

  private void fireMagicRemoved(List<Object> removedMagics) {
    Object[] objects = removedMagics.toArray(new Object[removedMagics.size()]);
    control.announce().magicRemoved(objects);
  }

  private void fireMagicAdded(List<Object> addedMagics) {
    Object[] objects = addedMagics.toArray(new Object[addedMagics.size()]);
    control.announce().magicAdded(objects);
  }

  @Override
  public void setMagicOptions(Object[] magics) {
    exchangeObjects(allOptions, magics);
    refilter();
  }

  private void exchangeObjects(DefaultListModel listModel, Object[] magic) {
    listModel.clear();
    for (Object spell : magic) {
      listModel.addElement(spell);
    }
  }

  /** Adds a filter button below the arrows. The provider describes each option to the filter form. */
  public void enableFilter(Function<Object, ListFilter.Entry> provider, List<String> types, List<String> tags) {
    this.entryProvider = provider;
    filter = new ListFilter("Filter");
    filter.setChoices(types, tags);
    filter.setListener(criteria -> refilter());
    centerButtons.add(filter.getButton());
  }

  private void refilter() {
    ListFilter.Criteria criteria = filter == null ? ListFilter.Criteria.NONE : filter.getCriteria();
    DefaultListModel shown = (DefaultListModel) learnOptionsList.getModel();
    Object selected = learnOptionsList.getSelectedValue();
    shown.clear();
    for (int index = 0; index < allOptions.getSize(); index++) {
      Object option = allOptions.get(index);
      if (criteria.isEmpty() || criteria.matches(entryProvider.apply(option))) {
        shown.addElement(option);
      }
    }
    if (selected != null && shown.contains(selected)) {
      learnOptionsList.setSelectedValue(selected, true);
    }
  }

  @Override
  public void setLearnedMagic(Object[] magics) {
    exchangeObjects((DefaultListModel) learnedList.getModel(), magics);
  }

  @Override
  public void addMagicViewListener(IMagicViewListener listener) {
    control.addListener(listener);
  }

  public JButton addAdditionalAction(Action action) {
    JButton button = new JButton(action);
    endButtons.add(button);
    return button;
  }

  public Tool addAdditionalTool() {
    ActionInteraction interaction = new ActionInteraction();
    JButton button = new JButton();
    endButtons.add(button);
    interaction.addTo(new AddToButton(button));
    return interaction;
  }

  public void addTo(JPanel panel) {
    panel.add(createScrollPane(learnOptionsList), new CC().grow().push());
    addButtonPanel(panel, centerButtons);
    panel.add(createScrollPane(learnedList), new CC().grow().push());
    List<JButton> buttons = endButtons;
    addButtonPanel(panel, buttons);
  }

  private void addButtonPanel(JPanel panel, List<? extends AbstractButton> buttons) {
    JPanel buttonPanel = new JPanel(new net.miginfocom.swing.MigLayout("insets 0, wrap 1, gapy 4", "[fill]"));
    for (AbstractButton button : buttons) {
      buttonPanel.add(button);
    }
    panel.add(buttonPanel);
  }

  private JScrollPane createScrollPane(JList list) {
    JScrollPane scrollPane = new JScrollPane(list);
    scrollPane.setPreferredSize(new Dimension(200, 300));
    return scrollPane;
  }

  public ListModel getLearnedListModel() {
    return learnedList.getModel();
  }

  @Override
  public void clearSelection() {
    learnedList.clearSelection();
  }

  @Override
  public void addSelectionListListener(ListSelectionListener listener) {
    learnedList.addListSelectionListener(listener);
  }

  @Override
  public void addOptionListListener(ListSelectionListener listener) {
    learnOptionsList.addListSelectionListener(listener);
  }

  @Override
  public void addLearnedMagic(Object[] magics) {
    DefaultListModel listModel = (DefaultListModel) learnedList.getModel();
    for (Object spell : magics) {
      listModel.addElement(spell);
    }
  }

  @Override
  public void addMagicOptions(Identified[] magics, Comparator<Identified> comparator) {
    DefaultListModel listModel = allOptions;
    for (Identified spell : magics) {
      boolean isInserted = false;
      for (int index = 0; index < listModel.getSize(); index++) {
        if (isInserted) {
          break;
        }
        Identified magicOption = (Identified) listModel.get(index);
        if (comparator.compare(spell, magicOption) < 0) {
          listModel.add(index, spell);
          isInserted = true;
          break;
        }
      }
      if (!isInserted) {
        listModel.addElement(spell);
      }
    }
    refilter();
  }

  @Override
  public void removeLearnedMagic(Object[] magics) {
    DefaultListModel listModel = (DefaultListModel) learnedList.getModel();
    for (Object spell : magics) {
      listModel.removeElement(spell);
    }
  }

  @Override
  public void removeMagicOptions(Object[] magics) {
    for (Object spell : magics) {
      allOptions.removeElement(spell);
    }
    refilter();
  }
}