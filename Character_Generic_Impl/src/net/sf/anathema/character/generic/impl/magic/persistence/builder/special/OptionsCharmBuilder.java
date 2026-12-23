package net.sf.anathema.character.generic.impl.magic.persistence.builder.special;

import net.sf.anathema.character.generic.impl.magic.charm.special.TraitLimitedMultipleEffectCharm;
import net.sf.anathema.character.generic.magic.charms.special.ISpecialCharm;
import net.sf.anathema.character.generic.impl.magic.persistence.builder.TraitTypeFinder;
import net.sf.anathema.character.generic.traits.ITraitType;
import org.dom4j.Element;

import java.util.ArrayList;
import java.util.List;

/** &lt;options limitingTrait="Sword"&gt;&lt;option name="..."/&gt;&lt;/options&gt; */
@SpecialCharmParser
public class OptionsCharmBuilder implements SpecialCharmBuilder {

  private static final String TAG_OPTIONS = "options";

  private final TraitTypeFinder traitTypeFinder = new TraitTypeFinder();

  @Override
  public ISpecialCharm readCharm(Element charmElement, String id) {
    Element options = charmElement.element(TAG_OPTIONS);
    List<String> names = new ArrayList<>();
    for (Object option : options.elements("option")) {
      names.add(((Element) option).attributeValue("name"));
    }
    return new TraitLimitedMultipleEffectCharm(id, names.toArray(new String[names.size()]),
            traitTypeFinder.getTrait(options.attributeValue("limitingTrait")));
  }

  @Override
  public boolean willReadCharm(Element charmElement) {
    return charmElement.element(TAG_OPTIONS) != null;
  }
}
