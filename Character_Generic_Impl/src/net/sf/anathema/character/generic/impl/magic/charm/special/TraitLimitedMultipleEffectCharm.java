package net.sf.anathema.character.generic.impl.magic.charm.special;

import net.sf.anathema.lib.data.Condition;
import net.sf.anathema.character.generic.character.IGenericTraitCollection;
import net.sf.anathema.character.generic.IBasicCharacterData;
import net.sf.anathema.character.generic.magic.ICharm;
import net.sf.anathema.character.generic.magic.charms.ICharmLearnableArbitrator;
import net.sf.anathema.character.generic.magic.charms.special.ISubeffect;
import net.sf.anathema.character.generic.magic.charms.special.SubEffects;
import net.sf.anathema.character.generic.traits.ITraitType;

import java.util.ArrayList;
import java.util.List;

/** A Charm bought once per option (each at full cost), at most as many options as the rating of a trait. */
public class TraitLimitedMultipleEffectCharm extends MultipleEffectCharm {

  private final ITraitType limitingTrait;

  public TraitLimitedMultipleEffectCharm(String charmId, String[] effectIds, ITraitType limitingTrait) {
    super(charmId, effectIds);
    this.limitingTrait = limitingTrait;
  }

  @Override
  public SubEffects buildSubeffects(IBasicCharacterData data, final IGenericTraitCollection traitCollection,
                                    final ICharmLearnableArbitrator arbitrator, final ICharm charm) {
    final List<ISubeffect> effects = new ArrayList<>();
    Condition learnable = new Condition() {
      @Override
      public boolean isFulfilled() {
        int learned = 0;
        for (ISubeffect effect : effects) {
          learned += effect.isLearned() ? 1 : 0;
        }
        return arbitrator.isLearnable(charm) && learned < traitCollection.getTrait(limitingTrait).getCurrentValue();
      }
    };
    for (String id : effectIds) {
      effects.add(new Subeffect(id, data, learnable));
    }
    return new ArraySubEffects(effects.toArray(new ISubeffect[effects.size()]));
  }
}
