package net.sf.anathema.character.fairfolk.reporting;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Font;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.pdf.PdfContentByte;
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
import net.sf.anathema.character.generic.magic.IDreamingForm;
import net.sf.anathema.character.generic.traits.types.GraceType;
import net.sf.anathema.character.equipment.IEquipmentAdditionalModelTemplate;
import net.sf.anathema.character.equipment.character.EquipmentObjectPresenter;
import net.sf.anathema.character.equipment.character.model.IEquipmentAdditionalModel;
import net.sf.anathema.character.generic.character.IGenericCharacter;
import net.sf.anathema.character.generic.equipment.weapon.IWeaponStats;
import net.sf.anathema.lib.resources.Resources;
import net.sf.anathema.lib.util.Identified;

import static net.sf.anathema.character.reporting.pdf.rendering.page.IVoidStateFormatConstants.LINE_HEIGHT;
import static net.sf.anathema.character.reporting.pdf.rendering.page.IVoidStateFormatConstants.PADDING;

/** The Wyld combat page: Wyld Arsenal, Wyld Panoply and Wyld Health, laid out like the combat boxes of the main sheet. */
public class WyldCombatPageEncoder implements PageEncoder {

  private static final int ROWS = ShapingGrace.values().length;
  private static final float GRACE_HEIGHT = 80;
  private static final float ARSENAL_HEIGHT = LINE_HEIGHT * (ROWS + 3) + 12;
  private static final float ACTIONS_HEIGHT = LINE_HEIGHT * 9 + 12;
  private static final float PANOPLY_HEIGHT = LINE_HEIGHT * (ROWS + 4) + 12;
  private static final float HEALTH_HEIGHT = LINE_HEIGHT * ROWS + 22;
  private static final int SQUARE = 6;
  private static final int SQUARE_GAP = 2;

