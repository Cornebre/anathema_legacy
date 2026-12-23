package net.sf.anathema.character.fairfolk.reporting;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import net.sf.anathema.character.equipment.character.EquipmentObjectPresenter;
import net.sf.anathema.character.fairfolk.wyld.IWyldCombatModel;
import net.sf.anathema.character.fairfolk.wyld.ShapingGrace;
import net.sf.anathema.character.generic.equipment.weapon.IArmourStats;
import net.sf.anathema.character.generic.equipment.weapon.IWeaponStats;
import net.sf.anathema.character.generic.util.IStats;
import net.sf.anathema.character.reporting.pdf.content.ReportSession;
import net.sf.anathema.character.reporting.pdf.content.stats.AbstractValueStatsGroup;
import net.sf.anathema.character.reporting.pdf.content.stats.IStatsGroup;
import net.sf.anathema.character.reporting.pdf.rendering.general.stats.AbstractFixedLineStatsTableEncoder;
import net.sf.anathema.character.reporting.pdf.rendering.general.table.TableEncodingUtilities;
import net.sf.anathema.lib.resources.Resources;
import net.sf.anathema.lib.util.Identified;
import net.sf.anathema.lib.util.Identifier;

/** The Wyld Arsenal built from the same table parts as the normal weapon list (stats groups, boxed value cells). */
class WyldArsenalTables {
  private static final String HEADER = "FairFolk.Wyld.Header.";
  private static final String MAXIMUM_ATTRIBUTE_TAG = "MaximumAttribute";

  /** One line of the Grace summary table. */
  static class GraceRow implements IStats {
    final ShapingGrace grace; // null for the Heart

    GraceRow(ShapingGrace grace) {
      this.grace = grace;
    }

    @Override
    public Identified getName() {
      return new Identifier(grace == null ? "Heart" : grace.name());
    }
  }

  static class Table<T extends IStats> extends AbstractFixedLineStatsTableEncoder<T> {
    private final IStatsGroup<T>[] groups;
    private final T[] stats;
    private final int lines;

    Table(IStatsGroup<T>[] groups, T[] stats, int lines) {
      this.groups = groups;
      this.stats = stats;
      this.lines = lines;
    }

    @Override
    protected int getLineCount(ReportSession session) {
      return lines;
    }

    @Override
    protected T[] getPrintStats(ReportSession session) {
      return stats;
    }

    @Override
    protected IStatsGroup<T>[] createStatsGroups(ReportSession session) {
      return groups;
    }
  }

  /** A group with an own header text; cells are filled by the subclass. */
  abstract static class Group<T extends IStats> extends AbstractValueStatsGroup<T> {
    private final int columns;
    private final Float[] weights;

    Group(Resources resources, String headerKey, int columns, Float... weights) {
      super(resources, headerKey);
      this.columns = columns;
      this.weights = weights.length == 0 ? null : weights;
    }

    @Override
    protected String getHeaderResourceBase() {
      return HEADER;
    }

    @Override
    public int getColumnCount() {
      return columns;
    }

    @Override
    public Float[] getColumnWeights() {
      return weights != null ? weights : super.getColumnWeights();
    }

    /** Like the standard sheet's names: underlined while empty, plain text once filled. */
    PdfPCell textCell(Font font, String text) {
      boolean empty = text == null || text.trim().isEmpty();
      return TableEncodingUtilities.createContentCellTable(BaseColor.BLACK, empty ? " " : text, font, 0.5f,
              empty ? Rectangle.BOTTOM : Rectangle.NO_BORDER, Element.ALIGN_LEFT);
    }

    /** Tags keep their line, as in the standard weapon list. */
    PdfPCell tagsCell(Font font, String text) {
      return TableEncodingUtilities.createContentCellTable(BaseColor.BLACK, text, font, 0.5f, Rectangle.BOTTOM, Element.ALIGN_LEFT);
    }

