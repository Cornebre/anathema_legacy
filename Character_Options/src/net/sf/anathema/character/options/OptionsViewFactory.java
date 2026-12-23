package net.sf.anathema.character.options;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.IAdditionalViewFactory;
import net.sf.anathema.character.generic.type.ICharacterType;
import net.sf.anathema.framework.swing.IView;
import net.sf.anathema.lib.resources.Resources;

import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

public class OptionsViewFactory implements IAdditionalViewFactory {

  private static final int SUB_OPTION_INDENT = 20;
  private static final Dimension SPINNER_SIZE = new Dimension(70, new JSpinner().getPreferredSize().height);

  @Override
  public IView createView(IAdditionalModel model, Resources resources, ICharacterType type) {
    final OptionsModel options = (OptionsModel) model;
    //Two columns: options are added to the left column for now, the right one is reserved for future options.
    final JPanel leftColumn = new JPanel(new GridBagLayout());
    final JPanel rightColumn = new JPanel(new GridBagLayout());
    addRow(leftColumn, 0, resources.getString("Options.MaximumOverdrive"),
            createSpinner(options.getMaximumOverdrive(), 0, 999, new IntConsumer() {
              @Override
              public void accept(int value) {
                options.setMaximumOverdrive(value);
              }
            }));
    addRow(leftColumn, 1, resources.getString("Options.MaximumBackgroundLevel"),
            createSpinner(options.getMaximumBackgroundLevel(), 1, 6, new IntConsumer() {
              @Override
              public void accept(int value) {
                options.setMaximumBackgroundLevel(value);
              }
            }));
    int row = 2;
    if (options.isRaksha()) {
      //Fair Folk always have Graces; whether Major Graces follow their Virtue is up to the player.
      addCheckBox(leftColumn, row++, resources.getString("Options.MajorGraceLocked"), options.isMajorGraceLocked(), new BooleanConsumer() {
        @Override
        public void accept(boolean value) {
          options.setMajorGraceLocked(value);
        }
      });
    } else {
      final List<JCheckBox> gracesOnly = new ArrayList<>();
      addCheckBox(leftColumn, row++, resources.getString("Options.GracesEnabled"), options.isGracesEnabled(), new BooleanConsumer() {
        @Override
        public void accept(boolean value) {
          options.setGracesEnabled(value);
          for (JCheckBox box : gracesOnly) {
            box.setEnabled(value);
          }
        }
      });
      if (!options.isFaeBlooded()) {
        gracesOnly.add(addCheckBox(leftColumn, row++, SUB_OPTION_INDENT, resources.getString("Options.FairFolkCharmsAllowed"),
                options.isFairFolkCharmsChosen(), new BooleanConsumer() {
                  @Override
                  public void accept(boolean value) {
                    options.setFairFolkCharmsChosen(value);
                  }
                }));
      }
      gracesOnly.add(addCheckBox(leftColumn, row++, SUB_OPTION_INDENT, resources.getString("Options.FairFolkCharmCost"),
              options.isFairFolkCharmCostChosen(), new BooleanConsumer() {
                @Override
                public void accept(boolean value) {
                  options.setFairFolkCharmCostChosen(value);
                }
              }));
      for (JCheckBox box : gracesOnly) {
        box.setEnabled(options.isGracesEnabled());
      }
    }
    if (options.isCommonerFairFolk()) {
      addRow(leftColumn, row++, resources.getString("Options.FirstAttributeDotCost"),
              createSpinner(options.getFirstAttributeDotCost(), 1, 99, new IntConsumer() {
                @Override
                public void accept(int value) {
                  options.setFirstAttributeDotCost(value);
                }
              }));
    }
    addCheckBox(leftColumn, row++, resources.getString("Options.MeritsFlawsEnabled"), options.isMeritsFlawsEnabled(), new BooleanConsumer() {
      @Override
      public void accept(boolean value) {
        options.setMeritsFlawsEnabled(value);
      }
    });
    addCheckBox(leftColumn, row++, resources.getString("Options.MutationsEnabled"), options.isMutationsEnabled(), new BooleanConsumer() {
      @Override
      public void accept(boolean value) {
        options.setMutationsEnabled(value);
      }
    });
    addFiller(leftColumn, row);
    addFiller(rightColumn, 0);
    final JPanel panel = new JPanel(new GridLayout(1, 2));
    panel.add(leftColumn);
    panel.add(rightColumn);
    return new IView() {
      @Override
      public JComponent getComponent() {
        return panel;
      }
    };
  }

  private void addFiller(JPanel panel, int row) {
    GridBagConstraints filler = new GridBagConstraints();
    filler.gridy = row;
    filler.weighty = 1;
    filler.weightx = 1;
    panel.add(new JPanel(), filler);
  }

  private void addRow(JPanel panel, int row, String label, JSpinner spinner) {
    GridBagConstraints labelConstraints = new GridBagConstraints();
    labelConstraints.gridx = 0;
    labelConstraints.gridy = row;
    labelConstraints.insets = new Insets(8, 8, 0, 8);
    labelConstraints.anchor = GridBagConstraints.WEST;
    panel.add(new JLabel(label), labelConstraints);
    GridBagConstraints spinnerConstraints = new GridBagConstraints();
    spinnerConstraints.gridx = 1;
    spinnerConstraints.gridy = row;
    spinnerConstraints.insets = new Insets(8, 0, 0, 8);
    spinnerConstraints.anchor = GridBagConstraints.WEST;
    spinnerConstraints.weightx = 1;
    panel.add(spinner, spinnerConstraints);
  }

  private void addCheckBox(JPanel panel, int row, String label, boolean selected, BooleanConsumer consumer) {
    addCheckBox(panel, row, 0, label, selected, consumer);
  }

  private JCheckBox addCheckBox(JPanel panel, int row, int indent, String label, boolean selected, final BooleanConsumer consumer) {
    final JCheckBox checkBox = new JCheckBox(label, selected);
    checkBox.addActionListener(new java.awt.event.ActionListener() {
      @Override
      public void actionPerformed(java.awt.event.ActionEvent event) {
        consumer.accept(checkBox.isSelected());
      }
    });
    GridBagConstraints constraints = new GridBagConstraints();
    constraints.gridx = 0;
    constraints.gridy = row;
    constraints.gridwidth = 2;
    constraints.insets = new Insets(8, 8 + indent, 0, 8);
    constraints.anchor = GridBagConstraints.WEST;
    panel.add(checkBox, constraints);
    return checkBox;
  }

  private JSpinner createSpinner(int value, int min, int max, final IntConsumer consumer) {
    final JSpinner spinner = new JSpinner(new SpinnerNumberModel(value, min, max, 1));
    spinner.setPreferredSize(SPINNER_SIZE);
    spinner.addChangeListener(new javax.swing.event.ChangeListener() {
      @Override
      public void stateChanged(javax.swing.event.ChangeEvent event) {
        consumer.accept((Integer) spinner.getValue());
      }
    });
    return spinner;
  }

  private interface BooleanConsumer {
    void accept(boolean value);
  }

  private interface IntConsumer {
    void accept(int value);
  }
}
