package net.sf.anathema.character.fairfolk.graces;

import net.sf.anathema.character.fairfolk.grace.GraceLinks;
import net.sf.anathema.character.generic.additionaltemplate.AbstractAdditionalModelAdapter;
import net.sf.anathema.character.generic.additionaltemplate.AdditionalModelType;
import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModelBonusPointCalculator;
import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModelExperienceCalculator;
import net.sf.anathema.character.fairfolk.FairFolkCharacterType;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.CharacterOptions;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ConditionallyVisibleModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.fairfolk.caste.FairFolkCaste;
import net.sf.anathema.character.library.trait.DefaultTrait;
import net.sf.anathema.character.fairfolk.grace.GraceTemplateFactory;
import net.sf.anathema.character.fairfolk.grace.MajorGraceChecker;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.CasteSuggestingModel;
import net.sf.anathema.character.presenter.overview.IOverviewModel;
import net.sf.anathema.character.presenter.overview.OverviewModelProvider;
import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.generic.traits.types.GraceType;
import net.sf.anathema.character.library.trait.IFavorableDefaultTrait;
import net.sf.anathema.character.library.trait.visitor.IDefaultTrait;
import net.sf.anathema.character.library.trait.favorable.FavorableState;
import net.sf.anathema.character.library.trait.favorable.IFavorableStateChangedListener;
import net.sf.anathema.lib.control.IChangeListener;
import net.sf.anathema.lib.control.IIntValueChangedListener;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;

public class GraceModel extends AbstractAdditionalModelAdapter implements IGraceModel, ConditionallyVisibleModel, OverviewModelProvider, CasteSuggestingModel {

  private static final int MINOR_GRACE_BONUS_COST = 5;
  private static final int MAJOR_GRACE_XP_MULTIPLIER = 3;
  private static final int MINOR_GRACE_XP_MULTIPLIER = 6;

  private final ICharacterModelContext context;
  private final GraceTemplate template;
  private final IFavorableDefaultTrait[] allGraces;

  private final boolean fairFolk;
  private boolean optionsListening = false;
  private final List<IChangeListener> visibilityListeners = new ArrayList<>();

  public GraceModel(GraceTemplate template, ICharacterModelContext context) {
    this.template = template;
    this.context = context;
    this.fairFolk = FairFolkCharacterType.ID.equals(context.getBasicCharacterContext().getCharacterType().getId());
    List<IFavorableDefaultTrait> graces = new ArrayList<>();
    for (GraceType type : GraceType.values()) {
      if (type == GraceType.Heart && !fairFolk) {
        continue; //Creation-born never have a Heart Grace
      }
      graces.add((IFavorableDefaultTrait) context.getTraitCollection().getTrait(type));
    }
    this.allGraces = graces.toArray(new IFavorableDefaultTrait[graces.size()]);
    String subType = context.getBasicCharacterContext().getTemplateType().getSubType().getId();
    boolean noble = fairFolk && !("Commoner".equals(subType) || "HeroicCommoner".equals(subType));
    if (fairFolk) {
      initMajorGraceSynchronisation();
    }
  }

  /** A Major Grace equals the Virtue it is tied to; always with the lock option, otherwise only while creating. */
  private void initMajorGraceSynchronisation() {
    final IIntValueChangedListener resync = new IIntValueChangedListener() {
      @Override
      public void valueChanged(int newValue) {
        refreshRanges();
        synchroniseMajorGraces();
      }
    };
    // The Heart is raised freely in play (a pure roleplaying matter) but fixed by the template while creating.
    if (fairFolk) {
      getGrace(GraceType.Heart).addCurrentValueListener(new IIntValueChangedListener() {
        @Override
        public void valueChanged(int newValue) {
          synchroniseLater();
        }
      });
    }
    for (final GraceType type : GraceLinks.PURCHASABLE) {
      IFavorableDefaultTrait grace = getGrace(type);
      grace.getFavorization().addFavorableStateChangedListener(new IFavorableStateChangedListener() {
        @Override
        public void favorableStateChanged(FavorableState state) {
          startMajorGraceAtVirtue(type);
          synchroniseMajorGraces();
        }
      });
      // A direct edit of a Major Grace is undone after the edit has been fully processed; undoing it
      // while the edit is still being announced would make view and trait overwrite each other forever.
      grace.addCurrentValueListener(new IIntValueChangedListener() {
        @Override
        public void valueChanged(int newValue) {
          synchroniseLater();
        }
      });
      IDefaultTrait linked = (IDefaultTrait) context.getTraitCollection().getTrait(GraceLinks.linkedTrait(type));
      previousVirtueValue.put(type, linked.getCreationValue());
      linked.addCreationPointListener(new IIntValueChangedListener() {
        @Override
        public void valueChanged(int newValue) {
          followVirtue(type, newValue);
          refreshRanges();
          synchroniseMajorGraces();
        }
      });
      linked.addCurrentValueListener(resync);
    }
  }

