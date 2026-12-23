package net.sf.anathema.character.fairfolk.reporting;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Font;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfPTable;
import net.sf.anathema.character.reporting.pdf.rendering.graphics.TableCell;
import net.sf.anathema.character.reporting.pdf.rendering.graphics.TableList;
import net.sf.anathema.character.fairfolk.wyld.IWyldCombatModel;
import net.sf.anathema.character.fairfolk.wyld.ShapingGrace;
import net.sf.anathema.character.fairfolk.wyld.WyldCombatTemplate;
import net.sf.anathema.character.reporting.pdf.content.ReportSession;
import net.sf.anathema.character.reporting.pdf.layout.Sheet;
import net.sf.anathema.character.reporting.pdf.rendering.extent.Bounds;
import net.sf.anathema.character.reporting.pdf.rendering.extent.Position;
import net.sf.anathema.character.reporting.pdf.rendering.general.box.ContentEncoder;
import net.sf.anathema.character.reporting.pdf.rendering.general.box.PdfBoxEncoder;
import net.sf.anathema.character.reporting.pdf.rendering.general.traits.PdfTraitEncoder;
import net.sf.anathema.character.reporting.pdf.rendering.graphics.SheetGraphics;
import net.sf.anathema.character.reporting.pdf.rendering.page.PageConfiguration;
import net.sf.anathema.character.reporting.pdf.rendering.page.PageEncoder;
import net.sf.anathema.framework.reporting.pdf.PageSize;
import net.sf.anathema.character.generic.magic.ICharm;
import net.sf.anathema.character.generic.magic.IMagic;
import net.sf.anathema.character.reporting.pdf.util.MagicLearnUtilities;
import net.sf.anathema.character.generic.magic.IDreamingForm;
import net.sf.anathema.character.generic.traits.types.GraceType;
import net.sf.anathema.character.equipment.IEquipmentAdditionalModelTemplate;
import net.sf.anathema.character.equipment.character.EquipmentObjectPresenter;
import net.sf.anathema.character.equipment.character.model.IEquipmentAdditionalModel;
import net.sf.anathema.character.generic.character.IGenericCharacter;
import net.sf.anathema.character.generic.equipment.weapon.IArmourStats;
import net.sf.anathema.character.generic.equipment.weapon.IWeaponStats;
import net.sf.anathema.lib.resources.Resources;
import net.sf.anathema.lib.util.Identified;

import static net.sf.anathema.character.reporting.pdf.rendering.page.IVoidStateFormatConstants.LINE_HEIGHT;
import static net.sf.anathema.character.reporting.pdf.rendering.page.IVoidStateFormatConstants.PADDING;

/** The Wyld combat page: Wyld Arsenal, Wyld Panoply and Wyld Health, laid out like the combat boxes of the main sheet. */
public class WyldCombatPageEncoder implements PageEncoder {

  private static final int ROWS = ShapingGrace.values().length;
  private static final float GRACE_HEIGHT = 80;
  private static final float ARSENAL_HEIGHT = LINE_HEIGHT * (ROWS + 3) + 10;
  private static final float ACTIONS_HEIGHT = 108;
  private static final float PANOPLY_HEIGHT = LINE_HEIGHT * (ROWS + 4) + 12;
  private static final float HEALTH_HEIGHT = LINE_HEIGHT * ROWS + 22;
  private static final int SQUARE = 6;
  private static final int SQUARE_GAP = 2;

  private final Resources resources;
  private final PageConfiguration pageConfiguration;
  private final PdfBoxEncoder boxEncoder = new PdfBoxEncoder();
  private IGenericCharacter currentCharacter;
  private ReportSession currentSession;
  private static final int WEAPON_SLOTS = 10;

  public WyldCombatPageEncoder(Resources resources, PageSize pageSize) {
    this.resources = resources;
    this.pageConfiguration = PageConfiguration.ForPortrait(pageSize);
  }

