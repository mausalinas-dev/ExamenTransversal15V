package cl.duoc.fabricacionestome;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    private static Stage escenarioPrincipal;

    @Override
    public void start(Stage stage) throws IOException {
        escenarioPrincipal = stage;
        cambiarVista("main-view.fxml");
        stage.setTitle("Fabricaciones Tomé");
        stage.show();
    }
    
    public static void cambiarVista(String archivoFXML) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/" + archivoFXML));
        Scene scene = new Scene(loader.load());
        escenarioPrincipal.setScene(scene);
        escenarioPrincipal.sizeToScene();
        escenarioPrincipal.centerOnScreen();
    }
}