  private final java.util.Map<GraceType, Integer> previousVirtueValue = new java.util.EnumMap<>(GraceType.class);

  /** Without the lock a Major Grace starts at its Virtue, then can be changed freely. */
  private void startMajorGraceAtVirtue(GraceType type) {
    IFavorableDefaultTrait grace = getGrace(type);
    IDefaultTrait linked = (IDefaultTrait) context.getTraitCollection().getTrait(GraceLinks.linkedTrait(type));
    if (grace.getFavorization().isFavored() && !context.getBasicCharacterContext().isExperienced()
            && grace.getCreationValue() != cap(linked.getCreationValue())) {
      grace.setCreationValue(cap(linked.getCreationValue()));
    }
  }

  /** While creating without the lock, a Major Grace that still equals its Virtue rises with it. */
  private void followVirtue(GraceType type, int newVirtueValue) {
    Integer previous = previousVirtueValue.put(type, newVirtueValue);
    IFavorableDefaultTrait grace = getGrace(type);
    if (previous != null && grace.getFavorization().isFavored() && !context.getBasicCharacterContext().isExperienced()
            && grace.getCreationValue() == previous) {
      grace.setCreationValue(cap(newVirtueValue));
    }
  }

  /** The Grace views and limits stop at the maximum rating, whatever the linked trait reaches. */
  private static int cap(int value) {
    return Math.min(value, GraceTemplateFactory.MAXIMUM_RATING);
  }

  /** The number of dots shown follows the linked trait, five at least. */
  private void refreshRanges() {
    for (IFavorableDefaultTrait grace : allGraces) {
      if (grace instanceof DefaultTrait) {
        ((DefaultTrait) grace).fireRangeChanged();
      }
    }
  }

  private boolean isLocked() {
    return fairFolk && CharacterOptions.majorGraceLocked(context);
  }

  private boolean synchronising = false;
  private boolean synchronisationPending = false;

  private void synchroniseLater() {
    if (synchronising || synchronisationPending) {
      return;
    }
    synchronisationPending = true;
    SwingUtilities.invokeLater(new Runnable() {
      @Override
      public void run() {
        synchronisationPending = false;
        synchroniseMajorGraces();
      }
    });
  }

  private void synchroniseMajorGraces() {
    if (synchronising) {
      return;
    }
    synchronising = true;
    try {
      boolean locked = isLocked();
      IFavorableDefaultTrait heart = fairFolk ? getGrace(GraceType.Heart) : null;
      if (heart != null && !context.getBasicCharacterContext().isExperienced() && heart.getCreationValue() != heart.getMinimalValue()) {
        heart.setCreationValue(heart.getMinimalValue());
      }
      for (GraceType type : GraceLinks.PURCHASABLE) {
        IFavorableDefaultTrait grace = getGrace(type);
        IDefaultTrait linked = (IDefaultTrait) context.getTraitCollection().getTrait(GraceLinks.linkedTrait(type));
        boolean major = grace.getFavorization().isFavored();
        if (major && locked) {
          if (grace.getCreationValue() != cap(linked.getCreationValue())) {
            grace.setCreationValue(cap(linked.getCreationValue()));
          }
          if (grace.getExperiencedValue() != cap(linked.getExperiencedValue())) {
            grace.setExperiencedValue(cap(linked.getExperiencedValue()));
          }
        } else if (grace.getCreationValue() > linked.getCreationValue()) {
          grace.setCreationValue(cap(linked.getCreationValue()));
        }
      }
    } finally {
      synchronising = false;
    }
  }

  @Override
  public String getTemplateId() {
    return template.getId();
  }

  @Override
  public AdditionalModelType getAdditionalModelType() {
    return AdditionalModelType.Advantages;
  }

