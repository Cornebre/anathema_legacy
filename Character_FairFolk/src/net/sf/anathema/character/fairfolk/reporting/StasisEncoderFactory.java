package net.sf.anathema.character.fairfolk.reporting;

import net.sf.anathema.character.fairfolk.FairFolkCharacterType;
import net.sf.anathema.character.reporting.pdf.content.BasicContent;
import net.sf.anathema.character.reporting.pdf.rendering.EncoderIds;
import net.sf.anathema.character.reporting.pdf.rendering.general.box.ContentEncoder;
import net.sf.anathema.character.reporting.pdf.rendering.boxes.RegisteredEncoderFactory;
import net.sf.anathema.character.reporting.pdf.rendering.boxes.AbstractEncoderFactory;
import net.sf.anathema.lib.resources.Resources;

/** Fair Folk have no Great Curse: their Stasis track takes its place. */
@RegisteredEncoderFactory
public class StasisEncoderFactory extends AbstractEncoderFactory {

  public StasisEncoderFactory() {
    super(EncoderIds.GREAT_CURSE);
  }

  @Override
  public ContentEncoder create(Resources resources, BasicContent content) {
    return new StasisEncoder(resources);
  }

  @Override
  public boolean supports(BasicContent content) {
    return content.isOfType(new FairFolkCharacterType()) && !content.isOfSubType(FairFolkCharacterType.FAE_BLOODED);
  }
}
