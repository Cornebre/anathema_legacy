package net.sf.anathema.character.fairfolk.wyld;

import net.sf.anathema.character.generic.template.additional.IGlobalAdditionalTemplate;
import net.sf.anathema.lib.util.Identifier;

/** The Wyld combat page: Dreaming forms and shaping combat values. Present on every character like the Graces. */
public class WyldCombatTemplate extends Identifier implements IGlobalAdditionalTemplate {
  public static final String ID = "FairFolk.WyldCombat.Template";

  public WyldCombatTemplate() {
    super(ID);
  }
}
