package net.sf.anathema.character.mutations.model;

import net.sf.anathema.character.library.quality.presenter.IQualitySelection;
import net.sf.anathema.character.generic.framework.additionaltemplate.listening.ICharacterChangeListener;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.library.quality.model.AbstractQualityModel;
import net.sf.anathema.lib.control.IChangeListener;

import java.util.ArrayList;

public abstract class AbstractMutationsModel extends AbstractQualityModel<IMutation> implements IMutationsModel {
  protected IMutation[] allMutations;

  public AbstractMutationsModel(ICharacterModelContext context) {
    super(context);
  }

  @Override
  public boolean isSelectable(IMutation quality) {
    if (quality == null) {
      return false;
    }
    boolean prerequisitesFulfilled = quality.prerequisitesFulfilled(getSelectedQualities());
    return canTakeAnother(quality) && prerequisitesFulfilled;
  }

  private boolean canTakeAnother(IMutation mutation) {
    if (!mutation.isAllowedFor(getContext().getBasicCharacterContext().getTemplateType().getSubType().getId())) {
      return false;
    }
    int count = 0;
    for (IQualitySelection<IMutation> selection : getSelectedQualities()) {
      if (!isActive(selection)) {
        continue;
      }
      if (selection.getQuality() == mutation) {
        count++;
      } else if (selection.getQuality().getExclusionGroup().equals(mutation.getExclusionGroup())) {
        return false;
      }
    }
    return count < mutation.getMaximumCount();
  }

  @Override
  protected boolean isRepeatable(IMutation mutation) {
    return mutation.getMaximumCount() > 1;
  }

  @Override
  public IMutation[] getAvailableQualities() {
    ArrayList<IMutation> availableMutations = new ArrayList<>();
    for (IMutation Mutation : allMutations) {
      if (!canTakeAnother(Mutation)) {
        continue;
      }
      availableMutations.add(Mutation);
    }
    return availableMutations.toArray(new IMutation[availableMutations.size()]);
  }

  @Override
  public IMutation getMutationById(String MutationId) {
    for (IMutation Mutation : allMutations) {
      if (Mutation.getId().equals(MutationId)) {
        return Mutation;
      }
    }
    throw new IllegalArgumentException("No Mutation found for id \""
            + MutationId + "\".");
  }

  /** Some ids exist at two levels, told apart by their type. */
  @Override
  public IMutation getMutationById(String id, String typeId) {
    for (IMutation mutation : allMutations) {
      if (mutation.getId().equals(id) && mutation.getType().getId().equals(typeId)) {
        return mutation;
      }
    }
    return getMutationById(id);
  }

  @Override
  public void addOverviewChangedListener(IChangeListener listener) {
    //nothing to do
  }

  @Override
  public void addCharacterChangeListener(ICharacterChangeListener listener) {
    getContext().getCharacterListening().addChangeListener(listener);
  }
}
