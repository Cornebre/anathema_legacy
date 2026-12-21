package net.sf.anathema.character.reporting.pdf.rendering.boxes.virtueflaw;

import net.sf.anathema.character.reporting.pdf.rendering.extent.Bounds;
import net.sf.anathema.character.reporting.pdf.rendering.extent.Position;
import net.sf.anathema.character.reporting.pdf.rendering.general.traits.PdfTraitEncoder;
import net.sf.anathema.character.reporting.pdf.rendering.graphics.SheetGraphics;

import static net.sf.anathema.character.reporting.pdf.rendering.page.IVoidStateFormatConstants.PADDING;

public class VirtueFlawBoxEncoder {

  public Bounds encode(SheetGraphics graphics, Bounds bounds, int currentLimit) {
    return encode(graphics, bounds, currentLimit, 10);
  }

  /** The Limit track may be shorter than 10 (Greater Curse Flaw). */
  public Bounds encode(SheetGraphics graphics, Bounds bounds, int currentLimit, int maximum) {
    return new Bounds(bounds.x, bounds.y, bounds.width, bounds.height - encodeHeight(graphics, bounds, currentLimit, maximum));
  }

  public float encodeHeight(SheetGraphics graphics, Bounds bounds, int currentLimit) {
    return encodeHeight(graphics, bounds, currentLimit, 10);
  }

  public float encodeHeight(SheetGraphics graphics, Bounds bounds, int currentLimit, int maximum) {
    PdfTraitEncoder traitEncoder = PdfTraitEncoder.createLargeTraitEncoder();
    float traitBaseLine = bounds.getMaxY() - traitEncoder.getTraitHeight();
    float padding = PADDING / 2.0f;
    Position traitPosition = new Position(bounds.x + padding, traitBaseLine);
    return traitEncoder.encodeSquaresCenteredAndUngrouped(graphics, traitPosition, bounds.width - 2 * padding, currentLimit, maximum);
  }
}
