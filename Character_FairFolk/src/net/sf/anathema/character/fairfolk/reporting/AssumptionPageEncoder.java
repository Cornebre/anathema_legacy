package net.sf.anathema.character.fairfolk.reporting;

import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Font;
import net.sf.anathema.character.reporting.pdf.content.ReportSession;
import net.sf.anathema.character.reporting.pdf.layout.Sheet;
import net.sf.anathema.character.reporting.pdf.rendering.extent.Bounds;
import net.sf.anathema.character.reporting.pdf.rendering.extent.Position;
import net.sf.anathema.character.reporting.pdf.rendering.general.box.ContentEncoder;
import net.sf.anathema.character.reporting.pdf.rendering.general.box.PdfBoxEncoder;
import net.sf.anathema.character.reporting.pdf.rendering.graphics.SheetGraphics;
import net.sf.anathema.character.reporting.pdf.rendering.page.PageConfiguration;
import net.sf.anathema.character.reporting.pdf.rendering.page.PageEncoder;
import net.sf.anathema.framework.reporting.pdf.PageSize;
import net.sf.anathema.character.generic.magic.ICharm;
import net.sf.anathema.lib.resources.Resources;
import net.sf.anathema.character.fairfolk.assumption.AssumptionForm;
import net.sf.anathema.character.fairfolk.assumption.AssumptionModel;
import net.sf.anathema.character.fairfolk.assumption.AssumptionTemplate;
import net.sf.anathema.character.mutations.model.IMutation;

import net.sf.anathema.character.generic.character.IGenericCharacter;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.CharacterOptions;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterOptions;
import net.sf.anathema.character.library.quality.presenter.IQualitySelection;
import net.sf.anathema.character.mutations.model.MutationsAdditionalModel;
import net.sf.anathema.character.mutations.template.MutationsTemplate;
import net.sf.anathema.character.generic.traits.types.AttributeType;
import java.util.HashSet;
import java.util.Set;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static net.sf.anathema.character.reporting.pdf.rendering.page.IVoidStateFormatConstants.LINE_HEIGHT;
import static net.sf.anathema.character.reporting.pdf.rendering.page.IVoidStateFormatConstants.PADDING;

/** One box per named Assumption form, two per row. No page without forms. */
class AssumptionPageEncoder implements PageEncoder {

  private static final int ROWS = 4;
  private static final Pattern ESSENCE_COST = Pattern.compile("(\\d+)\\s*([mg])");

  private final Resources resources;
  private final PageConfiguration pageConfiguration;
  private final PdfBoxEncoder boxEncoder = new PdfBoxEncoder();

  AssumptionPageEncoder(Resources resources, PageSize pageSize) {
    this.resources = resources;
    this.pageConfiguration = PageConfiguration.ForPortrait(pageSize);
  }

  @Override
  public void encode(Sheet sheet, SheetGraphics graphics, ReportSession session) throws DocumentException {
    AssumptionModel model = (AssumptionModel) session.getCharacter().getAdditionalModel(AssumptionTemplate.ID);
    if (model == null || model.getForms().isEmpty() || !model.isTabVisible()) {
      return;
    }
    float height = (pageConfiguration.getContentHeight() - (ROWS - 1) * PADDING) / ROWS;
    int index = 0;
    for (AssumptionForm form : model.getForms()) {
      int place = index++ % (2 * ROWS);
      if (place == 0) {
        sheet.startPortraitPage(graphics, session);
      }
      float top = (place / 2) * (height + PADDING);
      Bounds bounds = pageConfiguration.getColumnRectangle(top, height, 1, PageConfiguration.Offset(0));
      // two boxes per row over the three columns of the page
      Bounds full = pageConfiguration.getColumnRectangle(top, height, 3, PageConfiguration.Offset(0));
      float width = (full.width - PADDING) / 2;
      bounds = new Bounds(full.x + (place % 2) * (width + PADDING), bounds.y, width, bounds.height);
      boxEncoder.encodeBox(session, graphics, box(model, form), bounds);
    }
  }

  private ContentEncoder box(final AssumptionModel model, final AssumptionForm form) {
    return new ContentEncoder() {
      @Override
      public void encode(SheetGraphics graphics, ReportSession session, Bounds bounds) throws DocumentException {
        encodeForm(graphics, session, model, form, bounds);
      }

      @Override
      public boolean hasContent(ReportSession session) {
        return true;
      }

      @Override
      public String getHeader(ReportSession session) {
        return form.toString();
      }
    };
  }

