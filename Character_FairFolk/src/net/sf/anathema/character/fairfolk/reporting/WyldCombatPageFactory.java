package net.sf.anathema.character.fairfolk.reporting;

import net.sf.anathema.character.fairfolk.wyld.IWyldCombatModel;
import net.sf.anathema.character.fairfolk.wyld.ShapingGrace;
import net.sf.anathema.character.fairfolk.wyld.WyldCombatTemplate;
import net.sf.anathema.character.reporting.pdf.content.BasicContent;
import net.sf.anathema.character.reporting.pdf.rendering.boxes.EncoderRegistry;
import net.sf.anathema.character.reporting.pdf.rendering.page.PageEncoder;
import net.sf.anathema.character.reporting.pdf.rendering.pages.PageFactory;
import net.sf.anathema.character.reporting.pdf.rendering.pages.RegisteredAdditionalPage;
import net.sf.anathema.framework.reporting.pdf.PageSize;
import net.sf.anathema.lib.resources.Resources;

/** The Wyld combat page: only for characters that have at least one Grace. */
@RegisteredAdditionalPage
public class WyldCombatPageFactory implements PageFactory {

  @Override
  public PageEncoder[] create(EncoderRegistry encoderRegistry, Resources resources, PageSize pageSize) {
    return new PageEncoder[]{new WyldCombatPageEncoder(resources, pageSize), new AssumptionPageEncoder(resources, pageSize)};
  }

  @Override
  public boolean supports(BasicContent content) {
    IWyldCombatModel model = (IWyldCombatModel) content.getAdditionalModel(WyldCombatTemplate.ID);
    if (model == null || !model.isActive()) {
      return false;
    }
    for (ShapingGrace grace : ShapingGrace.values()) {
      if (model.hasGrace(grace)) {
        return true;
      }
    }
    return false;
  }
}
