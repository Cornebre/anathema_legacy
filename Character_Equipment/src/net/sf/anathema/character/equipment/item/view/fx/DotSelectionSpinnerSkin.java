package net.sf.anathema.character.equipment.item.view.fx;

import javafx.animation.KeyFrame;
import javafx.scene.control.SkinBase;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.collections.ObservableList;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.effect.Bloom;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import jfxtras.scene.control.ListSpinner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static javafx.scene.input.MouseEvent.MOUSE_CLICKED;
import static javafx.scene.input.MouseEvent.MOUSE_DRAGGED;
import static javafx.scene.input.MouseEvent.MOUSE_RELEASED;

/**
 * A heavily modified version of Jonathan Giles's RatingSkin from the ControlsFX project
 */
@SuppressWarnings("UnusedDeclaration")
public class DotSelectionSpinnerSkin<T> extends SkinBase<ListSpinner<T>> {

  public static final String FILLED = "filled";
  public static final String EMPTY = "empty";
  private static final String INVISIBLECONTAINER = "invisiblecontainer";
  private static final String RATING_PROPERTY = "RATING";
  private static final String MAXIMUM_PROPERTY = "MAX";

  private StackPane outerContainer = new StackPane();
  private Pane dotContainer = new HBox();
  private Rectangle overlay = new Rectangle();

  private double rating = -1;
  private final EventHandler<MouseEvent> updateRating = new EventHandler<MouseEvent>() {
    @Override
    public void handle(MouseEvent event) {
      Point2D location = new Point2D(event.getSceneX(), event.getSceneY());
      updateRating(Double.valueOf(calculateRating(location)).intValue());
    }
  };
  private final EventHandler<MouseEvent> updateOverlay = new EventHandler<MouseEvent>() {
    @Override
    public void handle(MouseEvent event) {
      Point2D location = new Point2D(event.getSceneX(), event.getSceneY());
      double overlayWidth = clamp(0, dotContainer.sceneToLocal(location).getX(), dotContainer.getWidth()-2);
      overlay.setVisible(true);
      overlay.setWidth(overlayWidth);
      overlay.setHeight(Dot.SIZE);
    }
  };
  private final EventHandler<MouseEvent> hideOverlay = new EventHandler<MouseEvent>() {
    @Override
    public void handle(MouseEvent event) {
      overlay.setVisible(false);
    }
  };

  public DotSelectionSpinnerSkin(ListSpinner<T> control) {
    super(control);
    control.getStyleClass().add(INVISIBLECONTAINER);
    createOuterContainer();
    createOverlay();
    createButtons();
    updateRating((Integer) getSkinnable().getValue());
    control.valueProperty().addListener((o, old, now) -> updateRating());
  }

  private void createOuterContainer() {
    outerContainer.setAlignment(Pos.CENTER_LEFT);
    getChildren().setAll(outerContainer);
  }

  private void createOverlay() {
    overlay.setFill(new Color(0, 0, 0, 0.3));
    overlay.setStroke(Color.BLACK);
    overlay.setStrokeWidth(1);
    outerContainer.getChildren().add(overlay);
  }


  private void createButtons() {
    dotContainer.setPadding(new Insets(1,0,0,0));
    dotContainer.addEventHandler(MOUSE_CLICKED, updateRating);
    dotContainer.addEventHandler(MOUSE_DRAGGED, updateRating);
    dotContainer.addEventHandler(MOUSE_DRAGGED, updateOverlay);
    dotContainer.addEventHandler(MOUSE_RELEASED, hideOverlay);
    for (int index = 0; index < getMaximumValue(); index++) {
      Node backgroundNode = new Dot().create();
      dotContainer.getChildren().add(backgroundNode);
    }
    outerContainer.getChildren().add(dotContainer);
  }

  private double calculateRating(Point2D location) {
    Point2D pointInElement = dotContainer.sceneToLocal(location);
    double x = pointInElement.getX();
    int max = getMaximumValue();
    double width = getSkinnable().getWidth();
    double newRating = (x / width) * max;
    if (newRating < 0.4) {
      newRating = 0;
    } else {
      newRating = clamp(1, Math.ceil(newRating), getMaximumValue());
    }
    return newRating;
  }

  private void updateRating() {
    updateRating(getSkinnable().getIndex());
  }

  private void updateRating(Integer newRating) {
    if (newRating == rating) {
      return;
    }
    rating = clamp(0, newRating, getMaximumValue());
    if (!getSkinnable().valueProperty().isBound()) {
      getSkinnable().setValue((T) (Integer) Double.valueOf(rating).intValue());
    }
    int max = getMaximumValue();
    List<Node> buttons = new ArrayList<>(dotContainer.getChildren());
    for (int index = 0; index < max; index++) {
      Node button = buttons.get(index);
      List<String> styleClass = button.getStyleClass();
      boolean isFilled = styleClass.contains(FILLED);
      if (index < rating) {
        if (!isFilled) {
          styleClass.remove(EMPTY);
          styleClass.add(FILLED);
          animateFill(button);
        }
      } else if (isFilled) {
        styleClass.remove(FILLED);
        styleClass.add(EMPTY);
        animateDrain(button);
      }
    }
  }

  private void animateDrain(Node button) {
    Bloom bloom = new Bloom(0.0);
    button.setEffect(bloom);
    Timeline timeline = new Timeline();
    KeyValue keyValue = new KeyValue(bloom.thresholdProperty(), 1.0);
    KeyFrame keyFrame = new KeyFrame(Duration.millis(50), keyValue);
    KeyValue keyValue2 = new KeyValue(bloom.thresholdProperty(), 0.0);
    KeyFrame keyFrame1 = new KeyFrame(Duration.millis(500), keyValue2);
    timeline.getKeyFrames().addAll(keyFrame, keyFrame1);
    timeline.play();
  }

  private void animateFill(Node button) {
    Bloom bloom = new Bloom(0.0);
    button.setEffect(bloom);
    Timeline timeline = new Timeline();
    KeyValue keyValue = new KeyValue(bloom.thresholdProperty(), 1.0);
    KeyFrame keyFrame = new KeyFrame(Duration.millis(500), keyValue);
    KeyValue keyValue2 = new KeyValue(bloom.thresholdProperty(), 0.0);
    KeyFrame keyFrame1 = new KeyFrame(Duration.millis(50), keyValue2);
    timeline.getKeyFrames().addAll(keyFrame, keyFrame1);
    timeline.play();
  }

  private static double clamp(double min, double value, double max) {
    return Math.max(min, Math.min(value, max));
  }

  private int getMaximumValue() {
    ObservableList<Integer> items = (ObservableList<Integer>) getSkinnable().getItems();
    return Collections.max(items);
  }
}