  @Override
  public void encode(Sheet sheet, SheetGraphics graphics, ReportSession session) throws DocumentException {
    sheet.startPortraitPage(graphics, session);
    float top = 0;
    // left (two columns): Grace and Panoply; right (one column): Health as tall as both; below, the Arsenal over the full width
    float leftHeight = GRACE_HEIGHT + PADDING + PANOPLY_HEIGHT;
    encodeBox(graphics, session, 0, leftHeight, 1, 2, new Section("FairFolk.Wyld.Health") {
      @Override
      void encode(SheetGraphics g, IWyldCombatModel m, Bounds b) {
        encodeHealth(g, m, b);
      }
    });
    top += encodeBox(graphics, session, top, GRACE_HEIGHT, 2, 0, new Section("FairFolk.Wyld.Graces") {
      @Override
      void encode(SheetGraphics g, IWyldCombatModel m, Bounds b) {
        encodeGraces(g, m, b);
      }
    }) + PADDING;
    top += encodeBox(graphics, session, top, PANOPLY_HEIGHT, 2, 0, new Section("FairFolk.Wyld.Panoply") {
      @Override
      void encode(SheetGraphics g, IWyldCombatModel m, Bounds b) {
        encodePanoply(g, m, b);
      }
    }) + PADDING;
    top += encodeBox(graphics, session, top, ARSENAL_HEIGHT, 3, 0, new Section("FairFolk.Wyld.Arsenal") {
      @Override
      void encode(SheetGraphics g, IWyldCombatModel m, Bounds b) {
        encodeArsenal(g, m, b);
      }
    }) + PADDING;
    encodeBox(graphics, session, top, ACTIONS_HEIGHT, 1, 2, new Section("Sheet.Header.GenericCharms") {
      @Override
      void encode(SheetGraphics g, IWyldCombatModel m, Bounds b) {
        encodeGenericCharms(g, b);
      }
    });
    top += encodeBox(graphics, session, top, ACTIONS_HEIGHT, 2, 0, new Section("FairFolk.Wyld.Combat") {
      @Override
      void encode(SheetGraphics g, IWyldCombatModel m, Bounds b) {
        encodeCombat(g, m, b);
      }
    }) + PADDING;
    // the rest of the page: the Dreaming forms of the learned charms
    float remaining = pageConfiguration.getContentHeight() - top;
    boxEncoder.encodeBox(session, graphics, new ContentEncoder() {
      @Override
      public void encode(SheetGraphics g, ReportSession s, Bounds b) throws DocumentException {
        encodeDreaming(g, s, b);
      }

      @Override
      public boolean hasContent(ReportSession s) {
        return true;
      }

      @Override
      public String getHeader(ReportSession s) {
        return text("FairFolk.Wyld.Dreaming");
      }
    }, pageConfiguration.getColumnRectangle(top, remaining, 3, PageConfiguration.Offset(0)));
  }

  private float encodeBox(SheetGraphics graphics, ReportSession session, float top, float height, int columns, int offset, Section section) throws DocumentException {
    Bounds bounds = pageConfiguration.getColumnRectangle(top, height, columns, PageConfiguration.Offset(offset));
    boxEncoder.encodeBox(session, graphics, section, bounds);
    return height;
  }

  private abstract class Section implements ContentEncoder {
    private final String headerKey;

    Section(String headerKey) {
      this.headerKey = headerKey;
    }

    abstract void encode(SheetGraphics graphics, IWyldCombatModel model, Bounds bounds);

    @Override
    public void encode(SheetGraphics graphics, ReportSession session, Bounds bounds) throws DocumentException {
      currentCharacter = session.getCharacter();
      currentSession = session;
      encode(graphics, (IWyldCombatModel) session.getCharacter().getAdditionalModel(WyldCombatTemplate.ID), bounds);
    }

    @Override
    public boolean hasContent(ReportSession session) {
      return true;
    }

