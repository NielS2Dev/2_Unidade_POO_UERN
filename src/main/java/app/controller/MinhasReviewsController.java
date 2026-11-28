package app.controller;

import app.Sessao;
import app.Ui;
import app.dao.ReviewDAO;
import app.modelo.Review;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.sql.SQLException;

/** Minhas reviews: listar, editar e excluir somente as do usuário logado. */
public class MinhasReviewsController extends TelaBase {

    @FXML private TableView<Review> tbReviews;
    @FXML private Button btnEditarReview;
    @FXML private Button btnExcluirReview;

    private final ReviewDAO reviewDAO = new ReviewDAO();

    @SuppressWarnings("unchecked")
    @FXML
    private void initialize() {
        if (!prepararTela()) return;

        // As colunas já existem no FXML (Jogo, Título, Data), nesta ordem
        TableColumn<Review, String> colJogo = (TableColumn<Review, String>) tbReviews.getColumns().get(0);
        TableColumn<Review, String> colTitulo = (TableColumn<Review, String>) tbReviews.getColumns().get(1);
        TableColumn<Review, String> colData = (TableColumn<Review, String>) tbReviews.getColumns().get(2);
        colJogo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomeJogo()));
        colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colData.setCellValueFactory(c -> new SimpleStringProperty(Ui.data(c.getValue().getData())));
        tbReviews.setPlaceholder(new javafx.scene.control.Label("Você ainda não escreveu nenhuma review."));

        carregar();
    }

    private void carregar() {
        try {
            tbReviews.getItems().setAll(reviewDAO.listarPorUsuario(Sessao.getUsuario().getId()));
        } catch (SQLException e) {
            Ui.erro(e);
        }
    }

    private Review selecionada() {
        Review r = tbReviews.getSelectionModel().getSelectedItem();
        if (r == null) Ui.info("Selecione uma review na tabela.");
        return r;
    }

    @FXML
    private void editarReview() {
        Review r = selecionada();
        if (r == null) return;

        TextField txtTitulo = new TextField(r.getTitulo());
        TextArea txtTexto = new TextArea(r.getTexto());
        txtTexto.setWrapText(true);
        txtTexto.setPrefRowCount(8);
        txtTexto.setPrefWidth(460);

        ButtonType salvar = new ButtonType("Salvar", ButtonBar.ButtonData.OK_DONE);
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.initOwner(app.Navegador.getStage());
        dialogo.setTitle("Editar review");
        dialogo.setHeaderText("Jogo: " + r.getNomeJogo());
        dialogo.getDialogPane().setContent(new VBox(8, txtTitulo, txtTexto));
        dialogo.getDialogPane().getButtonTypes().addAll(salvar,
                new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE));

        if (dialogo.showAndWait().orElse(null) != salvar) return;

        String titulo = txtTitulo.getText() == null ? "" : txtTitulo.getText().trim();
        String texto = txtTexto.getText() == null ? "" : txtTexto.getText().trim();
        if (titulo.isEmpty() || texto.isEmpty()) { Ui.erro("Preencha o título e o texto da review."); return; }
        if (titulo.length() > 150) { Ui.erro("O título pode ter no máximo 150 caracteres."); return; }

        r.setTitulo(titulo);
        r.setTexto(texto);
        try {
            if (!reviewDAO.atualizar(r, Sessao.getUsuario().getId())) {
                Ui.erro("Não foi possível editar: esta review não é sua ou não existe mais.");
            }
            carregar();
        } catch (SQLException e) {
            Ui.erro(e);
        }
    }

    @FXML
    private void excluirReview() {
        Review r = selecionada();
        if (r == null) return;
        if (!Ui.confirmar("Excluir a review \"" + r.getTitulo() + "\"?\nOs comentários dela também serão apagados.",
                "Excluir")) return;
        try {
            if (!reviewDAO.excluir(r.getId(), Sessao.getUsuario().getId())) {
                Ui.erro("Não foi possível excluir: esta review não é sua ou não existe mais.");
            }
            carregar();
        } catch (SQLException e) {
            Ui.erro(e);
        }
    }
}
