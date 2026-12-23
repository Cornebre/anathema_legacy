package net.sf.anathema.character.generic.magic;

import net.sf.anathema.character.generic.magic.charms.ICharmAttribute;
import net.sf.anathema.character.generic.magic.charms.IComboRestrictions;
import net.sf.anathema.character.generic.magic.charms.IndirectCharmRequirement;
import net.sf.anathema.character.generic.magic.charms.duration.IDuration;
import net.sf.anathema.character.generic.magic.charms.type.ICharmTypeModel;
import net.sf.anathema.character.generic.traits.IGenericTrait;
import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.generic.type.ICharacterType;
import net.sf.anathema.lib.util.Identified;
import net.sf.anathema.lib.util.Identifier;

import java.util.List;
import java.util.Set;

public interface ICharmData extends IMagicData {
  Identified FORM_ATTRIBUTE = new Identifier("Form");
  Identified MERGED_ATTRIBUTE = new Identifier("Merged");
  Identified ALLOWS_CELESTIAL_ATTRIBUTE = new Identifier("AllowsCelestial");
  Identified UNRESTRICTED_ATTRIBUTE = new Identifier("Unrestricted");
  Identified NO_STYLE_ATTRIBUTE = new Identifier("NoStyle");
  Identified NATIVE = new Identifier("Native");
  /** Creation-born may never learn Fair Folk Charms with this or the Unshaped-Only keyword (Fair Folk book, p. 92). */
  Identified ASSUMPTION = new Identifier("Assumption");
  Identified UNSHAPED_ONLY = new Identifier("Unshaped-Only");
  String FAVORED_CASTE_PREFIX = "FavoredCaste.";
  /** Attribute (value = character type id) of a charm that opens the charms of that type to its owner. */
  Identified PARRY_BONUS_ATTRIBUTE = new Identifier("ParryBonus");
  Identified SPECIALTY_BONUS_ATTRIBUTE = new Identifier("SpecialtyBonus");
  /** Attribute of a charm that opens the specialties of the Attribute it is based on, with a free one. */
  Identified ATTRIBUTE_SPECIALTIES_ATTRIBUTE = new Identifier("AttributeSpecialties");
  Identified GRANTS_ACCESS_ATTRIBUTE = new Identifier("GrantsAccess");

  ICharacterType getCharacterType();

  IDuration getDuration();

  IGenericTrait getEssence();

  IGenericTrait[] getPrerequisites();

  ITraitType getPrimaryTraitType();

  String getGroupId();

  IComboRestrictions getComboRules();

  ICharmAttribute[] getAttributes();

  IndirectCharmRequirement[] getAttributeRequirements();

  Set<ICharm> getParentCharms();
  
  List<String> getParentSubeffects();

  ICharmTypeModel getCharmTypeModel();
  
  boolean isInstanceOfGenericCharm();
}