    @Override
    public String getHeader(ReportSession session) {
      return resources.getString(headerKey);
    }
  }

  private String text(String key) {
    return resources.getString(key);
  }

  private void put(SheetGraphics graphics, String text, float x, float y, int alignment) {
    graphics.drawText(text, new Position(x, y), alignment);
  }

  private void blank(SheetGraphics graphics, float x, float y, float width) {
    graphics.drawMissingTextLine(new Position(x, y), width);
  }

  /** A Grace summary table on the left and two weapon tables of five slots each, built like the normal weapon list. */
  private void encodeArsenal(SheetGraphics graphics, IWyldCombatModel model, Bounds bounds) {
    IWeaponStats[] weapons = getShapingWeapons();
    int rows = ShapingGrace.values().length;
    float width = bounds.width;
    float gap = width * 0.015f;
    float tableWidth = (width - gap) / 2;
    float height = bounds.height - LINE_HEIGHT;
    try {
      for (int block = 0; block < 2; block++) {
        IWeaponStats[] slice = new IWeaponStats[0];
        if (weapons.length > block * rows) {
          slice = java.util.Arrays.copyOfRange(weapons, block * rows, Math.min(weapons.length, (block + 1) * rows));
        }
        float x = bounds.x + block * (tableWidth + gap);
        WyldArsenalTables.weapons(resources, model, slice, rows).encodeTable(graphics, currentSession,
                new Bounds(x, bounds.getMinY() + LINE_HEIGHT, tableWidth, height));
      }
    } catch (DocumentException e) {
      throw new IllegalStateException(e);
    }
    graphics.drawComment(text("FairFolk.Wyld.ArsenalNote"), new Position(bounds.x, bounds.getMinY() + 2), PdfContentByte.ALIGN_LEFT);
  }

  /** A wielded shaping weapon adds its Defense to all four non-Heart DVs; the best one is assumed. */
  private int getBestWeaponDefence() {
    int best = 0;
    for (IWeaponStats weapon : getShapingWeapons()) {
      if (weapon.getDefence() != null) {
        best = Math.max(best, weapon.getDefence());
      }
    }
    return best;
  }

  private IWeaponStats[] getShapingWeapons() {
    IEquipmentAdditionalModel equipment = (IEquipmentAdditionalModel) currentCharacter.getAdditionalModel(IEquipmentAdditionalModelTemplate.ID);
    return equipment == null ? new IWeaponStats[0] : equipment.getPrintModel().getPrintShapingWeapons(resources);
  }

  private static final String[][] COMMON_ACTIONS = {
          {"ShapingAttack", "Varies", "-1"}, {"AttuneGrace", "6", "None"}, {"ReadyShapingWeapon", "5", "None"}, {"Journey", "3", "None"},
          {"Aim", "3", "-1"}, {"Guard", "3", "None"}, {"Miscellaneous", "5", "Varies"}, {"Inactive", "5", "Special"}};
  private static final String[] ATTACK_EVENTS = {"DeclareAttack", "DeclareDefence", "AttackRoll", "AttackReroll", "SubtractPenalties", "DefenceReroll",
          "CalculateRawDamage", "ApplySoak", "RollDamage", "ApplyDamage"};
  private static final float EVENT_STEP = 9.5f;
  private static final float ACTION_STEP = 7.5f;
  private static final float BOTTOM_GAP = 4;

