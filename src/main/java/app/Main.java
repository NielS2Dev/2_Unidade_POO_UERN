package app;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.util.Duration;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        // Qualquer erro inesperado vira um aviso na tela, em vez de derrubar o programa
        Thread.currentThread().setUncaughtExceptionHandler((t, e) -> {
            e.printStackTrace();
            Ui.erro("Ocorreu um erro inesperado: " + e.getMessage());
        });

        stage.setTitle("NGameCritics");
        stage.setResizable(false);          // janela fixa 1280x720
        Navegador.init(stage);
        Navegador.ir("Splash");
        stage.show();
        stage.sizeToScene();                // garante o tamanho certo já na primeira exibição
        stage.centerOnScreen();

        PauseTransition espera = new PauseTransition(Duration.seconds(5));
        espera.setOnFinished(e -> Navegador.ir("Login"));
        espera.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
