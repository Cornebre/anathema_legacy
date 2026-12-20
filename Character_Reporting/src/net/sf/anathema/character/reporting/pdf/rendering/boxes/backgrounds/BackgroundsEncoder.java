package net.sf.anathema.character.reporting.pdf.rendering.boxes.backgrounds;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.CharacterOptions;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterOptions;
import com.itextpdf.text.DocumentException;
import net.sf.anathema.character.generic.backgrounds.IBackgroundInfo;
import net.sf.anathema.character.generic.framework.configuration.AnathemaCharacterPreferences;
import net.sf.anathema.character.generic.traits.IGenericTrait;
import net.sf.anathema.character.reporting.pdf.content.ReportSession;
import net.sf.anathema.character.reporting.pdf.rendering.extent.Bounds;
import net.sf.anathema.character.reporting.pdf.rendering.extent.Position;
import net.sf.anathema.character.reporting.pdf.rendering.general.box.ContentEncoder;
import net.sf.anathema.character.reporting.pdf.rendering.general.traits.PdfTraitEncoder;
import net.sf.anathema.character.reporting.pdf.rendering.graphics.SheetGraphics;
import net.sf.anathema.lib.resources.Resources;

import static net.sf.anathema.character.reporting.pdf.rendering.page.IVoidStateFormatConstants.LINE_HEIGHT;

public class BackgroundsEncoder implements ContentEncoder {
  // TODO: Give this and PdfIntimacyEncoder a common base class, which may be more broadly useful.

  private final Resources resources;
  private final PdfTraitEncoder traitEncoder;

  public BackgroundsEncoder(Resources resources) {
    this.resources = resources;
    this.traitEncoder = PdfTraitEncoder.createSmallTraitEncoder();
  }

  @Override
  public void encode(SheetGraphics graphics, ReportSession reportSession, Bounds bounds) throws DocumentException {
    float yPosition = bounds.getMaxY() - LINE_HEIGHT;
    int maximumDots = getMaximumDots(reportSession);
    boolean printZeroBackgrounds = AnathemaCharacterPreferences.getDefaultPreferences().printZeroBackgrounds();
    for (IGenericTrait background : reportSession.getCharacter().getBackgrounds()) {
      if (yPosition < bounds.getMinY()) {
        return;
      }
      if (!printZeroBackgrounds && background.getCurrentValue() == 0) {
        continue;
      }
      String backgroundName = getBackgroundName((IBackgroundInfo) background);
      Position position = new Position(bounds.x, yPosition);
      int value = background.getCurrentValue();
      traitEncoder.encodeWithText(graphics, backgroundName, position, bounds.width, value, maximumDots);
      yPosition -= LINE_HEIGHT;
    }
    encodeEmptyLines(graphics, bounds, yPosition, maximumDots);
  }

  private int getMaximumDots(ReportSession reportSession) {
    IAdditionalModel model = reportSession.getCharacter().getAdditionalModel(CharacterOptions.TEMPLATE_ID);
    int maximum = model instanceof ICharacterOptions ? ((ICharacterOptions) model).getMaximumBackgroundLevel() : ICharacterOptions.DEFAULT_MAXIMUM_BACKGROUND_LEVEL;
    return Math.max(maximum, 1);
  }

  private String getBackgroundName(IBackgroundInfo background) {
    String backgroundName = background.getName(resources);
    String description = background.getDescription();
    return backgroundName + (description != null ? " (" + description + ")" : "");
  }

  private void encodeEmptyLines(SheetGraphics graphics, Bounds bounds, float yPosition, int maximumDots) {
    while (yPosition > bounds.getMinY()) {
      Position position = new Position(bounds.x, yPosition);
      traitEncoder.encodeWithLine(graphics, position, bounds.width, 0, maximumDots);
      yPosition -= LINE_HEIGHT;
    }
  }

  @Override
  public String getHeader(ReportSession session) {
    return resources.getString("Sheet.Header.Backgrounds");
  }

  @Override
  public boolean hasContent(ReportSession session) {
    return true;
  }
}
