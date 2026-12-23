package net.sf.anathema.character.fairfolk.reporting;

import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Font;
import net.sf.anathema.character.fairfolk.stasis.StasisTemplate;
import net.sf.anathema.character.library.virtueflaw.model.IVirtueFlaw;
import net.sf.anathema.character.library.virtueflaw.presenter.IVirtueFlawModel;
import net.sf.anathema.character.mutations.reporting.MutationContent;
import net.sf.anathema.character.reporting.pdf.rendering.boxes.virtueflaw.VirtueFlawBoxEncoder;
import net.sf.anathema.character.reporting.pdf.rendering.extent.Bounds;
import net.sf.anathema.character.reporting.pdf.rendering.extent.Position;
import net.sf.anathema.character.reporting.pdf.rendering.general.box.ContentEncoder;
import net.sf.anathema.character.reporting.pdf.content.ReportSession;
import net.sf.anathema.character.reporting.pdf.rendering.graphics.SheetGraphics;
import net.sf.anathema.character.reporting.pdf.rendering.graphics.SimpleColumn;
import net.sf.anathema.lib.resources.Resources;

import java.util.ArrayList;
import java.util.List;

import static net.sf.anathema.character.reporting.pdf.rendering.page.IVoidStateFormatConstants.REDUCED_LINE_HEIGHT;

/** The ten boxes of the Stasis track (Errata), the Lure, then the mutations, which otherwise would have been printed here. */
class StasisEncoder implements ContentEncoder {

  private static final int TRACK_LENGTH = 10;
  private static final float MINIMUM_FONT_SIZE = 4;
  private static final float FONT_SIZE_STEP = 0.5f;
  private final Resources resources;

  StasisEncoder(Resources resources) {
    this.resources = resources;
  }

  @Override
  public void encode(SheetGraphics graphics, ReportSession session, Bounds bounds) throws DocumentException {
    IVirtueFlaw lure = ((IVirtueFlawModel) session.getCharacter().getAdditionalModel(StasisTemplate.ID)).getVirtueFlaw();
    float trackHeight = new VirtueFlawBoxEncoder().encodeHeight(graphics, bounds, lure.getLimitTrait().getCurrentValue(), TRACK_LENGTH);
    float y = bounds.getMaxY() - trackHeight - 1;
    List<String> mutations = session.createContent(MutationContent.class).getPrintEntries();
    List<String[]> paragraphs = new ArrayList<>();
    if (lure.getRoot() != null || !lure.getName().isEmpty()) {
      paragraphs.add(new String[]{createLureLabel(lure), lure.getName().isEmpty() ? "" : lure.getName().getText()});
    }
    if (!mutations.isEmpty()) {
      paragraphs.add(new String[]{resources.getString("FairFolk.Stasis.Mutations"), String.join(", ", mutations)});
    }
    if (!paragraphs.isEmpty()) {
      y = encodeParagraphs(graphics, new Bounds(bounds.x, bounds.y, bounds.width, y - bounds.y), paragraphs);
    }
    for (y -= REDUCED_LINE_HEIGHT; y > bounds.y; y -= REDUCED_LINE_HEIGHT) {
      graphics.createHorizontalLineByCoordinate(new Position(bounds.x, y), bounds.getMaxX()).encode();
    }
  }

  private String createLureLabel(IVirtueFlaw lure) {
    String label = resources.getString("FairFolk.Lure");
    return lure.getRoot() == null ? label : label + " (" + resources.getString("VirtueType.Name." + lure.getRoot().getId()) + ")";
  }

  /** The box is small: long texts are printed smaller rather than cut off. */
  private float encodeParagraphs(SheetGraphics graphics, Bounds bounds, List<String[]> paragraphs) {
    float size = graphics.createTableFont().getSize();
    while (size > MINIMUM_FONT_SIZE && SimpleColumn.hasMoreText(createColumn(graphics, bounds, paragraphs, size).simulate())) {
      size -= FONT_SIZE_STEP;
    }
    SimpleColumn column = createColumn(graphics, bounds, paragraphs, size);
    column.encode();
    return column.getYLine();
  }

  private SimpleColumn createColumn(SheetGraphics graphics, Bounds bounds, List<String[]> paragraphs, float size) {
    Font textFont = graphics.createTableFont();
    textFont.setSize(size);
    Font labelFont = new Font(textFont);
    labelFont.setStyle(Font.BOLD);
    Phrase phrase = new Phrase();
    for (String[] paragraph : paragraphs) {
      if (!phrase.isEmpty()) {
        phrase.add(Chunk.NEWLINE);
      }
      phrase.add(new Chunk(paragraph[0] + ": ", labelFont));
      phrase.add(new Chunk(paragraph[1], textFont));
    }
    float leading = Math.min(REDUCED_LINE_HEIGHT, size + 1.5f);
    return graphics.createSimpleColumn(bounds).withLeading(leading).andTextPart(phrase).get();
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
