package net.sf.anathema.character.presenter.magic;

import net.sf.anathema.character.generic.magic.charms.GroupCharmTree;
import net.sf.anathema.character.generic.magic.charms.ICharmGroup;
import net.sf.anathema.character.model.charm.ICharmConfiguration;
import net.sf.anathema.lib.util.Identified;

import java.util.ArrayList;
import java.util.List;

public final class CharacterGroupCharmTree implements GroupCharmTree {
  private final Identified cascadeType;
  private CharacterCharmModel model;

  public CharacterGroupCharmTree(CharacterCharmModel model, Identified cascadeType) {
    this.cascadeType = cascadeType;
    this.model = model;
  }

  @Override
  public ICharmGroup[] getAllCharmGroups() {
    ICharmConfiguration charms = model.getCharmConfiguration();
    List<ICharmGroup> visibleGroups = new ArrayList<>();
    for (ICharmGroup group : charms.getCharmGroups(cascadeType)) {
      if (charms.getCharms(group).length > 0) {
        visibleGroups.add(group);
      }
    }
    return visibleGroups.toArray(new ICharmGroup[visibleGroups.size()]);
  }
}
