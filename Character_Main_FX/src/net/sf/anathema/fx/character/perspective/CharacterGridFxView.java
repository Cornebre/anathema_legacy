package net.sf.anathema.fx.character.perspective;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.layout.BorderPane;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Parent;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleGroup;
import net.miginfocom.layout.AC;
import net.miginfocom.layout.LC;
import net.sf.anathema.character.perspective.CharacterButtonDto;
import net.sf.anathema.character.perspective.CharacterFilter;
import net.sf.anathema.character.perspective.CharacterGridView;
import net.sf.anathema.character.perspective.Selector;
import net.sf.anathema.character.perspective.model.CharacterIdentifier;
import net.sf.anathema.framework.swing.IView;
import net.sf.anathema.lib.resources.Resources;
import net.sf.anathema.platform.fx.InitScene;
import net.sf.anathema.platform.fx.ParentHolder;
import org.tbee.javafx.scene.layout.MigPane;

import javax.swing.JComponent;
import java.text.Collator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static javafx.scene.control.ScrollPane.ScrollBarPolicy.NEVER;

public class CharacterGridFxView implements IView, CharacterGridView {
  private final ScrollPane scrollPane = new ScrollPane();
  private final BorderPane root = new BorderPane();
  private final JFXPanel panel = new JFXPanel();
  private final ToggleGroup toggleGroup = new ToggleGroup();
  private final MigPane gridPane = new MigPane(new LC().insets("0").gridGap("0", "2").wrapAfter(1), new AC().grow().fill());
  private final Map<CharacterIdentifier, CharacterGridButton> buttonsByIdentifier = new HashMap<>();
  private final Map<CharacterIdentifier, CharacterButtonDto> characters = new LinkedHashMap<>();
  private final CharacterGridFilterBar filterBar;

  public CharacterGridFxView(Resources resources) {
    this.filterBar = new CharacterGridFilterBar(resources);
    filterBar.whenChanged(this::showMatchingButtons);
    root.setTop(filterBar.getNode());
    root.setCenter(scrollPane);
    scrollPane.setContent(gridPane);
    scrollPane.setHbarPolicy(NEVER);
    scrollPane.setFitToWidth(true);
    Platform.runLater(new InitScene(panel, new SceneParentHolder(), "skin/character/characternavigation.css"));
  }

  @Override
  public void addButton(final CharacterButtonDto dto, final Selector<CharacterIdentifier> characterSelector) {
    Platform.runLater(new Runnable() {
      @Override
      public void run() {
        createGridButton(dto, characterSelector);
      }
    });
  }

  @Override
  public void selectButton(final CharacterIdentifier identifier) {
    Platform.runLater(new Runnable() {
      @Override
      public void run() {
        if (!filterBar.getFilter().matches(characters.get(identifier))) {
          filterBar.clear();
        }
        buttonsByIdentifier.get(identifier).setSelected(true);
      }
    });
  }

  @Override
  public void updateButton(final CharacterButtonDto dto) {
    Platform.runLater(new Runnable() {
      @Override
      public void run() {
        buttonsByIdentifier.get(dto.identifier).setContent(dto);
        CharacterButtonDto previous = characters.put(dto.identifier, dto);
        filterBar.setCharacters(characters.values());
        if (!previous.text.equals(dto.text)) {
          showMatchingButtons();
        }
      }
    });
  }

  private CharacterGridButton createGridButton(CharacterButtonDto dto, Selector<CharacterIdentifier> characterSelector) {
    CharacterGridButton characterGridButton = new CharacterGridButton();
    characterGridButton.initContent(dto, characterSelector);
    characterGridButton.setToggleGroup(toggleGroup);
    buttonsByIdentifier.put(dto.identifier, characterGridButton);
    characters.put(dto.identifier, dto);
    filterBar.setCharacters(characters.values());
    showMatchingButtons();
    return characterGridButton;
  }

  /** Shows the characters passing the filter, sorted by name. */
  private void showMatchingButtons() {
    CharacterFilter filter = filterBar.getFilter();
    List<Node> matching = new ArrayList<>();
    Collator collator = Collator.getInstance();
    characters.values().stream()
            .filter(filter::matches)
            .sorted((first, second) -> collator.compare(first.text, second.text))
            .forEach(dto -> matching.add(buttonsByIdentifier.get(dto.identifier).getNode()));
    gridPane.getChildren().setAll(matching);
  }

  public JComponent getComponent() {
    return panel;
  }

  private class SceneParentHolder implements ParentHolder {
    @Override
    public Parent getParent() {
      return root;
    }
  }
}