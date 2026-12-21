package net.sf.anathema.character.fairfolk.charms;

import net.sf.anathema.character.fairfolk.FairFolkCharacterType;
import net.sf.anathema.character.generic.additionaltemplate.AbstractAdditionalModelAdapter;
import net.sf.anathema.character.generic.additionaltemplate.AdditionalModelType;
import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.CharacterOptions;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ConditionallyVisibleModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.presenter.overview.IOverviewModel;
import net.sf.anathema.character.presenter.overview.OverviewModelProvider;
import net.sf.anathema.lib.control.IChangeListener;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** The charms of the raksha: learned set, prerequisites, and the free picks of a Fair Folk. */
public class RakshaCharmModel extends AbstractAdditionalModelAdapter implements IRakshaCharmModel, ConditionallyVisibleModel, OverviewModelProvider {

  private final RakshaCharmTemplate template;
  private final ICharacterModelContext context;
  private final boolean fairFolk;
  private final Set<String> learned = new LinkedHashSet<>();
  private final List<IChangeListener> modelListeners = new ArrayList<>();
  private final List<IChangeListener> learnListeners = new ArrayList<>();
  private boolean optionsListening = false;

  public RakshaCharmModel(RakshaCharmTemplate template, ICharacterModelContext context) {
    this.template = template;
    this.context = context;
    this.fairFolk = FairFolkCharacterType.ID.equals(context.getBasicCharacterContext().getCharacterType().getId());
  }

  @Override
  public ICharacterModelContext getContext() {
    return context;
  }

  @Override
  public boolean isLearned(RakshaCharm charm) {
    return learned.contains(charm.getId());
  }

  @Override
  public boolean isLearnable(RakshaCharm charm) {
    for (RakshaCharm.TraitRequirement requirement : charm.getTraitRequirements()) {
      if (context.getTraitCollection().getTrait(requirement.trait).getCurrentValue() < requirement.value) {
        return false;
      }
    }
    for (String prerequisite : charm.getCharmPrerequisites()) {
      if (!learned.contains(prerequisite)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public void toggleLearned(RakshaCharm charm) {
    if (learned.contains(charm.getId())) {
      if (isPrerequisiteOfLearned(charm)) {
        return;
      }
      learned.remove(charm.getId());
    } else if (isLearnable(charm)) {
      learned.add(charm.getId());
    } else {
      return;
    }
    fireChange();
  }

  private boolean isPrerequisiteOfLearned(RakshaCharm charm) {
    for (String id : learned) {
      RakshaCharm other = RakshaCharmLibrary.get().getCharm(id);
      if (other != null && other.getCharmPrerequisites().contains(charm.getId())) {
        return true;
      }
    }
    return false;
  }

  /** Used when loading: restores the learned charms without checking anything. */
  public void restoreLearned(String id) {
    if (RakshaCharmLibrary.get().getCharm(id) != null) {
      learned.add(id);
    }
  }

  private void fireChange() {
    for (IChangeListener listener : new ArrayList<>(learnListeners)) {
      listener.changeOccurred();
    }
    for (IChangeListener listener : new ArrayList<>(modelListeners)) {
      listener.changeOccurred();
    }
  }

  @Override
  public Set<String> getLearnedIds() {
    return new LinkedHashSet<>(learned);
  }

  @Override
  public int getCharmCount() {
    return learned.size();
  }

  @Override
  public int getCharmAllotment() {
    String subType = context.getBasicCharacterContext().getTemplateType().getSubType().getId();
    boolean commoner = "Commoner".equals(subType) || "HeroicCommoner".equals(subType);
    return commoner ? 8 : 10;
  }

  @Override
  public void addLearnListener(IChangeListener listener) {
    learnListeners.add(listener);
  }

  @Override
  public String getTemplateId() {
    return template.getId();
  }

  @Override
  public AdditionalModelType getAdditionalModelType() {
    return AdditionalModelType.Magic;
  }

  @Override
  public void addChangeListener(IChangeListener listener) {
    modelListeners.add(listener);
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
            for (IChangeListener listener : new ArrayList<>(modelListeners)) {
              listener.changeOccurred();
            }
          }
        });
      }
    }
  }

  @Override
  public boolean isTabVisible() {
    listenToOptions();
    return fairFolk || CharacterOptions.gracesEnabled(context);
  }

  @Override
  public IOverviewModel[] getOverviewModels() {
    return fairFolk ? new IOverviewModel[]{new RakshaCharmOverviewModel(this)} : new IOverviewModel[0];
  }
}