    PdfPCell valueCell(Font font, Integer value) {
      return createEquipmentValueCell(font, value);
    }

    PdfPCell finalCell(Font font, String text) {
      return createFinalValueCell(font, text);
    }

    PdfPCell centeredCell(Font font, String text) {
      return createFinalValueCell(font, text, Element.ALIGN_CENTER);
    }

    PdfPCell emptyValue(Font font) {
      return createEmptyValueCell(font);
    }

    PdfPCell emptyFinal(Font font) {
      return createFinalValueCell(font);
    }
  }

  static ShapingGrace graceOf(IWeaponStats weapon) {
    for (Identified tag : weapon.getTags()) {
      for (ShapingGrace grace : ShapingGrace.values()) {
        if (tag.getId().equals(grace.name() + "Shaping")) {
          return grace;
        }
      }
    }
    return null;
  }

  /** Ranged shaping weapons count the damage Attribute only up to a maximum (Graceful Wicked Masques p. 129-130). */
  private static int baseDamage(IWyldCombatModel model, ShapingGrace grace, IWeaponStats weapon) {
    int damage = model.getBaseDamage(grace);
    for (Identified tag : weapon.getTags()) {
      if (tag.getId().startsWith(MAXIMUM_ATTRIBUTE_TAG)) {
        damage = Math.min(damage, Integer.parseInt(tag.getId().substring(MAXIMUM_ATTRIBUTE_TAG.length())));
      }
    }
    return damage;
  }

  static boolean hasTag(IWeaponStats weapon, String id) {
    for (Identified tag : weapon.getTags()) {
      if (tag.getId().equals(id)) {
        return true;
      }
    }
    return false;
  }

  @SuppressWarnings("unchecked")
  static Table<IWeaponStats> weapons(final Resources resources, final IWyldCombatModel model, IWeaponStats[] slice, int lines) {
    IStatsGroup<IWeaponStats>[] groups = new IStatsGroup[]{
            new Group<IWeaponStats>(resources, "Grace", 1, 0.95f) {
              @Override
              public void addContent(PdfPTable table, Font font, IWeaponStats weapon) {
                ShapingGrace grace = weapon == null ? null : graceOf(weapon);
                table.addCell(textCell(font, grace == null ? " " : resources.getString("FairFolk.Wyld.Short." + grace.name())));
              }
            },
            new Group<IWeaponStats>(resources, "Weapon", 1, 3.6f) {
              @Override
              public void addContent(PdfPTable table, Font font, IWeaponStats weapon) {
                table.addCell(textCell(font, weapon == null ? " " : weaponName(resources, weapon)));
              }
            },
            new Group<IWeaponStats>(resources, "Speed", 1, 0.7f) {
              @Override
              public void addContent(PdfPTable table, Font font, IWeaponStats weapon) {
                table.addCell(weapon == null || graceOf(weapon) == null ? emptyFinal(font) : finalCell(font, String.valueOf(weapon.getSpeed())));
              }
            },
            new Group<IWeaponStats>(resources, "Accuracy", 2, 0.8f, 1f) {
              @Override
              public void addContent(PdfPTable table, Font font, IWeaponStats weapon) {
                ShapingGrace grace = weapon == null ? null : graceOf(weapon);
                if (grace == null) {
                  table.addCell(emptyValue(font));
                  table.addCell(emptyFinal(font));
                } else {
                  table.addCell(valueCell(font, weapon.getAccuracy()));
                  table.addCell(finalCell(font, String.valueOf(model.getShapingPool(grace) + weapon.getAccuracy())));
                }
              }
            },
            new Group<IWeaponStats>(resources, "Damage", 2, 1.2f, 1f) {
              @Override
              public void addContent(PdfPTable table, Font font, IWeaponStats weapon) {
                ShapingGrace grace = weapon == null ? null : graceOf(weapon);
                if (grace == null) {
                  table.addCell(emptyValue(font));
                  table.addCell(emptyFinal(font));
                } else if (hasTag(weapon, "FlatDamage")) {
                  table.addCell(valueCell(font, null));
                  table.addCell(finalCell(font, String.valueOf(weapon.getDamage())));
                } else {
                  table.addCell(valueCell(font, weapon.getDamage()));
                  table.addCell(finalCell(font, String.valueOf(baseDamage(model, grace, weapon) + weapon.getDamage())));
                }
              }
            },
            new Group<IWeaponStats>(resources, "Defence", 1, 0.9f) {
              @Override
              public void addContent(PdfPTable table, Font font, IWeaponStats weapon) {
                if (weapon == null || graceOf(weapon) == null) {
                  table.addCell(emptyValue(font));
                } else {
                  table.addCell(valueCell(font, weapon.getDefence()));
                }
              }
            },
            new Group<IWeaponStats>(resources, "Rate", 1, 0.9f) {
              @Override
              public void addContent(PdfPTable table, Font font, IWeaponStats weapon) {
                table.addCell(weapon == null || graceOf(weapon) == null ? emptyFinal(font) : finalCell(font, weapon.getRate() == null ? null : String.valueOf(weapon.getRate())));
              }
            },
            new Group<IWeaponStats>(resources, "Range", 1, 0.9f) {
              @Override
              public void addContent(PdfPTable table, Font font, IWeaponStats weapon) {
                table.addCell(weapon == null ? emptyFinal(font) : finalCell(font, weapon.getRange() == null ? null : String.valueOf(weapon.getRange())));
              }
            },
            new Group<IWeaponStats>(resources, "Tags", 1, 1.3f) {
              @Override
              public void addContent(PdfPTable table, Font font, IWeaponStats weapon) {
                table.addCell(tagsCell(font, weapon == null ? " " : tags(resources, weapon)));
              }
            }};
    return new Table<>(groups, slice, lines);
  }