  /** Like the combat box of the main sheet: Join Shaping Battle, the order of shaping attack events and the common shaping actions (with those of one Grace). */
  private void encodeCombat(SheetGraphics graphics, IWyldCombatModel model, Bounds bounds) {
    float width = bounds.width;
    float y = bounds.getMaxY() - LINE_HEIGHT;
    put(graphics, text("FairFolk.Wyld.Action.JoinShapingBattle"), bounds.x, y, PdfContentByte.ALIGN_LEFT);
    float labelWidth = graphics.getTextMetrics().getDefaultTextWidth(text("FairFolk.Wyld.Action.JoinShapingBattle"));
    Bounds valueBox = new Bounds(bounds.x + labelWidth + 6, y - 2, 18, LINE_HEIGHT - 1);
    graphics.createBox(valueBox).outlineTotalType();
    put(graphics, String.valueOf(model.getJoinShapingBattle()), valueBox.getCenterX(), y, PdfContentByte.ALIGN_CENTER);
    float boxTop = y - 5;
    Bounds tableBounds = new Bounds(bounds.x, bounds.y + BOTTOM_GAP, width, boxTop - bounds.y - BOTTOM_GAP);
    PdfPTable table = new PdfPTable(new float[]{1f, 0.05f, 1.9f});
    table.setWidthPercentage(100);
    table.addCell(new TableCell(createEventList(graphics), Rectangle.BOX));
    table.addCell(new TableCell(new Phrase(" ", graphics.createTextFont()), Rectangle.NO_BORDER));
    TableCell commonActions = new TableCell(createCommonActions(graphics, model), Rectangle.BOX);
    commonActions.setPaddingLeft(5);
    table.addCell(commonActions);
    graphics.createSimpleColumn(tableBounds).withElement(table).encode();
  }

  /** Built like the Order of Attack Events of the main sheet. */
  private PdfPTable createEventList(SheetGraphics graphics) {
    TableList list = new TableList(graphics.createCommentFont());
    list.addHeader(new Chunk(text("FairFolk.Wyld.OrderOfEvents"), graphics.createTextFont()), true);
    list.addHeader(new Chunk("\n", graphics.createCommentFont()), false);
    for (String event : ATTACK_EVENTS) {
      list.addItem(text("FairFolk.Wyld.Event." + event));
    }
    list.addCell(new TableCell(new Phrase(" ", graphics.createCommentFont()), Rectangle.NO_BORDER));
    list.addCell(new TableCell(new Phrase(" ", graphics.createCommentFont()), Rectangle.NO_BORDER));
    return list.getTable();
  }

  /** Built like the Common Actions of the main sheet, with the actions of one Grace next to it. */
  private PdfPTable createCommonActions(SheetGraphics graphics, IWyldCombatModel model) {
    PdfPTable table = new PdfPTable(new float[]{5f, 1.5f, 1.5f, 1f, 5f, 1.5f, 1.5f});
    table.setWidthPercentage(100);
    TableCell header = actionCell(new Phrase(text("FairFolk.Wyld.CommonActions"), graphics.createTextFont()));
    header.setColspan(7);
    table.addCell(header);
    String[] titles = {text("FairFolk.Wyld.Action"), text("FairFolk.Wyld.Speed"), text("FairFolk.Wyld.DefenceValue"), " ",
            text("FairFolk.Wyld.GraceAction"), text("FairFolk.Wyld.Grace"), text("FairFolk.Wyld.Dice")};
    java.util.List<String[]> rows = new java.util.ArrayList<>();
    rows.add(titles);
    rows.add(new String[]{" ", " ", " ", " ", " ", " ", " "});
    java.util.List<String[]> graceRows = new java.util.ArrayList<>();
    for (ShapingGrace grace : ShapingGrace.values()) {
      int pool = model.getEntanglementPool(grace);
      if (pool >= 0) {
        graceRows.add(new String[]{text("FairFolk.Wyld.Action.Entanglement"), text(grace.name()), model.hasGrace(grace) ? "(" + pool + ")" : "-"});
      }
    }
    graceRows.add(new String[]{text("FairFolk.Wyld.Action.Survey"), text("Ring"), "(" + model.getSurveyPool() + ")"});
    graceRows.add(new String[]{text("FairFolk.Wyld.Action.Hide"), text("Staff"), "(" + model.getHidePool() + ")"});
    graceRows.add(new String[]{text("FairFolk.Wyld.Action.Slide"), text("Ring"), "(" + model.getSlidePool() + ")"});
    int count = Math.max(COMMON_ACTIONS.length, graceRows.size());
    for (int index = 0; index < count; index++) {
      String[] common = index < COMMON_ACTIONS.length ? COMMON_ACTIONS[index] : new String[]{null, " ", " "};
      String[] grace = index < graceRows.size() ? graceRows.get(index) : new String[]{" ", " ", " "};
      rows.add(new String[]{common[0] == null ? " " : text("FairFolk.Wyld.Action." + common[0]), common[1], common[2], " ", grace[0], grace[1], grace[2]});
    }
    for (String[] row : rows) {
      for (String cell : row) {
        table.addCell(actionCell(new Phrase(cell, graphics.createCommentFont())));
      }
    }
    return table;
  }

