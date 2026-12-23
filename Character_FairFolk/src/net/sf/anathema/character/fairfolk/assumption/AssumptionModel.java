package net.sf.anathema.character.fairfolk.assumption;

import net.sf.anathema.character.fairfolk.FairFolkCharacterType;
import net.sf.anathema.character.generic.additionaltemplate.AbstractAdditionalModelAdapter;
import net.sf.anathema.character.generic.additionaltemplate.AdditionalModelType;
import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.CharacterOptions;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ConditionallyVisibleModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.magic.ICharm;
import net.sf.anathema.character.mutations.model.IMutation;
import net.sf.anathema.character.mutations.model.IMutationRules;
import net.sf.anathema.character.mutations.model.MutationProvider;
import net.sf.anathema.lib.control.IChangeListener;
import net.sf.anathema.lib.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public class AssumptionModel extends AbstractAdditionalModelAdapter implements ConditionallyVisibleModel {

  private final ICharacterModelContext context;
  private final List<AssumptionForm> forms = new ArrayList<>();
  private final List<IChangeListener> listeners = new ArrayList<>();
  private boolean optionsListening = false;

  public AssumptionModel(ICharacterModelContext context) {
    this.context = context;
  }

  @Override
  public String getTemplateId() {
    return AssumptionTemplate.ID;
  }

  @Override
  public AdditionalModelType getAdditionalModelType() {
    return AdditionalModelType.Magic;
  }

  @Override
  public boolean isTabVisible() {
    listenToOptions();
    return FairFolkCharacterType.isRaksha(context.getBasicCharacterContext().getTemplateType())
            || CharacterOptions.gracesEnabled(context);
  }

  @Override
  public void addChangeListener(IChangeListener listener) {
    listeners.add(listener);
    listenToOptions();
  }

  /** The tab of a non-raksha appears and disappears with the Graces option. */
  private void listenToOptions() {
    IAdditionalModel options = CharacterOptions.model(context);
    if (optionsListening || options == null) {
      return;
    }
    optionsListening = true;
    options.addChangeListener(new IChangeListener() {
      @Override
      public void changeOccurred() {
        fireChanged();
      }
    });
  }

  public void fireChanged() {
    for (IChangeListener listener : new ArrayList<>(listeners)) {
      listener.changeOccurred();
    }
  }

  public List<AssumptionForm> getForms() {
    return forms;
  }

  /** The learned Charms that can be part of a form: those with the Assumption or Mutation keyword. */
  public List<ICharm> getFormCharms() {
    List<ICharm> charms = new ArrayList<>();
    for (ICharm charm : context.getCharmContext().getCharmConfiguration().getLearnedCharms()) {
      if (charm.hasAttribute(new Identifier("Assumption")) || charm.hasAttribute(new Identifier("Mutation"))) {
        charms.add(charm);
      }
    }
    return charms;
  }

  public static IMutation[] getMutations() {
    return MutationProvider.getMutations(new IMutationRules() {
      @Override
      public boolean acceptMutation(IMutation mutation) {
        return !mutation.isRestricted();
      }
    });
  }
}