  /** Panoply, left: per Grace the soak and DV, each base and with the worn shaping armour / best shaping weapon. */
  @SuppressWarnings("unchecked")
  static Table<GraceRow> panoplySummary(final Resources resources, final IWyldCombatModel model, final int armourSoak,
                                        final int mobility, final int weaponDefence) {
    ShapingGrace[] graces = ShapingGrace.values();
    GraceRow[] rows = new GraceRow[graces.length + 1];
    for (int i = 0; i < graces.length; i++) {
      rows[i] = new GraceRow(graces[i]);
    }
    rows[graces.length] = new GraceRow(null);
    IStatsGroup<GraceRow>[] groups = new IStatsGroup[]{
            new Group<GraceRow>(resources, "Grace", 1, 0.84f) {
              @Override
              public void addContent(PdfPTable table, Font font, GraceRow row) {
                table.addCell(textCell(font, resources.getString(row.getName().getId())));
              }
            },
            new Group<GraceRow>(resources, "Base", 1, 0.73f) {
              @Override
              public void addContent(PdfPTable table, Font font, GraceRow row) {
                table.addCell(finalCell(font, row.grace != null && model.hasGrace(row.grace) ? String.valueOf(model.getShapingRoll(row.grace)) : null));
              }
            },
            new Group<GraceRow>(resources, "Damage", 1, 0.73f) {
              @Override
              public void addContent(PdfPTable table, Font font, GraceRow row) {
                table.addCell(finalCell(font, row.grace != null && model.hasGrace(row.grace) ? String.valueOf(model.getBaseDamage(row.grace)) : null));
              }
            },
            new Group<GraceRow>(resources, "Soak", 1, 1.0f) {
              @Override
              public void addContent(PdfPTable table, Font font, GraceRow row) {
                if (row.grace == null) {
                  table.addCell(finalCell(font, null));
                } else {
                  int base = model.getShapingSoak(row.grace);
                  table.addCell(centeredCell(font, base + " / " + (base + armourSoak)));
                }
              }
            },
            new Group<GraceRow>(resources, "DV", 1, 1.0f) {
              @Override
              public void addContent(PdfPTable table, Font font, GraceRow row) {
                if (row.grace == null) {
                  int heart = model.getHeartDefence();
                  table.addCell(centeredCell(font, heart + " / " + Math.max(0, heart + mobility)));
                } else if (!model.hasGrace(row.grace)) {
                  table.addCell(centeredCell(font, "0"));
                } else {
                  table.addCell(centeredCell(font, model.getShapingDefence(row.grace) + " / " + model.getShapingDefence(row.grace, weaponDefence)));
                }
              }
            }};
    return new Table<>(groups, rows, rows.length);
  }