  private TableCell actionCell(Phrase phrase) {
    TableCell cell = new TableCell(phrase, Rectangle.NO_BORDER);
    cell.setPadding(0);
    return cell;
  }

  private void box(SheetGraphics graphics, float x, float y, float width, float height) {
    PdfContentByte content = graphics.getDirectContent();
    content.setLineWidth(0.75f);
    content.setColorStroke(BaseColor.BLACK);
    content.rectangle(x, y, width, height);
    content.stroke();
  }

  private static final GraceType[] EXCELLENCY_GRACES = {GraceType.Cup, GraceType.Ring, GraceType.Staff, GraceType.Sword, GraceType.Way, GraceType.Heart};
  private static final String[] EXCELLENCIES = {"First", "Second", "Third"};

  /** Like the generic charms of the main sheet: one row per Excellency, one column per Grace, a dot if the charm is learned. */
  private void encodeGenericCharms(SheetGraphics graphics, Bounds bounds) {
    java.util.List<IMagic> learned = currentCharacter.getAllLearnedMagic();
    float labelWidth = bounds.width * 0.32f;
    float columnWidth = (bounds.width - labelWidth) / EXCELLENCY_GRACES.length;
    float y = bounds.getMaxY() - LINE_HEIGHT;
    for (int i = 0; i < EXCELLENCY_GRACES.length; i++) {
      put(graphics, text(EXCELLENCY_GRACES[i].getId()), bounds.x + labelWidth + columnWidth * (i + 0.5f), y, PdfContentByte.ALIGN_CENTER);
    }
    PdfContentByte content = graphics.getDirectContent();
    float radius = 2.6f;
    for (String excellency : EXCELLENCIES) {
      y -= LINE_HEIGHT;
      put(graphics, text("FairFolk.Wyld.Excellency." + excellency), bounds.x, y, PdfContentByte.ALIGN_LEFT);
      for (int i = 0; i < EXCELLENCY_GRACES.length; i++) {
        String charmId = "FairFolk.Excellency" + EXCELLENCY_GRACES[i].getId() + excellency;
        boolean isLearned = MagicLearnUtilities.isCharmLearned(learned, charmId);
        float x = bounds.x + labelWidth + columnWidth * (i + 0.5f);
        content.setLineWidth(0.75f);
        content.setColorStroke(BaseColor.BLACK);
        content.setColorFill(isLearned ? BaseColor.BLACK : BaseColor.WHITE);
        content.circle(x, y + 2.5f, radius);
        content.fillStroke();
      }
    }
    content.setColorFill(BaseColor.BLACK);
    content.setColorStroke(BaseColor.BLACK);
  }

  private void graceAction(SheetGraphics graphics, float x, float width, float y, String nameKey, String grace, String pool) {
    graphics.drawComment(text(nameKey), new Position(x, y), PdfContentByte.ALIGN_LEFT);
    graphics.drawComment(text(grace), new Position(x + width * 0.30f, y), PdfContentByte.ALIGN_LEFT);
    graphics.drawComment(pool, new Position(x + width * 0.42f, y), PdfContentByte.ALIGN_LEFT);
  }

