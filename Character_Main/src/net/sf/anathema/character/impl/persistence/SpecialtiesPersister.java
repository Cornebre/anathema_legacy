package net.sf.anathema.character.impl.persistence;

import net.sf.anathema.character.generic.framework.ITraitReference;
import net.sf.anathema.character.library.trait.persistence.TraitPersister;
import net.sf.anathema.character.library.trait.specialties.ISpecialtiesConfiguration;
import net.sf.anathema.character.library.trait.subtrait.ISubTrait;
import net.sf.anathema.lib.exception.PersistenceException;
import net.sf.anathema.lib.xml.ElementUtilities;
import org.dom4j.Element;

import static net.sf.anathema.character.impl.persistence.ICharacterXmlConstants.ATTRIB_NAME;
import static net.sf.anathema.character.impl.persistence.ICharacterXmlConstants.TAG_SPECIALTY;

/** Stores the specialties of an Ability or Attribute within its element. */
class SpecialtiesPersister {

  private final TraitPersister persister = new TraitPersister();

  void save(Element traitElement, ISpecialtiesConfiguration configuration, ITraitReference reference) {
    for (ISubTrait specialty : configuration.getSpecialtiesContainer(reference).getSubTraits()) {
      Element specialtyElement = persister.saveTrait(traitElement, TAG_SPECIALTY, specialty);
      specialtyElement.addAttribute(ATTRIB_NAME, specialty.getName());
    }
  }

  void load(Element traitElement, ISpecialtiesConfiguration configuration, ITraitReference reference) throws PersistenceException {
    for (Element specialtyElement : ElementUtilities.elements(traitElement, TAG_SPECIALTY)) {
      String specialtyName = specialtyElement.attributeValue(ATTRIB_NAME);
      ISubTrait specialty = configuration.getSpecialtiesContainer(reference).restoreSubTrait(specialtyName);
      persister.restoreTrait(specialtyElement, specialty);
    }
  }
}
