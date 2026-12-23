package net.sf.anathema.character.fairfolk.assumption;

import net.sf.anathema.character.generic.additionaltemplate.AbstractAdditionalModelAdapter;
import net.sf.anathema.character.generic.additionaltemplate.AdditionalModelType;
import net.sf.anathema.character.generic.framework.additionaltemplate.listening.GlobalCharacterChangeAdapter;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ConditionallyVisibleModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.magic.ICharm;
import net.sf.anathema.character.generic.magic.ICharmData;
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
  private boolean tabShown = false;

  public AssumptionModel(ICharacterModelContext context) {
    this.context = context;
    context.getCharacterListening().addChangeListener(new GlobalCharacterChangeAdapter() {
      @Override
      public void characterChanged() {
        if (tabShown != isTabVisible()) {
          tabShown = isTabVisible();
          fireChanged();
        }
      }
    });
  }

  @Override
  public String getTemplateId() {
    return AssumptionTemplate.ID;
  }

  @Override
  public AdditionalModelType getAdditionalModelType() {
    return AdditionalModelType.Magic;
  }

  /** The tab appears with the first Charm that has the Assumption keyword. */
  @Override
  public boolean isTabVisible() {
    for (ICharm charm : getLearnedCharms()) {
      if (charm.hasAttribute(ICharmData.ASSUMPTION)) {
        return true;
      }
    }
    return false;
  }

  private ICharm[] getLearnedCharms() {
    return context.getCharmContext().getCharmConfiguration().getLearnedCharms();
  }

  @Override
  public void addChangeListener(IChangeListener listener) {
    listeners.add(listener);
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
    for (ICharm charm : getLearnedCharms()) {
      if (charm.hasAttribute(ICharmData.ASSUMPTION) || charm.hasAttribute(new Identifier("Mutation"))) {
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