  /** Panoply, right: the worn shaping armour, like the armour list of the normal sheet (soak is one number, no Hardness). */
  @SuppressWarnings("unchecked")
  static Table<IArmourStats> armours(final Resources resources, IArmourStats[] armours, int lines) {
    IStatsGroup<IArmourStats>[] groups = new IStatsGroup[]{
            new Group<IArmourStats>(resources, "Armour", 1, 4.6f) {
              @Override
              public void addContent(PdfPTable table, Font font, IArmourStats armour) {
                table.addCell(textCell(font, armour == null ? " " : stripShaping(resources, armour.getName().getId())));
              }
            },
            new Group<IArmourStats>(resources, "ArmourSoak", 1) {
              @Override
              public void addContent(PdfPTable table, Font font, IArmourStats armour) {
                table.addCell(armour == null ? emptyValue(font) : valueCell(font, soakOf(armour)));
              }
            },
            new Group<IArmourStats>(resources, "Mobility", 1) {
              @Override
              public void addContent(PdfPTable table, Font font, IArmourStats armour) {
                table.addCell(armour == null ? emptyValue(font) : valueCell(font, armour.getMobilityPenalty()));
              }

              @Override
              protected String getZeroPrefix() {
                return "-";
              }
            },
            new Group<IArmourStats>(resources, "Fatigue", 1) {
              @Override
              public void addContent(PdfPTable table, Font font, IArmourStats armour) {
                table.addCell(armour == null ? emptyValue(font) : valueCell(font, armour.getFatigue()));
              }

              @Override
              protected String getPositivePrefix() {
                return "";
              }

              @Override
              protected String getZeroPrefix() {
                return "";
              }
            }};
    return new Table<>(groups, armours, lines);
  }

  static int soakOf(IArmourStats armour) {
    Integer soak = armour.getSoak(net.sf.anathema.character.generic.health.HealthType.Lethal);
    return soak == null ? 0 : soak;
  }

  private static String stripShaping(Resources resources, String name) {
    return name.endsWith(" - Shaping") ? name.substring(0, name.length() - 10) : name;
  }

  private static String tags(Resources resources, IWeaponStats weapon) {
    StringBuilder tags = new StringBuilder();
    for (Identified tag : weapon.getTags()) {
      if (tag.getId().endsWith("Shaping")) {
        continue;
      }
      String key = "Weapons.Tags." + tag.getId() + ".Short";
      tags.append(tags.length() > 0 ? "," : "").append(resources.supportsKey(key) ? resources.getString(key) : tag.getId());
    }
    return tags.length() == 0 ? " " : tags.toString();
  }

  private static String weaponName(Resources resources, IWeaponStats weapon) {
    if (weapon.getName() == null) {
      return " ";
    }
    String name = weapon.getName().getId();
    String key = EquipmentObjectPresenter.EQUIPMENT_NAME_PREFIX + name;
    String shown = resources.supportsKey(key) ? resources.getString(key) : name;
    for (ShapingGrace grace : ShapingGrace.values()) {
      if (shown.endsWith(" - " + grace.name())) {
        return shown.substring(0, shown.length() - grace.name().length() - 3);
      }
    }
    return shown;
  }
}
