package net.sf.anathema.character.merits.reporting;

import net.sf.anathema.character.reporting.pdf.content.BasicContent;
import net.sf.anathema.character.reporting.pdf.rendering.boxes.AbstractEncoderFactory;
import net.sf.anathema.character.reporting.pdf.rendering.boxes.EncodingMetrics;
import net.sf.anathema.character.reporting.pdf.rendering.boxes.PreferredHeight;
import net.sf.anathema.character.reporting.pdf.rendering.boxes.RegisteredEncoderFactory;
import net.sf.anathema.character.reporting.pdf.rendering.general.box.ContentEncoder;
import net.sf.anathema.character.reporting.pdf.rendering.graphics.SheetGraphics;
import net.sf.anathema.lib.resources.Resources;

import static net.sf.anathema.character.reporting.pdf.rendering.page.IVoidStateFormatConstants.REDUCED_LINE_HEIGHT;
import static net.sf.anathema.character.reporting.pdf.rendering.page.IVoidStateFormatConstants.TABLE_FONT_SIZE;

@RegisteredEncoderFactory
public class MeritsEncoderFactory extends AbstractEncoderFactory {
  public static final String ID = "MeritsAndFlaws";

  public MeritsEncoderFactory() {
    super(ID);
    setPreferredHeight(new PreferredHeight() {
      @Override
      public float getValue(EncodingMetrics metrics, float width) {
        MeritsContent content = metrics.getSession().createContent(MeritsContent.class);
        SheetGraphics graphics = metrics.createSimulateGraphics(width);
        float textWidth = 0;
        for (String entry : content.getPrintEntries()) {
          textWidth += graphics.getBaseFont().getWidthPoint(entry + ", ", TABLE_FONT_SIZE);
        }
        int lines = Math.max(1, (int) Math.ceil(textWidth * 1.1f / Math.max(1f, width)));
        return (lines + 1) * REDUCED_LINE_HEIGHT + 2;
      }
    });
  }

  @Override
  public ContentEncoder create(Resources resources, BasicContent content) {
    return new MeritsEncoder();
  }

  @Override
  public boolean supports(BasicContent content) {
    return true;
  }
}
