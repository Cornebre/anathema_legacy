package net.sf.anathema.character.fairfolk.reporting;

import net.sf.anathema.character.generic.character.IGenericCharacter;
import net.sf.anathema.character.generic.magic.ICharm;
import net.sf.anathema.character.generic.magic.IDreamingForm;
import net.sf.anathema.character.reporting.pdf.content.stats.magic.CharmStats;
import net.sf.anathema.lib.resources.Resources;

/** Stats of a charm as printed on the Wyld page: cost, type and duration of its Dreaming form, everything else as for a normal charm. */
public class DreamingCharmStats extends CharmStats {

  private final IDreamingForm form;

  public DreamingCharmStats(ICharm charm, IGenericCharacter character) {
    super(charm, character);
    this.form = charm.getDreamingForm();
  }

  @Override
  public String getCostString(Resources resources) {
    return form.getCost();
  }

  @Override
  public String getType(Resources resources) {
    return form.getType();
  }

  @Override
  public String getDurationString(Resources resources) {
    return form.getDuration();
  }
}
