package net.sf.anathema.character.merits.reporting;

import net.sf.anathema.character.reporting.pdf.rendering.general.LineFillingContentEncoder;

public class MeritsEncoder extends LineFillingContentEncoder<MeritsContent> {
  public MeritsEncoder() {
    super(MeritsContent.class);
  }
}