  private void encodeForm(SheetGraphics graphics, ReportSession session, AssumptionModel model, AssumptionForm form, Bounds bounds)
          throws DocumentException {
    Font font = graphics.createTableFont();
    Font bold = graphics.createTableFont();
    bold.setStyle(Font.BOLD);
    List<String> charms = new ArrayList<>();
    int motes = 0;
    int gossamer = 0;
    int willpower = 0;
    for (ICharm charm : model.getFormCharms()) {
      if (!form.charmIds.contains(charm.getId())) {
        continue;
      }
      String name = text(charm.getId());
      String[] effects = session.getCharacter().getLearnedEffects(charm);
      if (effects != null && effects.length > 0) {
        List<String> effectNames = new ArrayList<>();
        for (String effect : effects) {
          effectNames.add(text(charm.getId() + ".Subeffects." + effect));
        }
        name += " (" + String.join(", ", effectNames) + ")";
      }
      charms.add(name);
      if (charm.getTemporaryCost() != null && charm.getTemporaryCost().getEssenceCost() != null) {
        Matcher matcher = ESSENCE_COST.matcher(String.valueOf(charm.getTemporaryCost().getEssenceCost().getCost()));
        while (matcher.find()) {
          if ("m".equals(matcher.group(2))) {
            motes += Integer.parseInt(matcher.group(1));
          } else {
            gossamer += Integer.parseInt(matcher.group(1));
          }
        }
      }
      if (charm.getTemporaryCost() != null && charm.getTemporaryCost().getWillpowerCost() != null) {
        String cost = String.valueOf(charm.getTemporaryCost().getWillpowerCost().getCost());
        willpower += cost.matches("\\d+") ? Integer.parseInt(cost) : 0;
      }
    }
    List<String> mutations = new ArrayList<>();
    int points = 0;
    for (IMutation mutation : AssumptionModel.getMutations()) {
      if (form.mutationIds.contains(mutation.getId())) {
        mutations.add(resources.getString("Mutations.Mutation." + mutation.getId()));
        points += mutation.getCost();
      }
    }
    Phrase phrase = new Phrase("", font);
    add(phrase, "Charms", String.join(", ", charms), bold, font);
    add(phrase, "Cost", motes + "m, " + gossamer + "g, " + willpower + "wp", bold, font);
    add(phrase, "Mutations", mutations.isEmpty() ? "" : String.join(", ", mutations) + " [" + points + " pt]", bold, font);
    addEffects(phrase, session, form, bold, font);
    add(phrase, "Notes", form.notes, bold, font);
    float y = graphics.createSimpleColumn(bounds).withLeading(LINE_HEIGHT - 1).andTextPart(phrase).encode().getYLine();
    for (y -= LINE_HEIGHT; y > bounds.y; y -= LINE_HEIGHT) {
      graphics.createHorizontalLineByCoordinate(new Position(bounds.x, y), bounds.getMaxX()).encode();
    }
  }

  /** The form's mutations together with the permanent ones of the character. */
  private void addEffects(Phrase phrase, ReportSession session, AssumptionForm form, Font bold, Font font) {
    Set<String> ids = new HashSet<>(form.mutationIds);
    IGenericCharacter character = session.getCharacter();
    MutationsAdditionalModel permanent = (MutationsAdditionalModel) character.getAdditionalModel(MutationsTemplate.ID);
    ICharacterOptions options = CharacterOptions.of(character.getAdditionalModel(CharacterOptions.TEMPLATE_ID));
    if (permanent != null && options != null && options.isMutationsEnabled()) {
      for (IQualitySelection<IMutation> selection : permanent.getModel().getSelectedQualities()) {
        ids.add(selection.getQuality().getId());
      }
    }
    MutationEffects effects = new MutationEffects(value(character, AttributeType.Strength),
            value(character, AttributeType.Dexterity), value(character, AttributeType.Stamina),
            value(character, AttributeType.Appearance), ids);
    addIfAny(phrase, "Attributes", effects.attributes(), bold, font);
    addIfAny(phrase, "Health", effects.health(), bold, font);
    addIfAny(phrase, "Soak", effects.soak(), bold, font);
    addIfAny(phrase, "Movement", effects.movement(), bold, font);
    addIfAny(phrase, "Attacks", effects.attacks(), bold, font);
  }

  private int value(IGenericCharacter character, AttributeType type) {
    return character.getTraitCollection().getTrait(type).getCurrentValue();
  }

  private void addIfAny(Phrase phrase, String key, List<String> values, Font bold, Font font) {
    if (!values.isEmpty()) {
      add(phrase, key, String.join("; ", values), bold, font);
    }
  }

  private void add(Phrase phrase, String key, String value, Font bold, Font font) {
    phrase.add(new Chunk(text("FairFolk.Assumptions." + key) + ": ", bold));
    phrase.add(new Chunk(value + "\n", font));
  }

  private String text(String key) {
    return resources.getString(key);
  }
}
