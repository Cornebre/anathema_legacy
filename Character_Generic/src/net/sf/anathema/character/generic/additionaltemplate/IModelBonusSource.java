package net.sf.anathema.character.generic.additionaltemplate;

/**
 * An additional model that grants named numeric bonuses to the rules of other modules (Pain Tolerance levels, Dash yards,
 * background cost factors...). Lets core code read them without reflection. Unknown keys yield 0.
 */
public interface IModelBonusSource {

  int getBonus(String key);
}
