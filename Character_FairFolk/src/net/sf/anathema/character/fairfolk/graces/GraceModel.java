package net.sf.anathema.character.fairfolk.graces;

import net.sf.anathema.character.library.trait.favorable.IFavorableTrait;
import net.sf.anathema.character.generic.caste.ICasteType;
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
import net.sf.anathema.character.rebuild.ICharacterRebuilder;
import net.sf.anathema.character.rebuild.IRebuildingModel;
import net.sf.anathema.character.generic.traits.types.AbilityType;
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

public class GraceModel extends AbstractAdditionalModelAdapter implements IGraceModel, IRebuildingModel, ConditionallyVisibleModel, OverviewModelProvider, CasteSuggestingModel {

  private static final int MINOR_GRACE_BONUS_COST = 5;
  private static final int MAJOR_GRACE_XP_MULTIPLIER = 3;
  private static final int MINOR_GRACE_XP_MULTIPLIER = 6;

  private final ICharacterModelContext context;
  private final GraceTemplate template;
  private final IFavorableDefaultTrait[] allGraces;
  private static final int HEART_FOUR_XP = 20;
  private static final int HEART_FOUR_MINIMUM_EXPERIENCE = 200;
  private final java.util.Set<GraceType> creationFeeding = java.util.EnumSet.noneOf(GraceType.class);
  private final java.util.Set<GraceType> openedFeeding = java.util.EnumSet.noneOf(GraceType.class);

  private final boolean fairFolk;
  private final CasteAbilityChoice casteAbilities;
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
    this.casteAbilities = new CasteAbilityChoice(context);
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
          notifyFeedingChange(); //the Heart's experience cost changes with it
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

  private void refreshCreationFeeding() {
    if (context.getBasicCharacterContext().isExperienced()) {
      return;
    }
    creationFeeding.clear();
    if (fairFolk) {
      for (GraceType type : GraceLinks.PURCHASABLE) {
        if (isMajorGrace(type)) {
          creationFeeding.add(type);
        }
      }
    }
  }

  @Override
  public boolean isCreationFeedingGrace(ITraitType grace) {
    refreshCreationFeeding();
    return creationFeeding.contains(grace);
  }

  @Override
  public boolean isFeedingGrace(ITraitType grace) {
    return isCreationFeedingGrace(grace) || openedFeeding.contains(grace);
  }

  @Override
  public boolean isOpenedFeedingGrace(ITraitType grace) {
    return openedFeeding.contains(grace);
  }

  @Override
  public boolean isCreationFeedingStored(ITraitType grace) {
    return creationFeeding.contains(grace);
  }

  @Override
  public void restoreFeeding(ITraitType grace, boolean creation, boolean opened) {
    GraceType type = (GraceType) grace;
    if (creation) {
      creationFeeding.add(type);
    }
    if (opened) {
      openedFeeding.add(type);
    }
  }

  /** After character creation at most (Heart - 1) further feeding Graces can be gained. */
  @Override
  public boolean canAddFeedingGrace(ITraitType grace) {
    if (!context.getBasicCharacterContext().isExperienced() || isFeedingGrace(grace) || GraceLinks.linkedTrait((GraceType) grace) == null) {
      return false;
    }
    int heart = context.getTraitCollection().getTrait(GraceType.Heart).getCurrentValue();
    return openedFeeding.size() < heart - 1;
  }

  @Override
  public void setFeedingGrace(ITraitType grace, boolean feeding) {
    GraceType type = (GraceType) grace;
    if (feeding == openedFeeding.contains(type)) {
      return;
    }
    if (!feeding) {
      openedFeeding.remove(type);
      notifyFeedingChange();
      return;
    }
    if (!canAddFeedingGrace(grace)) {
      return;
    }
    // a commoner's second feeding Grace is also Major (its experience cost is entered by hand in the experience list)
    boolean secondForCommoner = fairFolk && !isNoble() && creationFeeding.size() + openedFeeding.size() == 1;
    openedFeeding.add(type);
    if (secondForCommoner && !isMajorGrace(type)) {
      final IFavorableDefaultTrait trait = getGrace(type);
      MajorGraceChecker.forced(new Runnable() {
        @Override
        public void run() {
          trait.getFavorization().setFavored(true);
        }
      });
      requestNobleCasteInPlay();
    }
    notifyFeedingChange();
  }

  private void notifyFeedingChange() {
    for (IChangeListener listener : new ArrayList<>(visibilityListeners)) {
      listener.changeOccurred();
    }
  }

  @Override
  public void setMajorGrace(ITraitType grace, boolean major) {
    getGrace(grace).getFavorization().setFavored(major);
    requestNobleCasteInPlay();
  }

  /** A commoner who gains a second Major Grace in play becomes a noble: the caste follows. */
  private void requestNobleCasteInPlay() {
    if (!fairFolk || !context.getBasicCharacterContext().isExperienced() || getChosenMajorGraces() != 2 || currentNobleCaste() != null) {
      return;
    }
    List<FairFolkCaste> majors = new ArrayList<>();
    for (GraceType type : GraceLinks.PURCHASABLE) {
      FairFolkCaste caste = casteOf(type);
      if (caste != null && getGrace(type).getFavorization().isFavored()) {
        majors.add(caste);
      }
    }
    // the Grace the character already had stays the ascendant one
    String currentId = context.getBasicCharacterContext().getCasteType() == null ? null : context.getBasicCharacterContext().getCasteType().getId();
    FairFolkCaste first = majors.get(0);
    FairFolkCaste second = majors.get(1);
    if (second.name().equals(currentId)) {
      first = majors.get(1);
      second = majors.get(0);
    }
    List<FairFolkCaste> candidates = FairFolkCaste.noblesOf(first, second);
    if (!candidates.isEmpty()) {
      requestedCasteId = candidates.get(0).name();
      for (IChangeListener listener : new ArrayList<>(visibilityListeners)) {
        listener.changeOccurred();
      }
    }
  }

