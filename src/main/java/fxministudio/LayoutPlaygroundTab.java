package fxministudio;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class LayoutPlaygroundTab { // tab builder for layout demo
    private final BorderPane borderPane = new BorderPane(); // top level container for section
    private final ListView<String> listView = new ListView<>(); // center list for appended items
    private final TextArea notesArea = new TextArea(); // bottom text area to show wrap toggle

    public LayoutPlaygroundTab() { // constructor to wire UI
        borderPane.setTop(buildTopBar()); // building HBox for top
        borderPane.setCenter(listView); // setting list in center
        borderPane.setRight(buildSideControls()); // putting VBox on right
        borderPane.setBottom(buildBottomArea()); // attaching flow and text area
        borderPane.setPadding(new Insets(10)); // giving the pane some breathing room
    }

    public Node getContent() {
        return new VBox(10, borderPane, buildGridForm()); // stack border section and small grid form
    }

    private Node buildTopBar() { // construct HBox with label, t`ext field, and add button
        HBox h = new HBox(8); // create horizontal box with spacing
        h.setPadding(new Insets(8)); // add padding for clarity
        Label label = new Label("Item"); // label describing field
        TextField field = new TextField(); // text input for item
        field.setPromptText("Type here and click Add"); // hint text for user
        Button add = new Button("Add"); // button to add list item
        add.setOnAction(e -> { // add item when button clicked
            if (!field.getText().isBlank()) { // guard against empty text
                listView.getItems().add(field.getText().trim()); // append text to list
                field.clear(); // clear field after adding
            }
        });
        h.getChildren().addAll(label, field, add); // add nodes to HBox
        return h; // return configured top bar
    }

    private Node buildSideControls() { // constructing VBox with theme combo and wrap checkbox
        VBox v = new VBox(10); // vertical container with spacing
        v.setPadding(new Insets(8)); // applying padding for consistent look
        ComboBox<String> theme = new ComboBox<>(); // combo for theme choice
        theme.getItems().addAll("Light", "Dark"); // add two themes
        theme.setPromptText("Choose theme"); // show prompt when empty
        theme.valueProperty().addListener((obs, oldV, newV) -> { // apply theme on change
            String css = newV != null && newV.equals("Dark") ? "/styles/dark.css" : "/styles/light.css";
            v.getScene().getStylesheets().setAll(getClass().getResource(css).toExternalForm());
        });
        CheckBox wrap = new CheckBox("Wrap notes"); // checkbox to toggle wrap
        wrap.selectedProperty().addListener((o, a, b) -> notesArea.setWrapText(b)); // enable or disable wrapping
        v.getChildren().addAll(new Label("Theme"), theme, wrap); // add controls neatly
        return v; // return sidebar
    }

    private Node buildBottomArea() { // assemble FlowPane with auto-wrapping buttons plus notes area
        VBox box = new VBox(8); // container that stacks flow and text area
        FlowPane flow = new FlowPane(8, 8); // flow pane that wraps children
        for (int i = 1; i <= 8; i++) { // generate a few sample buttons
            Button b = new Button("Action " + i); // create an action button
            b.setOnAction(e -> notesArea.appendText("Clicked: " + b.getText() + System.lineSeparator())); // log click
                                                                                                          // in notes
            flow.getChildren().add(b); // add button to flow
        }
        notesArea.setPromptText("Notes appear here. Toggle wrapping with the checkbox."); // guide the user
        notesArea.setPrefRowCount(3); // make the text area compact
        box.getChildren().addAll(flow, notesArea); // add flow and notes to container
        return box; // return bottom area
    }

    private Node buildGridForm() { // create small GridPane form
        GridPane grid = new GridPane(); // grid for tiny form
        grid.setHgap(8); // set horizontal gap
        grid.setVgap(8); // set vertical gap
        grid.setPadding(new Insets(10)); // set padding around grid
        Label l1 = new Label("First name"); // label for first name
        TextField t1 = new TextField(); // input for first name
        Label l2 = new Label("Last name"); // label for last name
        TextField t2 = new TextField(); // input for last name
        Label l3 = new Label("Email"); // label for email
        TextField t3 = new TextField(); // input for email
        Label l4 = new Label("Phone"); // label for phone
        TextField t4 = new TextField(); // input for phone
        Button submit = new Button("Submit"); // button to submit form
        submit.setOnAction(e -> System.out
                .println("Form => " + t1.getText() + ", " + t2.getText() + ", " + t3.getText() + ", " + t4.getText()));
        grid.addRow(0, l1, t1); // add first row to grid
        grid.addRow(1, l2, t2); // add second row to grid
        grid.addRow(2, l3, t3); // add third row to grid
        grid.addRow(3, l4, t4); // add fourth row to grid
        grid.add(submit, 1, 4); // place submit button aligned under fields
        grid.setBorder(new Border(new BorderStroke(javafx.scene.paint.Color.LIGHTGRAY, BorderStrokeStyle.SOLID,
                new CornerRadii(4), BorderWidths.DEFAULT))); // add a subtle border
        return grid; // return grid form
    }
}