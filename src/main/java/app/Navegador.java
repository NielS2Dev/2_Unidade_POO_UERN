package app;

import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;

public class Navegador {
    private static final double LARGURA = 1280;
    private static final double ALTURA = 720;
    private static final double ZOOM = 1.3;

    private static Stage stage;

    public static void init(Stage s) { stage = s; }

    public static Stage getStage() { return stage; }

    public static void ir(String nomeFxml) {
        try {
            Parent root = FXMLLoader.load(Navegador.class.getResource("/fxml/" + nomeFxml + ".fxml"));
            root.getTransforms().add(new Scale(ZOOM, ZOOM, 0, 0));
            Scene cena = new Scene(new Group(root), LARGURA * ZOOM, ALTURA * ZOOM, Color.web("#1E1B4B"));
            stage.setScene(cena);
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
            Ui.erro("Erro ao abrir a tela " + nomeFxml + ": " + e.getMessage());
        }
    }
}
