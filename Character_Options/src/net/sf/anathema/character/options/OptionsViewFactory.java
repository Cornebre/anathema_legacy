package net.sf.anathema.character.options;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.IAdditionalViewFactory;
import net.sf.anathema.character.generic.type.ICharacterType;
import net.sf.anathema.framework.swing.IView;
import net.sf.anathema.lib.resources.Resources;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class OptionsViewFactory implements IAdditionalViewFactory {

  @Override
  public IView createView(IAdditionalModel model, Resources resources, ICharacterType type) {
    final OptionsModel options = (OptionsModel) model;
    final JPanel panel = new JPanel(new GridBagLayout());
    addRow(panel, 0, resources.getString("Options.MaximumOverdrive"),
            createSpinner(options.getMaximumOverdrive(), 0, 999, new IntConsumer() {
              @Override
              public void accept(int value) {
                options.setMaximumOverdrive(value);
              }
            }));
    addRow(panel, 1, resources.getString("Options.MaximumBackgroundLevel"),
            createSpinner(options.getMaximumBackgroundLevel(), 1, 99, new IntConsumer() {
              @Override
              public void accept(int value) {
                options.setMaximumBackgroundLevel(value);
              }
            }));
    GridBagConstraints filler = new GridBagConstraints();
    filler.gridy = 2;
    filler.weighty = 1;
    filler.weightx = 1;
    panel.add(new JPanel(), filler);
    return new IView() {
      @Override
      public JComponent getComponent() {
        return panel;
      }
    };
  }

  private void addRow(JPanel panel, int row, String label, JSpinner spinner) {
    GridBagConstraints constraints = new GridBagConstraints();
    constraints.gridy = row;
    constraints.insets = new Insets(8, 8, 0, 8);
    constraints.anchor = GridBagConstraints.WEST;
    panel.add(new JLabel(label), constraints);
    panel.add(spinner, constraints);
  }

  private JSpinner createSpinner(int value, int min, int max, final IntConsumer consumer) {
    final JSpinner spinner = new JSpinner(new SpinnerNumberModel(value, min, max, 1));
    spinner.addChangeListener(new javax.swing.event.ChangeListener() {
      @Override
      public void stateChanged(javax.swing.event.ChangeEvent event) {
        consumer.accept((Integer) spinner.getValue());
      }
    });
    return spinner;
  }

  private interface IntConsumer {
    void accept(int value);
  }
}
