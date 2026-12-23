package net.sf.anathema.character.options;

import net.sf.anathema.character.generic.additionaltemplate.AbstractAdditionalModelAdapter;
import net.sf.anathema.character.generic.additionaltemplate.AdditionalModelType;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterOptions;
import net.sf.anathema.lib.control.IChangeListener;

import java.util.ArrayList;
import java.util.List;

public class OptionsModel extends AbstractAdditionalModelAdapter implements ICharacterOptions {
  private final List<IChangeListener> listeners = new ArrayList<>();
  private int maximumOverdrive = DEFAULT_MAXIMUM_OVERDRIVE;
  private int maximumBackgroundLevel = DEFAULT_MAXIMUM_BACKGROUND_LEVEL;
  private boolean meritsFlawsEnabled = false;
  private boolean mutationsEnabled = false;
  private boolean gracesEnabled = false;
  private boolean majorGraceLocked = DEFAULT_MAJOR_GRACE_LOCKED;

  private int firstAttributeDotCost = DEFAULT_FIRST_ATTRIBUTE_DOT_COST;
  private final boolean raksha;
  private final boolean commonerFairFolk;

  public OptionsModel(boolean raksha, boolean commonerFairFolk) {
    this.raksha = raksha;
    this.commonerFairFolk = commonerFairFolk;
  }

  boolean isRaksha() {
    return raksha;
  }

  boolean isCommonerFairFolk() {
    return commonerFairFolk;
  }

  @Override
  public int getFirstAttributeDotCost() {
    return firstAttributeDotCost;
  }

  public void setFirstAttributeDotCost(int value) {
    if (value != firstAttributeDotCost) {
      firstAttributeDotCost = value;
      fireChange();
    }
  }

  @Override
  public String getTemplateId() {
    return OptionsTemplate.ID;
  }

  @Override
  public AdditionalModelType getAdditionalModelType() {
    return AdditionalModelType.Miscellaneous;
  }

  @Override
  public int getMaximumOverdrive() {
    return maximumOverdrive;
  }

  public void setMaximumOverdrive(int value) {
    if (value != maximumOverdrive) {
      maximumOverdrive = value;
      fireChange();
    }
  }

  @Override
  public int getMaximumBackgroundLevel() {
    return maximumBackgroundLevel;
  }

  public void setMaximumBackgroundLevel(int value) {
    if (value != maximumBackgroundLevel) {
      maximumBackgroundLevel = value;
      fireChange();
    }
  }

  @Override
  public boolean isMeritsFlawsEnabled() {
    return meritsFlawsEnabled;
  }

  public void setMeritsFlawsEnabled(boolean value) {
    if (value != meritsFlawsEnabled) {
      meritsFlawsEnabled = value;
      fireChange();
    }
  }

  public boolean isGracesEnabled() {
    return gracesEnabled;
  }

  public void setGracesEnabled(boolean value) {
    if (value != gracesEnabled) {
      gracesEnabled = value;
      fireChange();
    }
  }

  @Override
  public boolean isMutationsEnabled() {
    return mutationsEnabled;
  }

  @Override
  public void setMutationsEnabled(boolean value) {
    if (value != mutationsEnabled) {
      mutationsEnabled = value;
      fireChange();
    }
  }

  @Override
  public boolean isMajorGraceLocked() {
    return majorGraceLocked;
  }

  public void setMajorGraceLocked(boolean value) {
    if (value != majorGraceLocked) {
      majorGraceLocked = value;
      fireChange();
    }
  }

  @Override
  public void addChangeListener(IChangeListener listener) {
    listeners.add(listener);
  }

  private void fireChange() {
    for (IChangeListener listener : new ArrayList<>(listeners)) {
      listener.changeOccurred();
    }
  }
}
