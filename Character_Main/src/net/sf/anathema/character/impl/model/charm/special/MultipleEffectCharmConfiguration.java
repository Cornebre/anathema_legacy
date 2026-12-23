package net.sf.anathema.character.impl.model.charm.special;

import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.magic.ICharm;
import net.sf.anathema.character.generic.magic.charms.ICharmLearnableArbitrator;
import net.sf.anathema.character.generic.magic.charms.special.IMultipleEffectCharm;
import net.sf.anathema.character.generic.magic.charms.special.ISpecialCharmLearnListener;
import net.sf.anathema.character.generic.magic.charms.special.ISubeffect;
import net.sf.anathema.character.generic.magic.charms.special.SubEffects;
import net.sf.anathema.character.model.charm.special.IMultipleEffectCharmConfiguration;
import net.sf.anathema.lib.control.IChangeListener;
import net.sf.anathema.character.generic.traits.types.AttributeType;
import net.sf.anathema.character.library.trait.DefaultTrait;
import net.sf.anathema.lib.util.Identifier;
import org.jmock.example.announcer.Announcer;

public class MultipleEffectCharmConfiguration implements IMultipleEffectCharmConfiguration {
  private final ICharm charm;
  private final SubEffects subeffects;
  private final Announcer<ISpecialCharmLearnListener> control = Announcer.to(ISpecialCharmLearnListener.class);

  public MultipleEffectCharmConfiguration(ICharacterModelContext context, ICharm charm, IMultipleEffectCharm visited,
                                          ICharmLearnableArbitrator arbitrator) {
    this.charm = charm;
    this.subeffects = visited.buildSubeffects(context.getBasicCharacterContext(), context.getTraitCollection(), arbitrator, charm);
    for (ISubeffect subeffect : subeffects) {
      if (charm.hasAttribute(new Identifier("TraitBonus"))) {
        grantTraitBonus(context, subeffect);
      }
      subeffect.addChangeListener(new IChangeListener() {
        @Override
        public void changeOccurred() {
          fireLearnCountChanged();
        }
      });
    }
  }

  /** With the attribute TraitBonus, an option named "A" or "AAndB" adds a free dot to each of these traits. */
  private void grantTraitBonus(final ICharacterModelContext context, final ISubeffect subeffect) {
    final boolean[] granted = {false};
    subeffect.addChangeListener(new IChangeListener() {
      @Override
      public void changeOccurred() {
        if (subeffect.isLearned() == granted[0]) {
          return;
        }
        granted[0] = subeffect.isLearned();
        for (String name : subeffect.getId().split("And")) {
          DefaultTrait trait = (DefaultTrait) context.getTraitCollection().getTrait(AttributeType.valueOf(name));
          trait.applyValueBonus(granted[0] ? 1 : -1);
        }
      }
    });
  }

  @Override
  public void forget() {
    for (ISubeffect effect : subeffects) {
      effect.setLearned(false);
    }
  }

  @Override
  public void learn(boolean experienced) {
    ISubeffect firstEffect = subeffects.getEffects()[0];
    if (experienced && getCurrentLearnCount() == 0) {
      firstEffect.setExperienceLearned(true);
    } else if (!experienced && getCreationLearnCount() == 0) {
      firstEffect.setCreationLearned(true);
    }
  }

  private void fireLearnCountChanged() {
    control.announce().learnCountChanged(getCurrentLearnCount());
  }

  @Override
  public void addSpecialCharmLearnListener(ISpecialCharmLearnListener listener) {
    control.addListener(listener);
  }

  @Override
  public ICharm getCharm() {
    return charm;
  }

  @Override
  public ISubeffect[] getEffects() {
    return subeffects.getEffects();
  }

  @Override
  public ISubeffect getEffectById(final String id) {
    return subeffects.getById(id);
  }

  @Override
  public int getCreationLearnCount() {
    int sum = 0;
    for (ISubeffect subeffect : subeffects) {
      if (subeffect.isCreationLearned()) {
        sum++;
      }
    }
    return sum;
  }

  @Override
  public int getCurrentLearnCount() {
    int sum = 0;
    for (ISubeffect subeffect : subeffects) {
      if (subeffect.isLearned()) {
        sum++;
      }
    }
    return sum;
  }

  protected SubEffects getSubeffects() {
    return subeffects;
  }
}