package fxministudio;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import java.io.InputStream;

public class GraphicsBindingTab { // tab builder for graphics and binding demo
    private final BorderPane root = new BorderPane(); // top container for this tab

    public GraphicsBindingTab() { // constructor wiring up sections
        VBox controls = new VBox(10); // container for sliders and fields
        controls.setPadding(new Insets(10)); // adding padding for clarity
        Pane canvas = new Pane(); // pane that hosts the circle
        canvas.setMinHeight(240); // ensure visible area for circle
        Circle circle = new Circle(60, Color.CORNFLOWERBLUE); // create circle with base radius and color
        circle.setStroke(Color.DARKBLUE); // set a contrasting stroke
        circle.rotateProperty().set(0); // start with no rotation
        canvas.getChildren().add(circle); // add circle on canvas

        circle.centerXProperty().bind(canvas.widthProperty().divide(2)); // keep circle horizontally centered
        circle.centerYProperty().bind(canvas.heightProperty().divide(2)); // keep circle vertically centered

        Slider radius = new Slider(20, 200, 60); // slider to control radius
        radius.setShowTickLabels(true); // show ticks for readability
        radius.setShowTickMarks(true); // show marks for reference
        circle.radiusProperty().bind(radius.valueProperty()); // unidirectionally bind circle radius to slider

        TextField captionField = new TextField("Hello FX"); // text field for caption
        Label captionLabel = new Label(); // label that mirrors caption
        Bindings.bindBidirectional(captionLabel.textProperty(), captionField.textProperty()); // bidirectionally bind
                                                                                              // label and field

        Slider rotate = new Slider(0, 360, 0); // slider to rotate circle
        circle.rotateProperty().bind(rotate.valueProperty()); // bind rotation to slider

        ColorPicker colorPicker = new ColorPicker(Color.CORNFLOWERBLUE); // color picker for fill
        colorPicker.valueProperty().addListener((o, oldC, newC) -> { // update styling when color changes
            String cssFill = toCssColor(newC); // convert color to CSS string
            circle.setStyle("-fx-fill: " + cssFill + "; -fx-stroke: black;"); // setStyle based CSS to satisfy
                                                                              // requirement
        });

        Button pulse = new Button("Pulse"); // button to trigger simple animation
        pulse.setOnAction(e -> makePulse(circle).playFromStart()); // start pulse animation on click

        HBox radiusBox = new HBox(8, new Label("Radius"), radius); // row for radius control
        HBox rotateBox = new HBox(8, new Label("Rotate"), rotate); // row for rotation control
        HBox captionBox = new HBox(8, new Label("Caption"), captionField, new Label("Preview:"), captionLabel);

        VBox imageBox = buildImageArea(); // create image + slider area
        controls.getChildren().addAll(radiusBox, rotateBox, captionBox, new HBox(8, new Label("Fill"), colorPicker),
                pulse, new Separator(), imageBox); // assemble control stack

        root.setCenter(canvas); // place drawing canvas in center
        root.setBottom(controls); // put controls below drawing area

    }

    public Node getContent() { // expose root for tab content
        return root; // return composed layout
    }

    private Timeline makePulse(Node node) { // create simple timeline for pulsing
        Timeline t = new Timeline( // build animation sequence
                new KeyFrame(Duration.ZERO, new KeyValue(node.scaleXProperty(), 1),
                        new KeyValue(node.scaleYProperty(), 1)), // start at normal size
                new KeyFrame(Duration.seconds(0.3), new KeyValue(node.scaleXProperty(), 1.2),
                        new KeyValue(node.scaleYProperty(), 1.2)), // scale up quickly
                new KeyFrame(Duration.seconds(0.6), new KeyValue(node.scaleXProperty(), 1),
                        new KeyValue(node.scaleYProperty(), 1)) // scale back down
        );
        t.setCycleCount(1); // run once per click
        return t; // return ready timeline
    }

    private VBox buildImageArea() { // create the image loader section
        VBox box = new VBox(8); // small vertical layout
        box.setPadding(new Insets(8)); // add padding for comfort
        Label header = new Label("Image demo"); // title for area
        header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;"); // make it stand out
        ImageView iv = new ImageView(); // view to render image
        iv.setPreserveRatio(true); // keep aspect ratio as required
        iv.setFitWidth(220); // set base width
        Slider widthSlider = new Slider(120, 600, 220); // slider to resize image width
        iv.fitWidthProperty().bind(widthSlider.valueProperty()); // bind width to slider

        Button load = new Button("Load sample"); // button to load bundled image
        load.setOnAction(e -> { // handle load click
            try (InputStream in = getClass().getResourceAsStream("/images/bharat.jpeg")) { // open classpath image
                if (in == null)
                    throw new RuntimeException("Image not found"); // throw when resource missing
                iv.setImage(new Image(in)); // set image into view
            } catch (Exception ex) { // show user friendly error
                new Alert(Alert.AlertType.ERROR, "Could not load image: " + ex.getMessage()).showAndWait();
            }
        });

        box.getChildren().addAll(header, iv, new HBox(8, new Label("Fit width"), widthSlider), load);
        return box; // return ready image area

    }

    private String toCssColor(Color c) { // convert Color to CSS rgb string
        int r = (int) Math.round(c.getRed() * 255); // compute red channel
        int g = (int) Math.round(c.getGreen() * 255); // compute green channel
        int b = (int) Math.round(c.getBlue() * 255); // compute blue channel
        return String.format("rgb(%d,%d,%d)", r, g, b); // produce css color text
    }
}