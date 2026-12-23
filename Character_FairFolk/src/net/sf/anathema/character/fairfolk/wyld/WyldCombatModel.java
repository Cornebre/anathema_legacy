package net.sf.anathema.character.fairfolk.wyld;

import net.sf.anathema.character.fairfolk.grace.GraceLinks;
import net.sf.anathema.character.fairfolk.FairFolkCharacterType;
import net.sf.anathema.character.generic.additionaltemplate.AbstractAdditionalModelAdapter;
import net.sf.anathema.character.generic.additionaltemplate.AdditionalModelType;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.CharacterOptions;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.generic.traits.types.AbilityType;
import net.sf.anathema.character.generic.traits.types.AttributeType;
import net.sf.anathema.character.generic.traits.types.GraceType;
import net.sf.anathema.character.generic.traits.types.OtherTraitType;
import net.sf.anathema.lib.control.IChangeListener;

import java.util.ArrayList;
import java.util.List;

/** Read-only values for shaping combat, computed from the character's traits and learned charms. */
public class WyldCombatModel extends AbstractAdditionalModelAdapter implements IWyldCombatModel {

  private final WyldCombatTemplate template;
  private final ICharacterModelContext context;
  private final boolean fairFolk;
  private final List<IChangeListener> listeners = new ArrayList<>();

  public WyldCombatModel(WyldCombatTemplate template, ICharacterModelContext context) {
    this.template = template;
    this.context = context;
    this.fairFolk = FairFolkCharacterType.isRaksha(context.getBasicCharacterContext().getTemplateType());
  }

  @Override
  public boolean isActive() {
    return fairFolk || CharacterOptions.gracesEnabled(context);
  }

  /**
   * Noble raksha round fractions up, commoners (heroic commoners included) down (Graceful Wicked Masques p. 123).
   * The book has no rule for others: they round like their normal DVs, up for Essence users and down for mortals.
   */
  private int half(double sum) {
    return (int) (roundsUp() ? Math.ceil(sum / 2.0) : Math.floor(sum / 2.0));
  }

  private boolean roundsUp() {
    if (!fairFolk) {
      return context.getBasicCharacterContext().getCharacterType().isEssenceUser();
    }
    String subType = context.getBasicCharacterContext().getTemplateType().getSubType().getId();
    return !"Commoner".equals(subType) && !"HeroicCommoner".equals(subType);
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
    return value(grace.getAttackAttribute()) + highestAbility(grace);
  }

  @Override
  public int getShapingRoll(ShapingGrace grace) {
    int best = 0;
    for (ITraitType attribute : grace.getShapingAttributes()) {
      best = Math.max(best, value(attribute));
    }
    return best + highestAbility(grace);
  }

  @Override
  public int getEntanglementPool(ShapingGrace grace) {
    ITraitType[] attributes;
    switch (grace) {
      case Cup:
        attributes = new ITraitType[]{AttributeType.Charisma, AttributeType.Manipulation};
        break;
      case Staff:
        attributes = new ITraitType[]{AttributeType.Charisma, AttributeType.Intelligence};
        break;
      case Sword:
        attributes = new ITraitType[]{AttributeType.Dexterity, AttributeType.Strength};
        break;
      case Way:
        attributes = new ITraitType[]{AttributeType.Perception, AttributeType.Wits};
        break;
      default:
        return -1;
    }
    int best = 0;
    for (ITraitType attribute : attributes) {
      best = Math.max(best, value(attribute));
    }
    return best + highestAbility(grace);
  }

  @Override
  public int getSurveyPool() {
    return value(AttributeType.Perception) + value(AbilityType.Awareness);
  }

  @Override
  public int getHidePool() {
    return value(AttributeType.Intelligence) + value(AbilityType.Stealth);
  }

  @Override
  public int getSlidePool() {
    return value(AttributeType.Intelligence) + value(AbilityType.Craft);
  }

  @Override
  public int getBaseDamage(ShapingGrace grace) {
    return value(grace.getDamageAttribute());
  }

  @Override
  public int getShapingSoak(ShapingGrace grace) {
    if (hasGrace(grace)) {
      return value(grace.getSoakAttribute()) + value(OtherTraitType.Willpower);
    }
    //without the Grace one counts as Creation-born against its attacks (Graceful Wicked Masques ch. 5)
    return value(OtherTraitType.Willpower) + value(OtherTraitType.Essence) + exaltShapingBonus();
  }

  private int exaltShapingBonus() {
    String type = context.getBasicCharacterContext().getCharacterType().getId();
    switch (type) {
      case "Dragon-Blooded":
        return 2;
      case "Sidereal":
      case "Lunar":
        return 4;
      case "Solar":
      case "Abyssal":
      case "Infernal":
        return 6;
      default:
        return 0;
    }
  }

  @Override
  public int getShapingDefence(ShapingGrace grace) {
    return half(value(grace.getDefenceAttribute()) + highestAbility(grace));
  }

  @Override
  public int getShapingDefence(ShapingGrace grace, int weaponDefence) {
    return half(value(grace.getDefenceAttribute()) + highestAbility(grace) + weaponDefence);
  }

  @Override
  public int getHeartDefence() {
    double sum = value(OtherTraitType.Willpower) / 2.0 + value(AbilityType.Dodge);
    if (value(OtherTraitType.Essence) >= 2) {
      sum += value(OtherTraitType.Essence);
    }
    return half(sum);
  }

  @Override
  public int getChannels(ShapingGrace grace) {
    return hasGrace(grace) ? value(grace.getGrace()) : 0;
  }

  @Override
  public int getHealthLevels(ShapingGrace grace) {
    if (!hasGrace(grace)) {
      return 0;
    }
    int base = grace.getVirtue() != null ? value(grace.getVirtue()) : value(OtherTraitType.Willpower) / 2;
    return base + value(grace.getGrace());
  }

  @Override
  public int getHealthMaximum(ShapingGrace grace) {
    int highestVirtue = 7; // Virtues normally stop at 5, some effects raise them to 7
    int highestWillpower = 10;
    // the Way track (Willpower / 2) could be shorter, but all tracks are drawn equally wide
    return Math.max(highestVirtue, highestWillpower / 2) + net.sf.anathema.character.fairfolk.grace.GraceTemplateFactory.MAXIMUM_RATING;
  }

  @Override
  public int getGraceRating(GraceType grace) {
    return value(grace);
  }

  @Override
  public int getJoinShapingBattle() {
    net.sf.anathema.character.fairfolk.graces.IGraceModel graces =
            (net.sf.anathema.character.fairfolk.graces.IGraceModel) context.getAdditionalModel(net.sf.anathema.character.fairfolk.graces.GraceTemplate.ID);
    int sum = 0;
    for (GraceType grace : GraceType.values()) {
      if (graces != null && graces.isFeedingGrace(grace)) {
        sum += value(grace);
      }
    }
    return sum;
  }

  @Override
  public int getDisplayMaximum(GraceType grace) {
    boolean way = grace == GraceType.Way;
    int maximum = way ? 10 : 5;
    for (GraceType linked : GraceLinks.PURCHASABLE) {
      if ((linked == GraceType.Way) == way) {
        maximum = Math.max(maximum, value(GraceLinks.linkedTrait(linked)));
      }
    }
    return Math.max(maximum, value(grace));
  }

  @Override
  public boolean hasGrace(ShapingGrace grace) {
    return value(grace.getGrace()) > 0;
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
}
