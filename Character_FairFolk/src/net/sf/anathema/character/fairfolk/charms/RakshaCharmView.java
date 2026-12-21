package net.sf.anathema.character.fairfolk.charms;

import net.miginfocom.layout.CC;
import net.miginfocom.layout.LC;
import net.miginfocom.swing.MigLayout;
import net.sf.anathema.charmtree.AbstractCascadeSelectionView;
import net.sf.anathema.framework.swing.IView;
import net.sf.anathema.platform.tree.presenter.view.NodeInteractionListener;
import net.sf.anathema.platform.tree.presenter.view.NodeProperties;
import net.sf.anathema.platform.tree.presenter.view.ToolTipProperties;
import net.sf.anathema.platform.tree.util.RGBColor;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** The charm tree viewer of Anathema, fed with raksha charms: a group selector above one tree per group. */
public class RakshaCharmView extends AbstractCascadeSelectionView implements IView {

  public interface GroupListener {
    void groupSelected(String group);
  }

  private final JPanel content = new JPanel(new MigLayout(new LC().wrapAfter(1).fill()));
  private final JComboBox<String> groupBox = new JComboBox<>();
  private final JLabel help = new JLabel();

  public RakshaCharmView(ToolTipProperties toolTips, NodeProperties nodeProperties) {
    super(toolTips, nodeProperties);
  }

  public void setGroups(String[] groups, final GroupListener listener, final java.util.Map<String, String> labels, String helpText) {
    groupBox.setRenderer(new javax.swing.DefaultListCellRenderer() {
      @Override
      public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index, boolean selected, boolean focus) {
        return super.getListCellRendererComponent(list, labels.get(String.valueOf(value)), index, selected, focus);
      }
    });
    for (String group : groups) {
      groupBox.addItem(group);
    }
    groupBox.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        listener.groupSelected((String) groupBox.getSelectedItem());
      }
    });
    help.setText(helpText);
  }

  public String getSelectedGroup() {
    return (String) groupBox.getSelectedItem();
  }

  @Override
  public void initGui() {
    JPanel selection = new JPanel(new MigLayout(new LC().insets("0").fillX()));
    selection.add(groupBox);
    selection.add(help, new CC().growX().pushX());
    content.add(selection, new CC().growX());
    content.add(getCharmComponent(), new CC().grow().push());
  }

  public void addInteractionListener(NodeInteractionListener listener) {
    getCharmTreeView().addNodeInteractionListener(listener);
  }

  public void setCharmVisuals(String charmId, RGBColor fillColor, int opacity) {
    getCharmTreeView().setNodeBackgroundColor(charmId, fillColor);
    getCharmTreeView().setNodeAlpha(charmId, opacity);
  }

  @Override
  public JComponent getComponent() {
    return content;
  }
}
