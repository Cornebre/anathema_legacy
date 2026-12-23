package net.sf.anathema.character.library.trait.specialties;

import net.sf.anathema.character.generic.framework.ITraitReference;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ITraitContext;
import net.sf.anathema.character.library.trait.subtrait.AbstractSubTraitContainer;
import net.sf.anathema.character.library.trait.subtrait.ISubTrait;

public class SpecialtiesContainer extends AbstractSubTraitContainer {

  public static final int ALLOWED_SPECIALTY_COUNT = 3;
  private final ITraitReference reference;
  private final ITraitContext traitContext;
  private final SpecialtyBonus bonus;
  private boolean restoring = false;

  public SpecialtiesContainer(ITraitReference reference, ITraitContext traitContext) {
    this(reference, traitContext, new SpecialtyBonus());
  }

  SpecialtiesContainer(ITraitReference reference, ITraitContext traitContext, SpecialtyBonus bonus) {
    this.reference = reference;
    this.traitContext = traitContext;
    this.bonus = bonus;
    bonus.addContainer(this);
  }

  /** Adds a specialty of a saved character: these are loaded before the Charms that raise the limit. */
  public ISubTrait restoreSubTrait(String name) {
    restoring = true;
    try {
      return addSubTrait(name);
    } finally {
      restoring = false;
    }
  }

  int getLimit() {
    return bonus.getLimit(this);
  }

  void bonusChanged(int additionalDots, int additionalCap) {
    if (additionalDots < 0) {
      removeExcessDots();
    }
    for (ISubTrait specialty : getSubTraits()) {
      ((Specialty) specialty).applyCapModifier(additionalCap);
    }
    fireSubTraitValueChangedEvent();
  }

  /** Takes the dots beyond the limit from the specialties added last. */
  private void removeExcessDots() {
    ISubTrait[] specialties = getSubTraits();
    for (int index = specialties.length - 1; index >= 0; index--) {
      int excess = getCurrentDotTotal() - getLimit();
      if (excess <= 0) {
        return;
      }
      ISubTrait specialty = specialties[index];
      specialty.setCurrentValue(Math.max(0, specialty.getCurrentValue() - excess));
      if (specialty.getCurrentValue() == 0) {
        removeSubTrait(specialty);
      }
    }
  }

  @Override
  public void dispose() {
    super.dispose();
    bonus.removeContainer(this);
  }

  @Override
  public void handleAdditionOfContainedEquivalent(ISubTrait subTrait) {
    int maxAddition = getLimit() - getCurrentDotTotal();
    int addition = Math.min(1, maxAddition);
    subTrait.setCurrentValue(subTrait.getCurrentValue() + addition);
  }

  @Override
  public boolean isNewSubTraitAllowed() {
    return restoring || getCurrentDotTotal() < getLimit();
  }

  @Override
  public ISubTrait createSubTrait(String name) {
    Specialty specialty = new Specialty(this, reference, name, traitContext);
    specialty.applyCapModifier(bonus.getCapModifier());
    return specialty;
  }
}