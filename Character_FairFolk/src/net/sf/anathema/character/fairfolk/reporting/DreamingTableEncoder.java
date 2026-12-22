package net.sf.anathema.character.fairfolk.reporting;

import com.google.common.base.Objects;
import com.itextpdf.text.pdf.PdfPTable;
import net.sf.anathema.character.generic.magic.ICharm;
import net.sf.anathema.character.generic.magic.IMagicStats;
import net.sf.anathema.character.reporting.pdf.content.ReportSession;
import net.sf.anathema.character.reporting.pdf.content.stats.IStatsGroup;
import net.sf.anathema.character.reporting.pdf.content.stats.magic.MagicCostStatsGroup;
import net.sf.anathema.character.reporting.pdf.content.stats.magic.MagicDetailsStatsGroup;
import net.sf.anathema.character.reporting.pdf.content.stats.magic.MagicDurationStatsGroup;
import net.sf.anathema.character.reporting.pdf.content.stats.magic.MagicNameStatsGroup;
import net.sf.anathema.character.reporting.pdf.content.stats.magic.MagicSourceStatsGroup;
import net.sf.anathema.character.reporting.pdf.content.stats.magic.MagicTypeStatsGroup;
import net.sf.anathema.character.reporting.pdf.rendering.extent.Bounds;
import net.sf.anathema.character.reporting.pdf.rendering.general.stats.AbstractStatsTableEncoder;
import net.sf.anathema.character.reporting.pdf.rendering.graphics.SheetGraphics;
import net.sf.anathema.lib.resources.Resources;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** The Dreaming forms of the learned charms as a table like the normal charm list: grouped, with details and source, padded with empty lines. */
public class DreamingTableEncoder extends AbstractStatsTableEncoder<IMagicStats, ReportSession> {

  private final Resources resources;

  public DreamingTableEncoder(Resources resources) {
    this.resources = resources;
  }

  @SuppressWarnings("unchecked")
  @Override
  protected IStatsGroup<IMagicStats>[] createStatsGroups(ReportSession session) {
    return new IStatsGroup[]{new MagicNameStatsGroup(resources), new MagicCostStatsGroup(resources),
            new MagicTypeStatsGroup(resources), new MagicDurationStatsGroup(resources),
            new MagicDetailsStatsGroup(resources), new MagicSourceStatsGroup(resources)};
  }

  @Override
  protected void encodeContent(SheetGraphics graphics, PdfPTable table, ReportSession session, Bounds bounds) {
    IStatsGroup<IMagicStats>[] groups = createStatsGroups(session);
    float heightLimit = bounds.height - 3;
    final List<IMagicStats> stats = new ArrayList<>();
    for (ICharm charm : session.getCharacter().getLearnedCharms()) {
      if (charm.getDreamingForm() != null) {
        stats.add(new DreamingCharmStats(charm, session.getCharacter()));
      }
    }
    Collections.sort(stats, new Comparator<IMagicStats>() {
      @Override
      public int compare(IMagicStats a, IMagicStats b) {
        return a.getGroupName(resources).compareTo(b.getGroupName(resources));
      }
    });
    String groupName = null;
    boolean encodeLine = true;
    for (IMagicStats charm : stats) {
      String newGroupName = charm.getGroupName(resources);
      if (!Objects.equal(groupName, newGroupName)) {
        groupName = newGroupName;
        encodeSectionLine(graphics, table, groupName);
        if (table.getTotalHeight() >= heightLimit) {
          table.deleteLastRow();
          return;
        }
      }
      encodeContentLine(graphics, table, groups, charm);
      if (table.getTotalHeight() >= heightLimit) {
        table.deleteLastRow();
        return;
      }
    }
    while (encodeLine) {
      encodeContentLine(graphics, table, groups, null);
      encodeLine = table.getTotalHeight() < heightLimit;
    }
    table.deleteLastRow();
  }
}
