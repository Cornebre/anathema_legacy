package net.sf.anathema.character.merits.reporting;

import net.sf.anathema.character.generic.character.IGenericCharacter;
import net.sf.anathema.character.reporting.pdf.content.RegisteredReportContent;
import net.sf.anathema.character.reporting.pdf.content.ReportContentFactory;
import net.sf.anathema.character.reporting.pdf.content.ReportSession;
import net.sf.anathema.lib.resources.Resources;

@RegisteredReportContent(produces = MeritsContent.class)
public class MeritsContentFactory implements ReportContentFactory<MeritsContent> {
  private final Resources resources;

  public MeritsContentFactory(Resources resources) {
    this.resources = resources;
  }

  @Override
  public MeritsContent create(ReportSession session, IGenericCharacter character) {
    return new MeritsContent(resources, character);
  }
}
