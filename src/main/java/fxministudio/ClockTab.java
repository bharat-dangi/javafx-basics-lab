package fxministudio;

import fxministudio.clock.ClockPane;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

public class ClockTab { // tab builder for clock demo
    private final BorderPane root = new BorderPane(); // container for clock area

    public ClockTab() { // constructor wiring
        ClockPane clock = new ClockPane(); // create analog clock
        clock.setPrefSize(320, 320); // set preferred size for display
        root.setCenter(clock); // put clock in center

        Button start = new Button("Start"); // button to start clock
        Button stop = new Button("Stop"); // button to stop clock
        ToggleButton dark = new ToggleButton("Dark style"); // toggle for light/dark
        start.setOnAction(e -> clock.setRunning(true)); // start ticking
        stop.setOnAction(e -> clock.setRunning(false)); // stop ticking
        dark.selectedProperty().addListener((o, a, on) -> clock.setDark(on)); // switch palette

        HBox controls = new HBox(8, start, stop, dark); // put controls in a row
        controls.setPadding(new Insets(10)); // add padding for clarity
        controls.setStyle("-fx-alignment: center;"); // center the controls

        root.setBottom(controls); // place controls below the clock

    }

    public Node getContent() { // expose root node
        return root; // return composed clock area
    }
}