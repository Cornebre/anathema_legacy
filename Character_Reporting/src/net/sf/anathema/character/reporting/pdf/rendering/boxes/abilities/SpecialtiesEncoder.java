package net.sf.anathema.character.reporting.pdf.rendering.boxes.abilities;

import net.sf.anathema.character.generic.character.IGenericCharacter;
import net.sf.anathema.character.reporting.pdf.content.ReportSession;
import net.sf.anathema.character.reporting.pdf.content.stats.IValuedTraitReference;
import net.sf.anathema.character.reporting.pdf.rendering.extent.Position;
import net.sf.anathema.character.reporting.pdf.rendering.general.traits.AbstractNamedTraitEncoder;
import net.sf.anathema.character.reporting.pdf.rendering.general.traits.INamedTraitEncoder;
import net.sf.anathema.character.reporting.pdf.rendering.general.traits.PdfTraitEncoder;
import net.sf.anathema.character.reporting.pdf.rendering.graphics.SheetGraphics;
import net.sf.anathema.lib.resources.Resources;

import static net.sf.anathema.character.reporting.pdf.rendering.page.IVoidStateFormatConstants.LINE_HEIGHT;

public class SpecialtiesEncoder extends AbstractNamedTraitEncoder implements INamedTraitEncoder {

  private final int specialtyCount;

  public SpecialtiesEncoder(Resources resources, PdfTraitEncoder encoder, int specialtyCount) {
    super(resources, encoder);
    this.specialtyCount = specialtyCount;
  }

  @Override
  public float encode(SheetGraphics graphics, ReportSession session, Position position, float width, float height) {
    IGenericCharacter character = session.getCharacter();
    String title = getResources().getString("Sheet.AbilitySubHeader.Specialties");
    IValuedTraitReference[] specialties = getSpecialties(character, character.getAbilityTypeGroups());
    IValuedTraitReference[] attributeSpecialties = getSpecialties(character, character.getAttributeTypeGroups());
    int abilityLines = specialtyCount > 0 ? specialtyCount : getLineCount(title, height);
    if (attributeSpecialties.length == 0) {
      return _drawNamedTraitSection(graphics, title, specialties, position, width, abilityLines, 3);
    }
    //the height includes the gap above; the gap between the sections and the second header are lost as well
    int allLines = getLineCount(title, height + getLineHeight() - 2 * LINE_HEIGHT - getHeaderHeight());
    int attributeLines = Math.min(attributeSpecialties.length, Math.max(0, allLines - Math.min(specialties.length, abilityLines)));
    abilityLines = Math.min(abilityLines, allLines - attributeLines);
    float encodedHeight = _drawNamedTraitSection(graphics, title, specialties, position, width, abilityLines, 3) + LINE_HEIGHT;
    String attributeTitle = getResources().getString("Sheet.AbilitySubHeader.AttributeSpecialties");
    Position attributePosition = new Position(position.x, position.y - encodedHeight);
    return encodedHeight + _drawNamedTraitSection(graphics, attributeTitle, attributeSpecialties, attributePosition, width, attributeLines, 3);
  }
}
