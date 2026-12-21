package net.sf.anathema.character.merits;

import net.sf.anathema.character.generic.additionaltemplate.ModelBonuses;
import net.sf.anathema.character.generic.template.additional.IGlobalAdditionalTemplate;
import net.sf.anathema.lib.util.Identifier;

public class MeritsTemplate extends Identifier implements IGlobalAdditionalTemplate {
  public static final String ID = ModelBonuses.MERITS_AND_FLAWS;

  public MeritsTemplate() {
    super(ID);
  }
}