  /** The Dreaming form of every learned charm that has one, as a table like the normal charm list; empty lines follow for charms to add by hand. */
  private void encodeDreaming(SheetGraphics graphics, ReportSession session, Bounds bounds) {
    try {
      new DreamingTableEncoder(resources).encodeTable(graphics, session, bounds);
    } catch (DocumentException e) {
      throw new IllegalStateException(e);
    }
  }

  private void encodePanoply(SheetGraphics graphics, IWyldCombatModel model, Bounds bounds) {
    IArmourStats[] armours = getShapingArmours();
    // the best worn armour counts: its soak adds to Willpower for soak, its mobility penalty subtracts from the Heart DV
    IArmourStats best = null;
    for (IArmourStats armour : armours) {
      if (best == null || WyldArsenalTables.soakOf(armour) > WyldArsenalTables.soakOf(best)) {
        best = armour;
      }
    }
    int soak = best == null ? 0 : WyldArsenalTables.soakOf(best);
    int mobility = best == null || best.getMobilityPenalty() == null ? 0 : best.getMobilityPenalty();
    float width = bounds.width;
    float gap = width * 0.03f;
    float left = width * 0.38f;
    float height = bounds.height - 2 * LINE_HEIGHT;
    try {
      WyldArsenalTables.panoplySummary(resources, model, soak, mobility, getBestWeaponDefence()).encodeTable(graphics, currentSession,
              new Bounds(bounds.x, bounds.getMinY() + 2 * LINE_HEIGHT, left, height));
      IArmourStats[] shown = armours.length > 3 ? java.util.Arrays.copyOf(armours, 3) : armours;
      WyldArsenalTables.armours(resources, shown, 3).encodeTable(graphics, currentSession,
              new Bounds(bounds.x + left + gap, bounds.getMinY() + 2 * LINE_HEIGHT, width - left - gap, height));
    } catch (DocumentException e) {
      throw new IllegalStateException(e);
    }
    graphics.drawComment(text("FairFolk.Wyld.PanoplyNote"), new Position(bounds.x, bounds.getMinY() + 9), PdfContentByte.ALIGN_LEFT);
    graphics.drawComment(text("FairFolk.Wyld.PanoplyNote2"), new Position(bounds.x, bounds.getMinY() + 2), PdfContentByte.ALIGN_LEFT);
  }

  private IArmourStats[] getShapingArmours() {
    IEquipmentAdditionalModel equipment = (IEquipmentAdditionalModel) currentCharacter.getAdditionalModel(IEquipmentAdditionalModelTemplate.ID);
    return equipment == null ? new IArmourStats[0] : equipment.getPrintModel().getPrintShapingArmours();
  }

  /** The six Graces like the Virtues: name, rating as dots (empty up to the maximum), and the channels as squares. */
  private void encodeGraces(SheetGraphics graphics, IWyldCombatModel model, Bounds bounds) {
    GraceType[] graces = {GraceType.Cup, GraceType.Heart, GraceType.Ring, GraceType.Staff, GraceType.Way, GraceType.Sword};
    PdfTraitEncoder traitEncoder = PdfTraitEncoder.createSmallTraitEncoder();
    float cellWidth = bounds.width / 3;
    float padding = cellWidth / 8;
    for (int i = 0; i < graces.length; i++) {
      float x = bounds.x + (i % 3) * cellWidth + padding / 2;
      float width = cellWidth - padding;
      float y = (i < 3 ? bounds.getMaxY() : bounds.getCenterY()) - (LINE_HEIGHT - 3);
      int rating = model.getGraceRating(graces[i]);
      int maximum = model.getDisplayMaximum(graces[i]);
      graphics.drawText(text(graces[i].getId()), new Position(x + width / 2, y), PdfContentByte.ALIGN_CENTER);
      y -= traitEncoder.getTraitHeight() - 1;
      traitEncoder.encodeDotsCenteredAndUngrouped(graphics, new Position(x, y), width, rating, maximum);
      y -= traitEncoder.getTraitHeight() - 1;
      // same spacing as PdfTraitEncoder uses for the dots, so each square sits under its dot like in the Virtues
      float dotSpacing = (width - maximum * SQUARE) / (maximum + 1);
      float neededWidth = maximum * SQUARE + (maximum - 1) * dotSpacing;
      drawSquares(graphics, x + (width - neededWidth) / 2, y, rating, maximum, 0.8f, SQUARE + dotSpacing);
    }
  }

