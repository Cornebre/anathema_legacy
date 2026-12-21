package net.sf.anathema.character.fairfolk;

import net.sf.anathema.character.equipment.MagicalMaterial;
import net.sf.anathema.character.equipment.MaterialRulesDefinition;
import net.sf.anathema.character.equipment.SimpleMaterialRules;
import net.sf.anathema.character.generic.equipment.ArtifactAttuneType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Raksha can delegate the attunement of Wyld artifacts to a handler or lorekeeper (Graceful Wicked Masques p. 139). */
@MaterialRulesDefinition(characterType = "FairFolk")
public class FairFolkMaterialRules extends SimpleMaterialRules {
  @Override
  public MagicalMaterial getDefault() {
    return null;
  }

  @Override
  public ArtifactAttuneType[] getAttunementTypes(MagicalMaterial material) {
    List<ArtifactAttuneType> types = new ArrayList<>(Arrays.asList(
            material == null ? getNullAttunementTypes() : super.getAttunementTypes(material)));
    types.add(ArtifactAttuneType.Delegated);
    return types.toArray(new ArtifactAttuneType[types.size()]);
  }
}
