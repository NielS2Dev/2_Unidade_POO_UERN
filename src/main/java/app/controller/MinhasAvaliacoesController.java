package app.controller;

import app.Navegador;
import app.Sessao;
import app.Ui;
import app.dao.AvaliacaoDAO;
import app.modelo.Avaliacao;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;

/** Minhas avaliações: listar, alterar a nota e remover somente as do usuário logado. */
public class MinhasAvaliacoesController extends TelaBase {

    @FXML private TableView<Avaliacao> tbAvaliacoes;
    @FXML private Button btnAlterarNota;
    @FXML private Button btnRemoverNota;

    private final AvaliacaoDAO avaliacaoDAO = new AvaliacaoDAO();

    @SuppressWarnings("unchecked")
    @FXML
    private void initialize() {
        if (!prepararTela()) return;

        // Colunas do FXML: Jogo e Nota (escala 0-10)
        TableColumn<Avaliacao, String> colJogo = (TableColumn<Avaliacao, String>) tbAvaliacoes.getColumns().get(0);
        TableColumn<Avaliacao, String> colNota = (TableColumn<Avaliacao, String>) tbAvaliacoes.getColumns().get(1);
        colJogo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomeJogo()));
        colNota.setCellValueFactory(c -> new SimpleStringProperty(Ui.notaEstrela(c.getValue().getNota())));
        tbAvaliacoes.setPlaceholder(new Label("Você ainda não avaliou nenhum jogo."));

        carregar();
    }

    private void carregar() {
        try {
            tbAvaliacoes.getItems().setAll(avaliacaoDAO.listarPorUsuario(Sessao.getUsuario().getId()));
        } catch (SQLException e) {
            Ui.erro(e);
        }
    }

    private Avaliacao selecionada() {
        Avaliacao a = tbAvaliacoes.getSelectionModel().getSelectedItem();
        if (a == null) Ui.info("Selecione uma avaliação na tabela.");
        return a;
    }

    @FXML
    private void alterarNota() {
        Avaliacao a = selecionada();
        if (a == null) return;

        Slider slider = new Slider(1, 10, a.getNota().doubleValue());
        slider.setMajorTickUnit(1);
        slider.setMinorTickCount(0);
        slider.setSnapToTicks(true);
        slider.setShowTickLabels(true);
        slider.setShowTickMarks(true);
        slider.setPrefWidth(340);

        ButtonType salvar = new ButtonType("Salvar", ButtonBar.ButtonData.OK_DONE);
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.initOwner(Navegador.getStage());
        dialogo.setTitle("Alterar nota");
        dialogo.setHeaderText("Nova nota (1 a 10) para " + a.getNomeJogo());
        dialogo.getDialogPane().setContent(new VBox(8, slider));
        dialogo.getDialogPane().getButtonTypes().addAll(salvar,
                new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE));

        if (dialogo.showAndWait().orElse(null) != salvar) return;

        BigDecimal nova = BigDecimal.valueOf(slider.getValue()).setScale(2, RoundingMode.HALF_UP);
        try {
            if (!avaliacaoDAO.alterarNota(a, Sessao.getUsuario().getId(), nova)) {
                Ui.erro("Não foi possível alterar: esta avaliação não é sua ou não existe mais.");
            }
            carregar();
        } catch (SQLException e) {
            Ui.erro(e);
        }
    }

    @FXML
    private void removerNota() {
        Avaliacao a = selecionada();
        if (a == null) return;
        if (!Ui.confirmar("Remover sua avaliação de \"" + a.getNomeJogo() + "\"?", "Remover")) return;
        try {
            if (!avaliacaoDAO.remover(a, Sessao.getUsuario().getId())) {
                Ui.erro("Não foi possível remover: esta avaliação não é sua ou não existe mais.");
            }
            carregar();
        } catch (SQLException e) {
            Ui.erro(e);
        }
    }
}