  private final Resources resources;
  private final PageConfiguration pageConfiguration;
  private final PdfBoxEncoder boxEncoder = new PdfBoxEncoder();
  private IGenericCharacter currentCharacter;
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
    top += encodeBox(graphics, session, top, ACTIONS_HEIGHT, 3, 0, new Section("FairFolk.Wyld.Actions") {
      @Override
      void encode(SheetGraphics g, IWyldCombatModel m, Bounds b) {
        encodeActions(g, m, b);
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

  /** The Grace values on the left, then 10 weapon slots in two blocks of five: Grace, Weapon, Acc, Dmg, Def. */
  private void encodeArsenal(SheetGraphics graphics, IWyldCombatModel model, Bounds bounds) {
    float width = bounds.width;
    float[] blockStart = {0.135f, 0.57f};
    float blockWidth = 0.43f;
    // columns inside a block, as fractions of the block width
    float graceX = 0, nameX = 0.075f, accX = 0.415f, dmgX = 0.525f, defX = 0.64f, rngX = 0.725f, tagX = 0.80f;
    float y = bounds.getMaxY() - LINE_HEIGHT;
    put(graphics, text("FairFolk.Wyld.Weapon"), bounds.x, y, PdfContentByte.ALIGN_LEFT);
    put(graphics, text("FairFolk.Wyld.ShapingRoll"), bounds.x + width * 0.055f, y, PdfContentByte.ALIGN_LEFT);
    put(graphics, text("FairFolk.Wyld.Damage"), bounds.x + width * 0.095f, y, PdfContentByte.ALIGN_LEFT);
    for (float start : blockStart) {
      float x = bounds.x + width * start;
      float w = width * blockWidth;
      put(graphics, text("FairFolk.Wyld.GraceShort"), x + w * graceX, y, PdfContentByte.ALIGN_LEFT);
      put(graphics, text("FairFolk.Wyld.Weapon.Name"), x + w * nameX, y, PdfContentByte.ALIGN_LEFT);
      put(graphics, text("FairFolk.Wyld.Accuracy"), x + w * accX, y, PdfContentByte.ALIGN_LEFT);
      put(graphics, text("FairFolk.Wyld.WeaponDamage"), x + w * dmgX, y, PdfContentByte.ALIGN_LEFT);
      put(graphics, text("FairFolk.Wyld.WeaponDefence"), x + w * defX, y, PdfContentByte.ALIGN_LEFT);
      put(graphics, text("FairFolk.Wyld.Range"), x + w * rngX, y, PdfContentByte.ALIGN_LEFT);
      put(graphics, text("FairFolk.Wyld.Tags"), x + w * tagX, y, PdfContentByte.ALIGN_LEFT);
    }
    IWeaponStats[] weapons = getShapingWeapons();
    float top = y;
    for (ShapingGrace grace : ShapingGrace.values()) {
      y -= LINE_HEIGHT;
      boolean has = model.hasGrace(grace);
      put(graphics, text(grace.name()), bounds.x, y, PdfContentByte.ALIGN_LEFT);
      put(graphics, has ? "(" + model.getShapingRoll(grace) + ")" : "-", bounds.x + width * 0.055f, y, PdfContentByte.ALIGN_LEFT);
      put(graphics, has ? String.valueOf(model.getBaseDamage(grace)) : "-", bounds.x + width * 0.095f, y, PdfContentByte.ALIGN_LEFT);
    }
    int rows = ShapingGrace.values().length;
    for (int slot = 0; slot < WEAPON_SLOTS; slot++) {
      int block = slot / rows;
      float x = bounds.x + width * blockStart[block];
      float w = width * blockWidth;
      float rowY = top - LINE_HEIGHT * (slot % rows + 1);
      IWeaponStats weapon = slot < weapons.length ? weapons[slot] : null;
      if (weapon == null || graceOf(weapon) == null) {
        blank(graphics, x + w * graceX, rowY, w * 0.07f);
        blank(graphics, x + w * nameX, rowY, w * 0.32f);
        blank(graphics, x + w * accX, rowY, w * 0.09f);
        blank(graphics, x + w * dmgX, rowY, w * 0.09f);
        blank(graphics, x + w * defX, rowY, w * 0.07f);
        blank(graphics, x + w * rngX, rowY, w * 0.06f);
        blank(graphics, x + w * tagX, rowY, w * 0.19f);
        continue;
      }
      ShapingGrace grace = graceOf(weapon);
      put(graphics, grace == null ? "" : text("FairFolk.Wyld.Short." + grace.name()), x + w * graceX, rowY, PdfContentByte.ALIGN_LEFT);
      String name = weaponName(weapon);
      if (graphics.getBaseFont().getWidthPoint(name, graphics.createTextFont().getSize()) <= w * (accX - nameX - 0.01f)) {
        put(graphics, name, x + w * nameX, rowY, PdfContentByte.ALIGN_LEFT);
      } else {
        graphics.drawComment(name, new Position(x + w * nameX, rowY), PdfContentByte.ALIGN_LEFT);
      }
      put(graphics, signed(weapon.getAccuracy()) + " (" + (model.getShapingPool(grace) + weapon.getAccuracy()) + ")", x + w * accX, rowY, PdfContentByte.ALIGN_LEFT);
      boolean flat = hasTag(weapon, "FlatDamage");
      put(graphics, flat ? String.valueOf(weapon.getDamage()) : signed(weapon.getDamage()) + " (" + (model.getBaseDamage(grace) + weapon.getDamage()) + ")", x + w * dmgX, rowY, PdfContentByte.ALIGN_LEFT);
      put(graphics, weapon.getRange() == null ? "-" : String.valueOf(weapon.getRange()), x + w * rngX, rowY, PdfContentByte.ALIGN_LEFT);
      put(graphics, tagsOf(weapon), x + w * tagX, rowY, PdfContentByte.ALIGN_LEFT);
      int weaponDefence = weapon.getDefence() == null ? 0 : weapon.getDefence();
      put(graphics, weaponDefence == 0 ? "-" : signed(weaponDefence), x + w * defX, rowY, PdfContentByte.ALIGN_LEFT);
    }
    y = top - LINE_HEIGHT * (rows + 1);
    graphics.drawComment(text("FairFolk.Wyld.ArsenalNote"), new Position(bounds.x, y), PdfContentByte.ALIGN_LEFT);
  }

  private String weaponName(IWeaponStats weapon) {
    if (weapon.getName() == null) {
      return "";
    }
    String name = weapon.getName().getId();
    String key = EquipmentObjectPresenter.EQUIPMENT_NAME_PREFIX + name;
    String shown = resources.supportsKey(key) ? resources.getString(key) : name;
    // the Grace column already says which Grace the attack is for
    for (ShapingGrace grace : ShapingGrace.values()) {
      if (shown.endsWith(" - " + grace.name())) {
        return shown.substring(0, shown.length() - grace.name().length() - 3);
      }
    }
    return shown;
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

  private boolean hasTag(IWeaponStats weapon, String id) {
    for (Identified tag : weapon.getTags()) {
      if (tag.getId().equals(id)) {
        return true;
      }
    }
    return false;
  }

  /** Short tag names as on the normal weapon list, without the Grace tag. */
  private String tagsOf(IWeaponStats weapon) {
    StringBuilder tags = new StringBuilder();
    for (Identified tag : weapon.getTags()) {
      if (tag.getId().endsWith("Shaping")) {
        continue;
      }
      String key = "Weapons.Tags." + tag.getId() + ".Short";
      tags.append(tags.length() > 0 ? ", " : "").append(resources.supportsKey(key) ? resources.getString(key) : tag.getId());
    }
    return tags.toString();
  }

  private static String signed(int value) {
    return value >= 0 ? "+" + value : String.valueOf(value);
  }

  private ShapingGrace graceOf(IWeaponStats weapon) {
    for (Identified tag : weapon.getTags()) {
      for (ShapingGrace grace : ShapingGrace.values()) {
        if (tag.getId().equals(grace.name() + "Shaping")) {
          return grace;
        }
      }
    }
    return null;
  }

  private static final String[][] COMMON_ACTIONS = {
          {"Activate", "Varies", "Varies"}, {"AttuneGrace", "6", "-"}, {"JoinShapingBattle", "Special", "-"}, {"Journey", "3", "-"},
          {"ReadyShapingWeapon", "5", "-"}};

  /** Like the common actions of the main sheet: the basic shaping combat actions, and the actions that belong to one Grace. */
  private void encodeActions(SheetGraphics graphics, IWyldCombatModel model, Bounds bounds) {
    float width = bounds.width;
    float y = bounds.getMaxY() - LINE_HEIGHT;
    put(graphics, text("FairFolk.Wyld.Action"), bounds.x, y, PdfContentByte.ALIGN_LEFT);
    put(graphics, text("FairFolk.Wyld.Speed"), bounds.x + width * 0.24f, y, PdfContentByte.ALIGN_LEFT);
    put(graphics, text("FairFolk.Wyld.DefenceValue"), bounds.x + width * 0.31f, y, PdfContentByte.ALIGN_LEFT);
    float rightX = bounds.x + width * 0.42f;
    put(graphics, text("FairFolk.Wyld.GraceAction"), rightX, y, PdfContentByte.ALIGN_LEFT);
    put(graphics, text("FairFolk.Wyld.Grace"), rightX + width * 0.22f, y, PdfContentByte.ALIGN_LEFT);
    put(graphics, text("FairFolk.Wyld.Dice"), rightX + width * 0.30f, y, PdfContentByte.ALIGN_LEFT);
    float top = y;
    for (String[] action : COMMON_ACTIONS) {
      y -= LINE_HEIGHT;
      put(graphics, text("FairFolk.Wyld.Action." + action[0]), bounds.x, y, PdfContentByte.ALIGN_LEFT);
      put(graphics, action[1], bounds.x + width * 0.24f, y, PdfContentByte.ALIGN_LEFT);
      put(graphics, action[2], bounds.x + width * 0.31f, y, PdfContentByte.ALIGN_LEFT);
    }
    y = top;
    for (ShapingGrace grace : ShapingGrace.values()) {
      int pool = model.getEntanglementPool(grace);
      if (pool >= 0) {
        y -= LINE_HEIGHT;
        graceAction(graphics, rightX, width, y, "FairFolk.Wyld.Action.Entanglement", grace.name(), model.hasGrace(grace) ? "(" + pool + ")" : "-");
      }
    }
    y -= LINE_HEIGHT;
    graceAction(graphics, rightX, width, y, "FairFolk.Wyld.Action.Survey", "Ring", "(" + model.getSurveyPool() + ")");
    y -= LINE_HEIGHT;
    graceAction(graphics, rightX, width, y, "FairFolk.Wyld.Action.Hide", "Staff", "(" + model.getHidePool() + ")");
    y -= LINE_HEIGHT;
    graceAction(graphics, rightX, width, y, "FairFolk.Wyld.Action.Slide", "Ring", "(" + model.getSlidePool() + ")");
  }

  private void graceAction(SheetGraphics graphics, float x, float width, float y, String nameKey, String grace, String pool) {
    put(graphics, text(nameKey), x, y, PdfContentByte.ALIGN_LEFT);
    put(graphics, text(grace), x + width * 0.22f, y, PdfContentByte.ALIGN_LEFT);
    put(graphics, pool, x + width * 0.30f, y, PdfContentByte.ALIGN_LEFT);
  }

  /** The Dreaming form of every learned charm that has one; empty lines follow for charms to add by hand. */
  private void encodeDreaming(SheetGraphics graphics, ReportSession session, Bounds bounds) {
    float width = bounds.width;
    float[] columns = {0, 0.27f, 0.42f, 0.55f, 0.66f};
    String[] headers = {"FairFolk.Wyld.Charm", "FairFolk.Wyld.Cost", "FairFolk.Wyld.Type", "FairFolk.Wyld.Duration", "FairFolk.Wyld.Details"};
    float y = bounds.getMaxY() - LINE_HEIGHT;
    for (int i = 0; i < headers.length; i++) {
      put(graphics, text(headers[i]), bounds.x + width * columns[i], y, PdfContentByte.ALIGN_LEFT);
    }
    java.util.List<ICharm> charms = new java.util.ArrayList<>();
    for (ICharm charm : session.getCharacter().getLearnedCharms()) {
      if (charm.getDreamingForm() != null) {
        charms.add(charm);
      }
    }
    int index = 0;
    while (y - LINE_HEIGHT > bounds.getMinY()) {
      y -= LINE_HEIGHT;
      if (index < charms.size()) {
        ICharm charm = charms.get(index++);
        IDreamingForm form = charm.getDreamingForm();
        put(graphics, text(charm.getId()), bounds.x + width * columns[0], y, PdfContentByte.ALIGN_LEFT);
        put(graphics, form.getCost(), bounds.x + width * columns[1], y, PdfContentByte.ALIGN_LEFT);
        put(graphics, form.getType(), bounds.x + width * columns[2], y, PdfContentByte.ALIGN_LEFT);
        put(graphics, form.getDuration(), bounds.x + width * columns[3], y, PdfContentByte.ALIGN_LEFT);
        blank(graphics, bounds.x + width * columns[4], y, width * 0.34f);
      } else {
        blank(graphics, bounds.x + width * columns[0], y, width * 0.25f);
        for (int i = 1; i < 4; i++) {
          blank(graphics, bounds.x + width * columns[i], y, width * (columns[i + 1] - columns[i] - 0.02f));
        }
        blank(graphics, bounds.x + width * columns[4], y, width * 0.34f);
      }
    }
  }

  private void encodePanoply(SheetGraphics graphics, IWyldCombatModel model, Bounds bounds) {
    float width = bounds.width;
    int bestWeaponDefence = getBestWeaponDefence();
    float y = bounds.getMaxY() - LINE_HEIGHT;
    put(graphics, text("FairFolk.Wyld.Grace"), bounds.x, y, PdfContentByte.ALIGN_LEFT);
    put(graphics, text("FairFolk.Wyld.Soak"), bounds.x + width * 0.095f, y, PdfContentByte.ALIGN_LEFT);
    put(graphics, text("FairFolk.Wyld.DV"), bounds.x + width * 0.22f, y, PdfContentByte.ALIGN_LEFT);
    put(graphics, text("FairFolk.Wyld.Armour.Name"), bounds.x + width * 0.34f, y, PdfContentByte.ALIGN_LEFT);
    put(graphics, text("FairFolk.Wyld.ArmourSoak"), bounds.x + width * 0.82f, y, PdfContentByte.ALIGN_LEFT);
    for (ShapingGrace grace : ShapingGrace.values()) {
      y -= LINE_HEIGHT;
      boolean has = model.hasGrace(grace);
      put(graphics, text(grace.name()), bounds.x, y, PdfContentByte.ALIGN_LEFT);
      put(graphics, String.valueOf(model.getShapingSoak(grace)), bounds.x + width * 0.095f, y, PdfContentByte.ALIGN_LEFT);
      put(graphics, has ? "(" + model.getShapingDefence(grace) + ") / (" + model.getShapingDefence(grace, bestWeaponDefence) + ")" : "-", bounds.x + width * 0.22f, y, PdfContentByte.ALIGN_LEFT);
      blank(graphics, bounds.x + width * 0.34f, y, width * 0.44f);
      blank(graphics, bounds.x + width * 0.82f, y, width * 0.15f);
    }
    y -= LINE_HEIGHT;
    put(graphics, text("Heart"), bounds.x, y, PdfContentByte.ALIGN_LEFT);
    put(graphics, "-", bounds.x + width * 0.095f, y, PdfContentByte.ALIGN_LEFT);
    put(graphics, "(" + model.getHeartDefence() + ")", bounds.x + width * 0.22f, y, PdfContentByte.ALIGN_LEFT);
    y -= LINE_HEIGHT;
    graphics.drawComment(text("FairFolk.Wyld.PanoplyNote"), new Position(bounds.x, y), PdfContentByte.ALIGN_LEFT);
  }

  /** The six Graces like the Virtues: name, rating as dots (empty up to the maximum), and the channels as squares. */
  private void encodeGraces(SheetGraphics graphics, IWyldCombatModel model, Bounds bounds) {
    GraceType[] graces = {GraceType.Cup, GraceType.Ring, GraceType.Staff, GraceType.Sword, GraceType.Way, GraceType.Heart};
    PdfTraitEncoder traitEncoder = PdfTraitEncoder.createSmallTraitEncoder();
    int maximum = model.getDisplayMaximum();
    float cellWidth = bounds.width / 3;
    float padding = cellWidth / 8;
    for (int i = 0; i < graces.length; i++) {
      float x = bounds.x + (i % 3) * cellWidth + padding / 2;
      float width = cellWidth - padding;
      float y = (i < 3 ? bounds.getMaxY() : bounds.getCenterY()) - (LINE_HEIGHT - 3);
      int rating = model.getGraceRating(graces[i]);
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