  @Override
  public boolean offersCasteAbilityChoice() {
    return fairFolk;
  }

  @Override
  public List<? extends ITraitType> getCasteAbilityCandidates() {
    return casteAbilities.candidates();
  }

  @Override
  public boolean isCasteAbilityChosen(ITraitType ability) {
    return casteAbilities.isChosen(ability);
  }

  @Override
  public boolean canChooseCasteAbility(ITraitType ability) {
    return casteAbilities.canChoose(ability);
  }

  @Override
  public void setCasteAbilityChosen(ITraitType ability, boolean chosen) {
    casteAbilities.setChosen(ability, chosen);
  }

  @Override
  public String getStoredCasteAbilities() {
    return casteAbilities.serialise();
  }

  @Override
  public void restoreCasteAbilities(String abilities) {
    casteAbilities.restore(abilities);
  }

  @Override
  public boolean canAddMajorInPlay(ITraitType grace) {
    return fairFolk && context.getBasicCharacterContext().isExperienced() && !isMajorGrace(grace)
            && getChosenMajorGraces() < getMajorGraceCount() && GraceLinks.linkedTrait((GraceType) grace) != null;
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
    if (majors.size() == 1 && !isNoble()) {
      return majors.get(0).name();
    }
    if (majors.size() == 1 && isNoble()) {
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
    if (majors.size() == 2 && isNoble()) {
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
    return fairFolk;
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
      for (FairFolkCaste caste : isNoble() ? FairFolkCaste.nobleValues() : FairFolkCaste.commonerValues()) {
        ids.add(caste.name());
      }
      return ids;
    }
    if (!isNoble()) {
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

  @Override
  public int getHeartCap() {
    IFavorableDefaultTrait heart = getGrace(GraceType.Heart);
    int cap = heart.getMinimalValue();
    if (!context.getBasicCharacterContext().isExperienced()) {
      return cap;
    }
    cap = Math.max(cap, 3); //raised freely in play up to 3
    if (context.getBasicCharacterContext().getTotalExperiencePoints() >= HEART_FOUR_MINIMUM_EXPERIENCE) {
      cap = Math.max(cap, 4);
    }
    return cap;
  }

  /** Noble by template, or a commoner whose Heart has been raised to 3 or more. */
  private boolean isNoble() {
    String subType = context.getBasicCharacterContext().getTemplateType().getSubType().getId();
    boolean nobleTemplate = !"Commoner".equals(subType) && !"HeroicCommoner".equals(subType);
    return nobleTemplate || getGrace(GraceType.Heart).getCurrentValue() >= 3;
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
        if (fairFolk) {
          IFavorableDefaultTrait heart = getGrace(GraceType.Heart);
          for (int rating = heart.getCreationValue(); rating < heart.getCurrentValue(); rating++) {
            if (rating + 1 == 4) {
              cost += HEART_FOUR_XP;
            }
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

  private ICharacterRebuilder rebuilder;

  @Override
  public void setRebuilder(ICharacterRebuilder rebuilder) {
    this.rebuilder = rebuilder;
  }

  @Override
  public ICharacterRebuilder getRebuilder() {
    return rebuilder;
  }

  /** A commoner or heroic commoner in play can become a noble. */
  @Override
  public boolean canBecomeNoble() {
    return fairFolk && !isNoble() && rebuilder != null && context.getBasicCharacterContext().isExperienced()
            && getCommonerGrace() != null;
  }

  /** The Grace of the caste the commoner was born to. */
  @Override
  public GraceType getCommonerGrace() {
    ICasteType current = context.getBasicCharacterContext().getCasteType();
    GraceType firstMajor = null;
    for (GraceType type : GraceLinks.PURCHASABLE) {
      FairFolkCaste caste = casteOf(type);
      if (caste == null) {
        continue;
      }
      if (current != null && caste.getId().equals(current.getId())) {
        return type;
      }
      if (firstMajor == null && isMajorGrace(type)) {
        firstMajor = type;
      }
    }
    //a commoner promoted in play already has a noble caste: its ascendant Grace
    if (current instanceof FairFolkCaste && ((FairFolkCaste) current).isNoble()) {
      for (GraceType type : GraceLinks.PURCHASABLE) {
        if (casteOf(type) == ((FairFolkCaste) current).ascendantCommoner()) {
          return type;
        }
      }
    }
    return firstMajor;
  }

  @Override
  public FairFolkCaste getCasteOfGrace(GraceType grace) {
    return casteOf(grace);
  }

  @Override
  public List<ITraitType> getAbilities() {
    List<ITraitType> abilities = new ArrayList<>();
    for (AbilityType type : AbilityType.values()) {
      if (context.getTraitCollection().getTrait(type) instanceof IFavorableTrait) {
        abilities.add(type);
      }
    }
    return abilities;
  }

  @Override
  public boolean isFavoredAbility(ITraitType ability) {
    return ((IFavorableTrait) context.getTraitCollection().getTrait(ability)).getFavorization().isFavored();
  }

  @Override
  public boolean isAbilityOfCaste(ITraitType ability, FairFolkCaste commoner) {
    ICasteType[] castes = ((IFavorableTrait) context.getTraitCollection().getTrait(ability)).getFavorization().getCastes();
    if (castes != null) {
      for (ICasteType caste : castes) {
        if (caste != null && commoner.getId().equals(caste.getId())) {
          return true;
        }
      }
    }
    return false;
  }
}
