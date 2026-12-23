package net.sf.anathema.character.fairfolk.graces;

import net.sf.anathema.character.fairfolk.caste.FairFolkCaste;
import net.sf.anathema.character.generic.caste.ICasteType;
import net.sf.anathema.character.generic.framework.additionaltemplate.listening.GlobalCharacterChangeAdapter;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.generic.traits.types.AbilityType;
import net.sf.anathema.character.library.trait.favorable.FavorableState;
import net.sf.anathema.character.library.trait.IModifiableGenericTrait;
import net.sf.anathema.character.library.trait.favorable.IFavorableStateChangedListener;
import net.sf.anathema.character.library.trait.favorable.IFavorableTrait;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * A noble raksha chooses five of the ten Abilities of his two castes as Caste Abilities. Until the player chooses,
 * the five of the ascendant caste are used.
 */
class CasteAbilityChoice {

  static final int LIMIT = 5;

  private final ICharacterModelContext context;
  private final Set<AbilityType> chosen = EnumSet.noneOf(AbilityType.class);
  private boolean stored = false;
  private final Set<AbilityType> freeDot = EnumSet.noneOf(AbilityType.class);
  private boolean applying = false;
  private boolean applyPending = false;

  CasteAbilityChoice(ICharacterModelContext context) {
    this.context = context;
    context.getCharacterListening().addChangeListener(new GlobalCharacterChangeAdapter() {
      @Override
      public void casteChanged() {
        applyLater();
      }

      @Override
      public void characterChanged() {
        applyLater();
      }
    });
    // The Abilities reset their own Caste state when the caste changes, after this model has applied its choice:
    // whenever one of them moves away from the choice, apply it again once the change has been announced.
    for (AbilityType type : AbilityType.values()) {
      IFavorableTrait trait = trait(type);
      if (trait != null) {
        trait.getFavorization().addFavorableStateChangedListener(new IFavorableStateChangedListener() {
          @Override
          public void favorableStateChanged(FavorableState state) {
            if (!applying) {
              applyLater();
            }
          }
        });
      }
    }
  }

  private FairFolkCaste noble() {
    ICasteType caste = context.getBasicCharacterContext().getCasteType();
    return caste instanceof FairFolkCaste && ((FairFolkCaste) caste).isNoble() ? (FairFolkCaste) caste : null;
  }

  private IFavorableTrait trait(AbilityType type) {
    Object trait = context.getTraitCollection().getTrait(type);
    return trait instanceof IFavorableTrait ? (IFavorableTrait) trait : null;
  }

  private static boolean belongsTo(IFavorableTrait trait, FairFolkCaste commoner) {
    ICasteType[] castes = trait.getFavorization().getCastes();
    if (castes == null || commoner == null) {
      return false;
    }
    for (ICasteType caste : castes) {
      if (caste != null && commoner.getId().equals(caste.getId())) {
        return true;
      }
    }
    return false;
  }

  List<AbilityType> candidates() {
    List<AbilityType> result = new ArrayList<>();
    FairFolkCaste noble = noble();
    if (noble == null) {
      return result;
    }
    for (AbilityType type : AbilityType.values()) {
      IFavorableTrait trait = trait(type);
      if (trait != null && (belongsTo(trait, noble.ascendantCommoner()) || belongsTo(trait, noble.shadowedCommoner()))) {
        result.add(type);
      }
    }
    return result;
  }

  private Set<AbilityType> ascendantFive() {
    Set<AbilityType> result = EnumSet.noneOf(AbilityType.class);
    FairFolkCaste noble = noble();
    for (AbilityType type : candidates()) {
      if (belongsTo(trait(type), noble.ascendantCommoner())) {
        result.add(type);
      }
    }
    return result;
  }

  boolean isChosen(ITraitType type) {
    ensureSelection();
    return chosen.contains(type);
  }

  boolean canChoose(ITraitType type) {
    ensureSelection();
    return chosen.contains(type) || (chosen.size() < LIMIT && candidates().contains(type));
  }

  void setChosen(ITraitType type, boolean on) {
    ensureSelection();
    if (!(type instanceof AbilityType) || !candidates().contains(type)) {
      return;
    }
    if (on && chosen.size() >= LIMIT) {
      return;
    }
    if (on) {
      chosen.add((AbilityType) type);
    } else {
      chosen.remove(type);
    }
    stored = true;
    apply();
  }

  /** A choice that does not fit the current castes is dropped in favour of the ascendant caste's Abilities. */
  private void ensureSelection() {
    if (noble() == null) {
      return;
    }
    if (!stored || !candidates().containsAll(chosen)) {
      chosen.clear();
      chosen.addAll(ascendantFive());
      stored = false;
    }
  }

  String serialise() {
    if (!stored) {
      return null;
    }
    StringBuilder builder = new StringBuilder();
    for (AbilityType type : chosen) {
      builder.append(builder.length() == 0 ? "" : ",").append(type.getId());
    }
    return builder.toString();
  }

  void restore(String ids) {
    chosen.clear();
    stored = ids != null;
    if (ids != null) {
      for (String id : ids.split(",")) {
        for (AbilityType type : AbilityType.values()) {
          if (type.getId().equals(id)) {
            chosen.add(type);
          }
        }
      }
    }
    apply();
  }

  /**
   * Applying while a change is still being announced would let the announcement of the older state reach the views
   * after the newer one, so it always waits for the announcement to end.
   */
  private void applyLater() {
    if (noble() == null || applyPending) {
      return;
    }
    applyPending = true;
    javax.swing.SwingUtilities.invokeLater(new Runnable() {
      @Override
      public void run() {
        applyPending = false;
        apply();
      }
    });
  }

  /** Makes the Caste state of the Abilities match the choice. */
  void apply() {
    if (applying || noble() == null) {
      return;
    }
    applying = true;
    try {
      ensureSelection();
      for (AbilityType type : AbilityType.values()) {
        IFavorableTrait trait = trait(type);
        if (trait == null) {
          continue;
        }
        FavorableState state = trait.getFavorization().getFavorableState();
        if (chosen.contains(type) && state != FavorableState.Caste) {
          boolean wasEmpty = trait.getCurrentValue() == 0;
          trait.getFavorization().setFavorableState(FavorableState.Caste);
          if (wasEmpty) {
            freeDot.add(type);
          }
        } else if (!chosen.contains(type)) {
          if (state == FavorableState.Caste) {
            trait.getFavorization().setFavorableState(FavorableState.Default);
          }
          if (freeDot.remove(type) && !context.getBasicCharacterContext().isExperienced() && trait.getCurrentValue() == 1
                  && !trait.getFavorization().isCasteOrFavored() && trait instanceof IModifiableGenericTrait) {
            ((IModifiableGenericTrait) trait).setCurrentValue(0); //the free dot of a Caste Ability the player no longer has
          }
        }
      }
    } finally {
      applying = false;
    }
  }
}
