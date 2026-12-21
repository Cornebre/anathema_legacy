package net.sf.anathema.character.fairfolk.wyld;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.magic.ICharm;

import java.util.List;

public interface IWyldCombatModel extends IAdditionalModel {

  ICharacterModelContext getContext();

  /** Learned charms that embed a Dreaming form. */
  List<ICharm> getCharmsWithDreamingForm();

  /** Shaping attack dice pool (without weapon accuracy) of a Grace: Cup, Ring, Staff or Sword. */
  int getShapingPool(ShapingGrace grace);

  /** Shaping defence value (without weapon defence) of a Grace. */
  int getShapingDefence(ShapingGrace grace);
}