  @Override
  public IFavorableDefaultTrait[] getAllGraces() {
    return allGraces;
  }

  @Override
  public ICharacterModelContext getContext() {
    return context;
  }

  @Override
  public int getMajorGraceCount() {
    return fairFolk ? MajorGraceChecker.maximum(getGrace(GraceType.Heart).getCurrentValue(), true) : 1;
  }

  @Override
  public int getChosenMajorGraces() {
    int count = 0;
    for (IFavorableDefaultTrait grace : allGraces) {
      if (grace.getFavorization().isFavored()) {
        count++;
      }
    }
    return count;
  }

  @Override
  public boolean isMajorGrace(ITraitType grace) {
    return getGrace(grace).getFavorization().isFavored();
  }

  @Override
  public void setMajorGrace(ITraitType grace, boolean major) {
    getGrace(grace).getFavorization().setFavored(major);
  }

  @Override
  public void addChangeListener(IChangeListener listener) {
    visibilityListeners.add(listener);
    listenToOptions();
  }

  private void listenToOptions() {
    if (!optionsListening) {
      IAdditionalModel options = CharacterOptions.model(context);
      if (options != null) {
        optionsListening = true;
        options.addChangeListener(new IChangeListener() {
          @Override
          public void changeOccurred() {
            synchroniseMajorGraces();
            for (IChangeListener visibilityListener : new ArrayList<>(visibilityListeners)) {
              visibilityListener.changeOccurred();
            }
          }
        });
      }
    }
  }

  private FairFolkCaste casteOf(GraceType type) {
    switch (type) {
      case Cup: return FairFolkCaste.Entertainer;
      case Staff: return FairFolkCaste.Diplomat;
      case Sword: return FairFolkCaste.Warrior;
      case Ring: return FairFolkCaste.Worker;
      case Way: return FairFolkCaste.Guide;
      default: return null;
    }
  }

  /** The caste follows the Major Graces: the matching commoner caste for one, a noble caste for two. */
  @Override
  public String suggestCasteId(String currentCasteId) {
    if (!fairFolk) {
      return null;
    }
    List<FairFolkCaste> majors = new ArrayList<>();
    for (GraceType type : GraceLinks.PURCHASABLE) {
      FairFolkCaste caste = casteOf(type);
      if (caste != null && getGrace(type).getFavorization().isFavored()) {
        majors.add(caste);
      }
    }
    if (majors.size() == 1 && !isNobleTemplate()) {
      return majors.get(0).name();
    }
    if (majors.size() == 1 && isNobleTemplate()) {
      java.util.Set<String> allowed = allowedCasteIds();
      if (allowed != null && !allowed.contains(currentCasteId)) {
        for (FairFolkCaste noble : FairFolkCaste.nobleValues()) {
          if (allowed.contains(noble.name())) {
            return noble.name();
          }
        }
      }
      return null;
    }
    if (majors.size() == 2 && isNobleTemplate()) {
      List<FairFolkCaste> candidates = FairFolkCaste.noblesOf(majors.get(0), majors.get(1));
      for (FairFolkCaste candidate : candidates) {
        if (candidate.name().equals(currentCasteId)) {
          return currentCasteId;
        }
      }
      return candidates.isEmpty() ? null : candidates.get(0).name();
    }
    return null;
  }

  private String requestedCasteId;

  @Override
  public String takeRequestedCasteId() {
    String requested = requestedCasteId;
    requestedCasteId = null;
    return requested;
  }

  private FairFolkCaste currentNobleCaste() {
    String id = context.getBasicCharacterContext().getCasteType() == null ? null : context.getBasicCharacterContext().getCasteType().getId();
    for (FairFolkCaste caste : FairFolkCaste.nobleValues()) {
      if (caste.name().equals(id)) {
        return caste;
      }
    }
    return null;
  }

  @Override
  public boolean offersInversion() {
    return fairFolk && isNobleTemplate();
  }

  @Override
  public boolean canInvert() {
    return offersInversion() && getChosenMajorGraces() == 2 && currentNobleCaste() != null && currentNobleCaste().inverse() != null;
  }

  /** The ascendant Grace becomes shadowed and vice versa: the caste changes to its mirror image. */
  @Override
  public void invert() {
    if (canInvert()) {
      requestedCasteId = currentNobleCaste().inverse().name();
      for (IChangeListener listener : new ArrayList<>(visibilityListeners)) {
        listener.changeOccurred();
      }
    }
  }

