package net.sf.anathema.fx.character.perspective;

import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import net.sf.anathema.character.perspective.CharacterButtonDto;
import net.sf.anathema.character.perspective.CharacterFilter;
import net.sf.anathema.lib.resources.Resources;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/** Name, type and caste filters above the character list. Offers only the types and castes present in the list. */
public class CharacterGridFilterBar {

  private final VBox box = new VBox(2);
  private final TextField name = new TextField();
  private final ComboBox<Choice> type = new ComboBox<>();
  private final ComboBox<Choice> caste = new ComboBox<>();
  private final Choice allTypes;
  private final Choice allCastes;
  private Collection<CharacterButtonDto> characters = new ArrayList<>();
  private Runnable listener = () -> {};
  private boolean updating = false;

  public CharacterGridFilterBar(Resources resources) {
    this.allTypes = new Choice(null, resources.getString("CharacterSystem.Filter.AllTypes"));
    this.allCastes = new Choice(null, resources.getString("CharacterSystem.Filter.AllCastes"));
    name.setPromptText(resources.getString("CharacterSystem.Filter.Name"));
    name.setOnKeyPressed(event -> {
      if (event.getCode() == KeyCode.ESCAPE) {
        name.clear();
      }
    });
    configure(type, allTypes);
    configure(caste, allCastes);
    caste.setDisable(true);
    name.textProperty().addListener((observable, oldValue, newValue) -> listener.run());
    type.valueProperty().addListener((observable, oldValue, newValue) -> {
      if (!updating) {
        updateChoices();
        listener.run();
      }
    });
    caste.valueProperty().addListener((observable, oldValue, newValue) -> {
      if (!updating) {
        listener.run();
      }
    });
    box.getStyleClass().add("character-grid-filter");
    box.getChildren().addAll(name, type, caste);
  }

  private void configure(ComboBox<Choice> combo, Choice initial) {
    combo.setMaxWidth(Double.MAX_VALUE);
    combo.setConverter(new StringConverter<Choice>() {
      @Override
      public String toString(Choice choice) {
        return choice == null ? "" : choice.label;
      }

      @Override
      public Choice fromString(String string) {
        throw new UnsupportedOperationException();
      }
    });
    combo.getItems().add(initial);
    combo.setValue(initial);
  }

  public Node getNode() {
    return box;
  }

  public void whenChanged(Runnable runnable) {
    this.listener = runnable;
  }

  public CharacterFilter getFilter() {
    return new CharacterFilter(name.getText(), type.getValue().id, caste.getValue().id);
  }

  public void setCharacters(Collection<CharacterButtonDto> characters) {
    this.characters = characters;
    String previousType = type.getValue().id;
    String previousCaste = caste.getValue().id;
    updateChoices();
    if (!Objects.equals(previousType, type.getValue().id) || !Objects.equals(previousCaste, caste.getValue().id)) {
      listener.run();
    }
  }

  public void clear() {
    updating = true;
    type.setValue(allTypes);
    caste.setValue(allCastes);
    updating = false;
    updateChoices();
    name.clear();
    listener.run();
  }

  private void updateChoices() {
    Map<String, String> types = new TreeMap<>();
    Map<String, String> castes = new TreeMap<>();
    String typeId = type.getValue().id;
    for (CharacterButtonDto dto : characters) {
      types.put(dto.typeId, dto.typeName);
      if (dto.typeId.equals(typeId) && dto.casteId != null) {
        castes.put(dto.casteId, dto.casteName);
      }
    }
    updating = true;
    fill(type, allTypes, types);
    fill(caste, allCastes, castes);
    caste.setDisable(castes.isEmpty());
    updating = false;
  }

  private void fill(ComboBox<Choice> combo, Choice all, Map<String, String> labelsById) {
    List<Choice> choices = new ArrayList<>();
    labelsById.forEach((id, label) -> choices.add(new Choice(id, label)));
    choices.sort(Comparator.comparing(choice -> choice.label));
    choices.add(0, all);
    if (choices.equals(combo.getItems())) {
      return;
    }
    Choice selected = combo.getValue();
    combo.getItems().setAll(choices);
    combo.setValue(choices.contains(selected) ? selected : all);
  }

  private static class Choice {
    private final String id;
    private final String label;

    private Choice(String id, String label) {
      this.id = id;
      this.label = label;
    }

    @Override
    public boolean equals(Object other) {
      return other instanceof Choice && Objects.equals(id, ((Choice) other).id);
    }

    @Override
    public int hashCode() {
      return Objects.hashCode(id);
    }
  }
}
