package net.sf.anathema.character.fairfolk.wyld;

import net.sf.anathema.character.fairfolk.FairFolkCharacterType;
import net.sf.anathema.character.generic.additionaltemplate.AbstractAdditionalModelAdapter;
import net.sf.anathema.character.generic.additionaltemplate.AdditionalModelType;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.CharacterOptions;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ConditionallyVisibleModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.magic.ICharm;
import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.generic.traits.types.AbilityType;
import net.sf.anathema.character.generic.traits.types.OtherTraitType;
import net.sf.anathema.character.generic.traits.types.GraceType;
import net.sf.anathema.lib.control.IChangeListener;

import java.util.ArrayList;
import java.util.List;

/** Read-only values for shaping combat, computed from the character's traits and learned charms. */
public class WyldCombatModel extends AbstractAdditionalModelAdapter implements IWyldCombatModel, ConditionallyVisibleModel {

  private final WyldCombatTemplate template;
  private final ICharacterModelContext context;
  private final boolean fairFolk;
  private final List<IChangeListener> listeners = new ArrayList<>();

  public WyldCombatModel(WyldCombatTemplate template, ICharacterModelContext context) {
    this.template = template;
    this.context = context;
    this.fairFolk = FairFolkCharacterType.ID.equals(context.getBasicCharacterContext().getCharacterType().getId());
  }

  @Override
  public ICharacterModelContext getContext() {
    return context;
  }

  @Override
  public List<ICharm> getCharmsWithDreamingForm() {
    List<ICharm> result = new ArrayList<>();
    for (ICharm charm : context.getCharmContext().getCharmConfiguration().getLearnedCharms()) {
      if (charm.getDreamingForm() != null) {
        result.add(charm);
      }
    }
    return result;
  }

  private int value(ITraitType type) {
    return context.getTraitCollection().getTrait(type).getCurrentValue();
  }

  private int highestAbility(ShapingGrace grace) {
    int highest = 0;
    for (ITraitType ability : grace.getAbilities()) {
      highest = Math.max(highest, value(ability));
    }
    return highest;
  }

  @Override
  public int getShapingPool(ShapingGrace grace) {
    return grace.canAttack() ? value(grace.getAttackAttribute()) + highestAbility(grace) : 0;
  }

  @Override
  public int getShapingDefence(ShapingGrace grace) {
    if (grace == ShapingGrace.Heart) {
      double sum = value(OtherTraitType.Willpower) / 2.0 + value(AbilityType.Dodge);
      if (value(OtherTraitType.Essence) >= 2) {
        sum += value(OtherTraitType.Essence);
      }
      return (int) Math.ceil(sum / 2.0);
    }
    return (int) Math.ceil((value(grace.getDefenceAttribute()) + highestAbility(grace)) / 2.0);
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
    listeners.add(listener);
  }

  @Override
  public boolean isTabVisible() {
    return fairFolk || CharacterOptions.gracesEnabled(context);
  }
}
