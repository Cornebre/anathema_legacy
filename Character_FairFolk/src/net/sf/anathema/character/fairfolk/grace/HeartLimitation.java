package net.sf.anathema.character.fairfolk.grace;

import net.sf.anathema.character.fairfolk.graces.GraceTemplate;
import net.sf.anathema.character.fairfolk.graces.IGraceModel;
import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.character.IGenericCharacter;
import net.sf.anathema.character.generic.character.ILimitationContext;
import net.sf.anathema.character.generic.traits.ITraitType;

/** The Heart Grace: free up to 3 in play, 4 only at 200+ experience (20 XP). */
public class HeartLimitation extends TraitBasedLimitation {

  public HeartLimitation(int fixedLimit, int absoluteLimit, ITraitType[] allLinkedTypes) {
    super(fixedLimit, absoluteLimit, allLinkedTypes);
  }

  @Override
  public int getCurrentMaximum(ILimitationContext limitationContext, boolean modified) {
    if (limitationContext instanceof IGenericCharacter) {
      IAdditionalModel model = ((IGenericCharacter) limitationContext).getAdditionalModel(GraceTemplate.ID);
      if (model instanceof IGraceModel) {
        return ((IGraceModel) model).getHeartCap();
      }
    }
    return super.getCurrentMaximum(limitationContext, modified);
  }
}
