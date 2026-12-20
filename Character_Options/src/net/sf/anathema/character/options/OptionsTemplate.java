package net.sf.anathema.character.options;

import net.sf.anathema.character.generic.framework.additionaltemplate.model.CharacterOptions;
import net.sf.anathema.character.generic.template.additional.IGlobalAdditionalTemplate;
import net.sf.anathema.lib.util.Identifier;

public class OptionsTemplate extends Identifier implements IGlobalAdditionalTemplate {
  public static final String ID = CharacterOptions.TEMPLATE_ID;

  public OptionsTemplate() {
    super(ID);
  }
}
