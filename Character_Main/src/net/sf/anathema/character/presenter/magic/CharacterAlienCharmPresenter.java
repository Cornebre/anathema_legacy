package net.sf.anathema.character.presenter.magic;

import net.sf.anathema.character.model.charm.ICharmConfiguration;
import net.sf.anathema.charmtree.presenter.AlienCharmPresenter;
import net.sf.anathema.charmtree.presenter.view.ICharmView;
import net.sf.anathema.lib.control.IChangeListener;
import net.sf.anathema.lib.util.Identified;

import java.util.ArrayList;
import java.util.List;

public class CharacterAlienCharmPresenter implements AlienCharmPresenter {

  private ICharmView view;
  private CharacterCharmModel model;
  private List<String> lastTypeIds = new ArrayList<>();

  public CharacterAlienCharmPresenter(CharacterCharmModel model, ICharmView view) {
    this.model = model;
    this.view = view;
  }

  @Override
  public void initPresentation() {
    model.addCasteChangeListener(new IChangeListener() {
      @Override
      public void changeOccurred() {
        boolean alienCharms = model.isAllowedAlienCharms();
        ICharmConfiguration charmConfiguration = model.getCharmConfiguration();
        if (!alienCharms && !charmConfiguration.hasGrantedAlienAccess()) {
          charmConfiguration.unlearnAllAlienCharms();
        }
        refreshCharmTypes();
      }
    });
    lastTypeIds = currentTypeIds();
    model.getCharmConfiguration().addLearnableListener(new IChangeListener() {
      @Override
      public void changeOccurred() {
        if (!currentTypeIds().equals(lastTypeIds)) {
          refreshCharmTypes();
        }
      }
    });
  }

  private void refreshCharmTypes() {
    Identified[] currentCharmTypes = new CharacterCharmTypes(model).getCurrentCharmTypes();
    lastTypeIds = currentTypeIds();
    view.fillCharmTypeBox(currentCharmTypes);
  }

  private List<String> currentTypeIds() {
    List<String> ids = new ArrayList<>();
    for (Identified type : new CharacterCharmTypes(model).getCurrentCharmTypes()) {
      ids.add(type.getId());
    }
    return ids;
  }
}