  /** Squares to tick off: the first {@code open} are drawn black, the rest up to {@code total} get a light grey outline (not yet gained). */
  private void drawSquares(SheetGraphics graphics, float x, float y, int open, int total, float lineWidth, float step) {
    PdfContentByte content = graphics.getDirectContent();
    content.setLineWidth(lineWidth);
    for (int i = 0; i < total; i++) {
      // like the health levels of the main sheet: not yet gained is a light grey outline, nothing filled
      content.setColorStroke(i < open ? BaseColor.BLACK : BaseColor.LIGHT_GRAY);
      content.rectangle(x + i * step, y, SQUARE, SQUARE);
      content.stroke();
    }
    content.setColorStroke(BaseColor.BLACK);
    content.setColorFill(BaseColor.BLACK);
  }

  /** One health track per Grace: the name, then the squares below it, wrapped if the box is too narrow. */
  private void encodeHealth(SheetGraphics graphics, IWyldCombatModel model, Bounds bounds) {
    float step = SQUARE + SQUARE_GAP;
    int perRow = Math.max(1, (int) ((bounds.width + SQUARE_GAP) / step));
    float y = bounds.getMaxY() - LINE_HEIGHT;
    for (ShapingGrace grace : ShapingGrace.values()) {
      int levels = Math.max(1, model.getHealthLevels(grace));
      int maximum = model.getHealthMaximum(grace);
      put(graphics, text(grace.name()) + " (" + text(grace.getVirtue() != null ? grace.getVirtue().getId() : "Willpower") + ")", bounds.x, y, PdfContentByte.ALIGN_LEFT);
      y -= LINE_HEIGHT - 1;
      if (!model.hasGrace(grace)) {
        //no Grace, no track: the Soak of the Panoply decides
        put(graphics, text("FairFolk.Wyld.Track.None"), bounds.x, y, PdfContentByte.ALIGN_LEFT);
        y -= LINE_HEIGHT + 3;
        continue;
      }
      for (int start = 0; start < maximum; start += perRow) {
        drawSquares(graphics, bounds.x, y, Math.max(0, levels - start), Math.min(perRow, maximum - start), 1f, step);
        y -= SQUARE + SQUARE_GAP + 1;
      }
      y -= 3;
    }
    encodeEmptyTrackNotes(graphics, new Bounds(bounds.x, bounds.getMinY(), bounds.width, y - bounds.getMinY()));
  }

  /** What an attacker gains once a track is full of shaping damage (Graceful Wicked Masques, ch. 5, and the Errata for the Way). */
  private void encodeEmptyTrackNotes(SheetGraphics graphics, Bounds bounds) {
    Font bold = graphics.createCommentFont();
    bold.setStyle(Font.BOLD);
    Phrase phrase = new Phrase("", graphics.createCommentFont());
    phrase.add(new Chunk(text("FairFolk.Wyld.Track.Header") + "\n", bold));
    for (String grace : new String[]{"Cup", "Ring", "Staff", "Sword", "Way"}) {
      phrase.add(new Chunk(text("FairFolk.Wyld.Track." + grace + ".Name") + ": ", bold));
      phrase.add(new Chunk(text("FairFolk.Wyld.Track." + grace) + "\n", graphics.createCommentFont()));
    }
    graphics.createSimpleColumn(bounds).withLeading(6.5f).andTextPart(phrase).encode();
  }
}
