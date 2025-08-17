module fxministudio {
    requires javafx.controls; // importing core JavaFX controls
    requires javafx.graphics; // importing shapes and scene graph

    exports fxministudio; // exporting main package
    exports fxministudio.clock; // exporting clock component package
}