  /** Castes matching the Major Graces chosen so far; all castes of the template while none is chosen. */
  @Override
  public java.util.Set<String> allowedCasteIds() {
    if (!fairFolk) {
      return null;
    }
    List<FairFolkCaste> majors = new ArrayList<>();
    for (GraceType type : GraceLinks.PURCHASABLE) {
      FairFolkCaste caste = casteOf(type);
      if (caste != null && getGrace(type).getFavorization().isFavored()) {
        majors.add(caste);
      }
    }
    java.util.Set<String> ids = new java.util.HashSet<>();
    if (majors.isEmpty()) {
      return null;
    }
    if (!isNobleTemplate()) {
      ids.add(majors.get(0).name());
    } else if (majors.size() == 1) {
      for (FairFolkCaste noble : FairFolkCaste.nobleValues()) {
        if (noble.involves(majors.get(0))) {
          ids.add(noble.name());
        }
      }
    } else {
      for (FairFolkCaste noble : FairFolkCaste.noblesOf(majors.get(0), majors.get(1))) {
        ids.add(noble.name());
      }
    }
    return ids;
  }

  private boolean isNobleTemplate() {
    String subType = context.getBasicCharacterContext().getTemplateType().getSubType().getId();
    return !"Commoner".equals(subType) && !"HeroicCommoner".equals(subType);
  }

  @Override
  public IOverviewModel[] getOverviewModels() {
    return fairFolk ? new IOverviewModel[]{new MajorGraceOverviewModel(this)} : new IOverviewModel[0];
  }

  @Override
  public boolean isTabVisible() {
    listenToOptions();
    return fairFolk || CharacterOptions.gracesEnabled(context);
  }

  @Override
  public IAdditionalModelBonusPointCalculator getBonusPointCalculator() {
    return new IAdditionalModelBonusPointCalculator() {
      @Override
      public void recalculate() {
      }

      @Override
      public int getBonusPointCost() {
        int cost = 0;
        for (GraceType type : GraceLinks.PURCHASABLE) {
          IFavorableDefaultTrait grace = getGrace(type);
          if (!fairFolk) {
            cost += creationBornCost(grace);
            continue;
          }
          if (grace.getFavorization().isFavored()) {
            continue; //a Major Grace equals the Virtue it is tied to
          }
          int start = type == GraceType.Way ? 0 : 1;
          cost += Math.max(0, grace.getCreationValue() - start) * MINOR_GRACE_BONUS_COST;
        }
        return cost;
      }

      @Override
      public int getBonusPointsGranted() {
        return 0;
      }
    };
  }

  @Override
  public IAdditionalModelExperienceCalculator getExperienceCalculator() {
    return new IAdditionalModelExperienceCalculator() {
      @Override
      public int calculateCost() {
        if (!context.getBasicCharacterContext().isExperienced()) {
          return 0;
        }
        int cost = 0;
        for (GraceType type : GraceLinks.PURCHASABLE) {
          IFavorableDefaultTrait grace = getGrace(type);
          if (grace.getFavorization().isFavored() && isLocked()) {
            continue; //raised through the Virtue
          }
          int multiplier = grace.getFavorization().isFavored() ? MAJOR_GRACE_XP_MULTIPLIER : MINOR_GRACE_XP_MULTIPLIER;
          for (int rating = grace.getCreationValue(); rating < grace.getCurrentValue(); rating++) {
            cost += Math.max(rating, 1) * multiplier;
          }
        }
        return cost;
      }

      @Override
      public int calculateGain() {
        return 0;
      }
    };
  }

  /** Creation-born pay 1 bonus point for a one-dot Grace, then raise it as a commoner raksha would. */
  private int creationBornCost(IFavorableDefaultTrait grace) {
    int dots = grace.getCreationValue();
    if (dots <= 0) {
      return 0;
    }
    int raiseCost = grace.getFavorization().isFavored() ? 3 : MINOR_GRACE_BONUS_COST;
    return 1 + (dots - 1) * raiseCost;
  }

  private IFavorableDefaultTrait getGrace(ITraitType type) {
    for (IFavorableDefaultTrait grace : allGraces) {
      if (grace.getType().equals(type)) {
        return grace;
      }
    }
    throw new IllegalArgumentException("Unknown grace: " + type.getId());
  }
}
