package net.sf.anathema.character.fairfolk.reporting;

import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Phrase;
import net.sf.anathema.character.mutations.reporting.MutationContent;
import net.sf.anathema.character.reporting.pdf.rendering.boxes.virtueflaw.VirtueFlawBoxEncoder;
import net.sf.anathema.character.reporting.pdf.rendering.extent.Bounds;
import net.sf.anathema.character.reporting.pdf.rendering.extent.Position;
import net.sf.anathema.character.reporting.pdf.rendering.general.box.ContentEncoder;
import net.sf.anathema.character.reporting.pdf.content.ReportSession;
import net.sf.anathema.character.reporting.pdf.rendering.graphics.SheetGraphics;
import net.sf.anathema.lib.resources.Resources;

import java.util.List;

import static net.sf.anathema.character.reporting.pdf.rendering.page.IVoidStateFormatConstants.REDUCED_LINE_HEIGHT;

/** The ten boxes of the Stasis track (Errata), then the mutations, which otherwise would have been printed here. */
class StasisEncoder implements ContentEncoder {

  private static final int TRACK_LENGTH = 10;
  private final Resources resources;

  StasisEncoder(Resources resources) {
    this.resources = resources;
  }

  @Override
  public void encode(SheetGraphics graphics, ReportSession session, Bounds bounds) throws DocumentException {
    float trackHeight = new VirtueFlawBoxEncoder().encodeHeight(graphics, bounds, 0, TRACK_LENGTH);
    float y = bounds.getMaxY() - trackHeight - 1;
    List<String> mutations = session.createContent(MutationContent.class).getPrintEntries();
    if (!mutations.isEmpty()) {
      String text = resources.getString("FairFolk.Stasis.Mutations") + ": " + String.join(", ", mutations);
      Bounds textBounds = new Bounds(bounds.x, bounds.y, bounds.width, y - bounds.y);
      y = graphics.createSimpleColumn(textBounds).withLeading(REDUCED_LINE_HEIGHT)
              .andTextPart(new Phrase(text, graphics.createTableFont())).encode().getYLine();
    }
    for (y -= REDUCED_LINE_HEIGHT; y > bounds.y; y -= REDUCED_LINE_HEIGHT) {
      graphics.createHorizontalLineByCoordinate(new Position(bounds.x, y), bounds.getMaxX()).encode();
    }
  }

  @Override
  public boolean hasContent(ReportSession session) {
    return true;
  }

  @Override
  public String getHeader(ReportSession session) {
    return resources.getString("Sheet.Header.Stasis");
  }
}
