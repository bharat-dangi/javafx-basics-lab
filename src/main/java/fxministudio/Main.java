package fxministudio;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import java.io.InputStream;

public class Main extends Application { // main entry point class
    @Override
    public void start(Stage primaryStage) { // creates and shows UI
        BorderPane root = new BorderPane(); // using BorderPane as top level
        MenuBar menuBar = buildMenuBar(primaryStage); // creating app menu
        TabPane tabs = new TabPane(); // container for assignment tabs
        tabs.getTabs().add(new Tab("Layout Playground", new LayoutPlaygroundTab().getContent())); // adding layout demo
                                                                                                  // tab
        tabs.getTabs().add(new Tab("Graphics & Binding", new GraphicsBindingTab().getContent())); // adding graphics tab
        tabs.getTabs().add(new Tab("Clock Widget", new ClockTab().getContent())); // adding reusable clock tab
        root.setTop(menuBar); // placing menu on top
        root.setCenter(tabs); // placing tabs in center
        Scene scene = new Scene(root, 1000, 700); // creating scene with sensible size
        scene.getStylesheets().addAll( // attaching default light theme
                getClass().getResource("/styles/light.css").toExternalForm()); // loading CSS from classpath
        primaryStage.setTitle("FX Mini Studio"); // set window title
        primaryStage.setMinWidth(800); // enforcing minimum width for usability
        primaryStage.setMinHeight(600); // enforcing minimum height for usability
        setAppIcon(primaryStage); // set a small icon if available
        primaryStage.setScene(scene); // attaching scene to stage
        primaryStage.show(); // display main window
    }

    private void setAppIcon(Stage stage) { // small helper to set icon
        try (InputStream in = getClass().getResourceAsStream("/images/bharat.jpeg")) { // open image from resources
            if (in != null)
                stage.getIcons().add(new Image(in)); // set icon when present
        } catch (Exception ignored) {
            /* ignore missing icon gracefully */ } // swallow if icon missing
    }

    private MenuBar buildMenuBar(Stage owner) { // construct app menu bar
        Menu file = new Menu("File"); // file menu container
        MenuItem exit = new MenuItem("Exit"); // exit menu item
        exit.setOnAction(e -> owner.close()); // close app on exit
        file.getItems().add(exit); // add exit item to file

        Menu help = new Menu("Help"); // help menu container
        MenuItem about = new MenuItem("About"); // about menu item
        about.setOnAction(e -> showAbout(owner)); // show about dialog
        help.getItems().add(about); // add about to help

        MenuBar bar = new MenuBar(file, help); // assemble menu bar
        return bar; // return configured menu

    }

    private void showAbout(Stage owner) { // display simple about window
        Alert dlg = new Alert(Alert.AlertType.INFORMATION); // use Alert for quick dialog
        dlg.initOwner(owner); // set owner to block only this window
        dlg.initModality(Modality.WINDOW_MODAL); // modal to parent window
        dlg.setTitle("About FX Mini Studio"); // set dialog title
        dlg.setHeaderText("FX Mini Studio — JavaFX Lab 1"); // set header text
        dlg.setContentText(
                "A compact studio app that showcases layouts, binding, styling, images, and a reusable analog clock component."); // set
                                                                                                                                  // content
                                                                                                                                  // text
        dlg.showAndWait(); // show dialog and wait
    }

    public static void main(String[] args) { // standard Java main
        launch(args); // launch JavaFX runtime
    }
}