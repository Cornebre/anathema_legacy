package net.sf.anathema.character.impl.model.creation.bonus.backgrounds;

import net.sf.anathema.character.generic.additionalrules.IAdditionalRules;
import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.additionaltemplate.ModelBonuses;
import net.sf.anathema.character.generic.additionalrules.ITraitCostModifier;
import net.sf.anathema.character.generic.template.creation.BackgroundCreationPointCosts;
import net.sf.anathema.character.impl.model.creation.bonus.additional.AdditionalBonusPointPoolManagement;
import net.sf.anathema.character.library.trait.visitor.IDefaultTrait;
import net.sf.anathema.character.model.background.IBackgroundConfiguration;

public class BackgroundBonusPointCostCalculator {

  public static final int MAXIMUM_VALUE_FOR_FREEBIE_POINTS = 3;
  private final IBackgroundConfiguration backgroundConfiguration;
  private final BackgroundCreationPointCosts costs;
  private int dotsSpent;
  private int bonusPointsSpent;
  private final AdditionalBonusPointPoolManagement additionalPools;
  private final int freeBackgroundDots;
  private final IAdditionalRules rules;
  private final IAdditionalModel merits;

  public BackgroundBonusPointCostCalculator(AdditionalBonusPointPoolManagement additionalPools, IBackgroundConfiguration backgroundConfiguration,
                                            BackgroundCreationPointCosts costs, int freeBackgroundDots, IAdditionalRules rules,
                                            IAdditionalModel merits) {
    this.additionalPools = additionalPools;
    this.backgroundConfiguration = backgroundConfiguration;
    this.costs = costs;
    this.freeBackgroundDots = freeBackgroundDots;
    this.rules = rules;
    this.merits = merits;
  }

  public void calculateBonusPoints() {
    clear();
    IDefaultTrait[] backgrounds = backgroundConfiguration.getBackgrounds();
    IDefaultTrait[] sortedBackgrounds = additionalPools.sortBackgrounds(backgrounds);
    for (IDefaultTrait background : sortedBackgrounds) {
      handleBackground(background);
    }
  }

  private void handleBackground(IDefaultTrait background) {
    int backgroundValue = background.getCalculationValue();
    ITraitCostModifier costModifier =  rules.getBackgroundCostModifier(background.getType());
    int additionalDotsToSpend = costModifier.getAdditionalDotsToSpend(backgroundValue);
    int additionalBonusPointsToSpend = costModifier.getAdditionalBonusPointsToSpend(backgroundValue);
    int modifiedTotalBackgroundValue = backgroundValue + additionalDotsToSpend;
    // Wanted and Known Anathema double the cost of some Backgrounds (Scroll of Heroes p. 75): each dot is paid twice
    int factor = ModelBonuses.get(merits, ModelBonuses.DOUBLE_BACKGROUND_PREFIX + background.getType().getId()) > 0 ? 2 : 1;
    int dotsToSpent = factor * (Math.max(0, Math.min(backgroundValue, MAXIMUM_VALUE_FOR_FREEBIE_POINTS) - background.getInitialValue()) + additionalDotsToSpend);
    int remainingDots = freeBackgroundDots - dotsSpent;
    int dotsSpentOnBackground = Math.min(remainingDots, dotsToSpent);
    dotsSpent += dotsSpentOnBackground;
    int bonusPointsSpentOnBackground = 0;
    int paymentsNeeded = factor * (modifiedTotalBackgroundValue - background.getInitialValue());
    for (int payment = dotsSpentOnBackground; payment < paymentsNeeded; payment++) {
      bonusPointsSpentOnBackground += costs.getBackgroundBonusPointCost().getRatingCosts(background.getInitialValue() + payment / factor);
    }
    bonusPointsSpentOnBackground += additionalBonusPointsToSpend;
    bonusPointsSpent += bonusPointsSpentOnBackground;
    additionalPools.spendOn(background, bonusPointsSpentOnBackground);
  }

  private void clear() {
    dotsSpent = 0;
    bonusPointsSpent = 0;
  }

  public int getSpentDots() {
    return dotsSpent;
  }

  public int getBonusPointSpent() {
    return bonusPointsSpent;
  }
}