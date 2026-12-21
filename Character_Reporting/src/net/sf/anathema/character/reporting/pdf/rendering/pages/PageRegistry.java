package net.sf.anathema.character.reporting.pdf.rendering.pages;

import net.sf.anathema.character.reporting.pdf.content.BasicContent;
import net.sf.anathema.character.reporting.pdf.content.ReportSession;
import net.sf.anathema.character.reporting.pdf.rendering.boxes.EncoderRegistry;
import net.sf.anathema.character.reporting.pdf.rendering.page.PageEncoder;
import net.sf.anathema.framework.reporting.pdf.PageSize;
import net.sf.anathema.initialization.InitializationException;
import net.sf.anathema.initialization.Instantiater;
import net.sf.anathema.lib.logging.Logger;
import net.sf.anathema.lib.resources.Resources;

import java.util.Collection;
import java.util.Collections;

public class PageRegistry {
  private static final Logger logger = Logger.getLogger(PageRegistry.class);
  private Instantiater instantiater;

  public PageRegistry(Instantiater instantiater) {
    this.instantiater = instantiater;
  }

  /** All supporting factories add their pages, so e.g. a Lunar with Graces gets the Lunar page and the Wyld combat page. */
  public PageEncoder[] createEncoders(PageSize pageSize, EncoderRegistry encoderRegistry, Resources resources,
          ReportSession session) {
    java.util.List<PageEncoder> encoders = new java.util.ArrayList<>();
    BasicContent basicContent = createBasicContent(session);
    for (PageFactory factory : createPageFactories()) {
      if (factory.supports(basicContent)) {
        Collections.addAll(encoders, factory.create(encoderRegistry, resources, pageSize));
      }
    }
    return encoders.toArray(new PageEncoder[encoders.size()]);
  }

  private Collection<PageFactory> createPageFactories() {
    try {
      return instantiater.instantiateAll(RegisteredAdditionalPage.class);
    } catch (InitializationException e) {
      logger.error("Error instantiating additional pages.", e);
      return Collections.emptyList();
    }
  }

  private BasicContent createBasicContent(ReportSession session) {
    return session.createContent(BasicContent.class);
  }
}
