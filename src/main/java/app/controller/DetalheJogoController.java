package app.controller;

import app.Capas;
import app.Navegador;
import app.Sessao;
import app.Ui;
import app.dao.AvaliacaoDAO;
import app.dao.ComentarioDAO;
import app.dao.JogoDAO;
import app.dao.ReviewDAO;
import app.modelo.Avaliacao;
import app.modelo.Comentario;
import app.modelo.Genero;
import app.modelo.Jogo;
import app.modelo.Plataforma;
import app.modelo.Review;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

/** Detalhes do jogo: dados, avaliação (0-10), reviews da comunidade e comentários. */
public class DetalheJogoController extends TelaBase {

    @FXML private StackPane stackCapa;
    @FXML private Label lblNomeJogo;
    @FXML private Label lblPlataformas;
    @FXML private Label lblGeneros;
    @FXML private Label lblPreco;
    @FXML private Label lblNotaMedia;
    @FXML private Label lblPromocao;
    @FXML private Label lblResumo;
    @FXML private Slider sldNota;
    @FXML private Button btnAvaliar;
    @FXML private TextField txtTituloReview;
    @FXML private TextArea txtTextoReview;
    @FXML private Button btnPublicarReview;
    @FXML private VBox boxReviews;

    private final JogoDAO jogoDAO = new JogoDAO();
    private final AvaliacaoDAO avaliacaoDAO = new AvaliacaoDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final ComentarioDAO comentarioDAO = new ComentarioDAO();

    private int idJogo;

    @FXML
    private void initialize() {
        if (!prepararTela()) return;

        Integer id = Sessao.getJogoSelecionadoId();
        if (id == null) {
            Platform.runLater(() -> Navegador.ir("Catalogo"));
            return;
        }
        idJogo = id;

        boxReviews.getChildren().clear();
        if (!carregarJogo()) {
            Platform.runLater(() -> Navegador.ir("Catalogo"));
            return;
        }
        carregarMinhaNota();
        carregarReviews();
    }

    /** Preenche os dados do jogo. Retorna false se o jogo não pôde ser carregado. */
    private boolean carregarJogo() {
        try {
            Jogo j = jogoDAO.buscarPorId(idJogo);
            if (j == null) {
                Ui.erro("Este jogo não existe mais no banco de dados.");
                return false;
            }
            stackCapa.getChildren().setAll(Capas.criarView(j.getCapa(), 300, 260, 20));
            lblNomeJogo.setText(j.getNome());
            lblPlataformas.setText(j.getPlataformas().stream().map(Plataforma::getNome)
                    .collect(Collectors.joining(" • ")));
            lblGeneros.setText(j.getGeneros().stream().map(Genero::getNome)
                    .collect(Collectors.joining(" • ")));
            lblPreco.setText(Ui.preco(j.getPreco()));
            lblNotaMedia.setText(Ui.notaEstrela(j.getNotaMedia()));
            lblPromocao.setVisible(j.isEmPromocao());
            lblPromocao.setManaged(j.isEmPromocao());
            lblResumo.setText(j.getResumo() == null || j.getResumo().isBlank()
                    ? "Sem resumo disponível." : j.getResumo());
            return true;
        } catch (SQLException e) {
            Ui.erro(e);
            return false;
        }
    }

    /** Só atualiza a nota média mostrada (depois de avaliar). */
    private void atualizarNotaMedia() {
        try {
            Jogo j = jogoDAO.buscarPorId(idJogo);
            if (j != null) lblNotaMedia.setText(Ui.notaEstrela(j.getNotaMedia()));
        } catch (SQLException e) {
            Ui.erro(e);
        }
    }

    /** Visitante (sem conta) não pode interagir: mostra aviso e retorna true. */
    private boolean visitante() {
        if (!Sessao.getUsuario().isVisitante()) return false;
        Ui.info("Você entrou como visitante. Crie uma conta ou faça login para avaliar, escrever reviews e comentar.");
        return true;
    }

    /** Se o usuário já avaliou este jogo, o slider começa na nota dele. */
    private void carregarMinhaNota() {
        if (Sessao.getUsuario().isVisitante()) return;
        try {
            Avaliacao a = avaliacaoDAO.buscar(Sessao.getUsuario().getId(), idJogo);
            if (a != null) sldNota.setValue(a.getNota().doubleValue());
        } catch (SQLException e) {
            Ui.erro(e);
        }
    }

    @FXML
    private void avaliar() {
        if (visitante()) return;
        BigDecimal nota = BigDecimal.valueOf(sldNota.getValue()).setScale(2, RoundingMode.HALF_UP);
        try {
            avaliacaoDAO.salvar(Sessao.getUsuario().getId(), idJogo, nota);
            atualizarNotaMedia();
            Ui.info("Avaliação registrada: " + Ui.notaEstrela(nota));
        } catch (SQLException e) {
            Ui.erro(e);
        }
    }

    @FXML
    private void publicarReview() {
        if (visitante()) return;
        String titulo = txtTituloReview.getText() == null ? "" : txtTituloReview.getText().trim();
        String texto = txtTextoReview.getText() == null ? "" : txtTextoReview.getText().trim();
        if (titulo.isEmpty() || texto.isEmpty()) {
            Ui.erro("Preencha o título e o texto da review.");
            return;
        }
        if (titulo.length() > 150) {
            Ui.erro("O título pode ter no máximo 150 caracteres.");
            return;
        }
        Review r = new Review();
        r.setTitulo(titulo);
        r.setTexto(texto);
        r.setIdUsuario(Sessao.getUsuario().getId());
        r.setIdJogo(idJogo);
        try {
            reviewDAO.inserir(r);
            txtTituloReview.clear();
            txtTextoReview.clear();
            carregarReviews();
        } catch (SQLException e) {
            Ui.erro(e);
        }
    }

    /** Recria a lista de reviews da comunidade, cada uma com seus comentários. */
    private void carregarReviews() {
        boxReviews.getChildren().clear();
        try {
            List<Review> reviews = reviewDAO.listarPorJogo(idJogo);
            if (reviews.isEmpty()) {
                Label vazio = new Label("Ainda não há reviews para este jogo. Seja o primeiro!");
                vazio.getStyleClass().add("muted");
                boxReviews.getChildren().add(vazio);
                return;
            }
            for (Review r : reviews) boxReviews.getChildren().add(criarCardReview(r));
        } catch (SQLException e) {
            Label erro = new Label("Não foi possível carregar as reviews: " + Ui.mensagem(e));
            erro.getStyleClass().add("error-label");
            erro.setWrapText(true);
            boxReviews.getChildren().add(erro);
        }
    }

    private VBox criarCardReview(Review r) {
        VBox card = new VBox(8);
        card.getStyleClass().add("review-card");
        card.setPadding(new Insets(14, 16, 14, 16));

        Label titulo = new Label(r.getTitulo());
        titulo.getStyleClass().add("game-title");
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        Label autor = new Label("por " + r.getNickAutor() + " • " + Ui.data(r.getData()));
        autor.getStyleClass().add("game-meta");
        HBox cabecalho = new HBox(titulo, espaco, autor);
        cabecalho.setAlignment(Pos.CENTER_LEFT);

        Label texto = new Label(r.getTexto());
        texto.setWrapText(true);
        texto.getStyleClass().add("muted");

        card.getChildren().addAll(cabecalho, texto);

        if (!r.getComentarios().isEmpty()) {
            VBox comentarios = new VBox(6);
            comentarios.getStyleClass().add("comment-box");
            comentarios.setPadding(new Insets(8, 12, 8, 12));
            for (Comentario c : r.getComentarios()) {
                Label l = new Label(c.getNickAutor() + ": " + c.getTexto());
                l.setWrapText(true);
                comentarios.getChildren().add(l);
            }
            card.getChildren().add(comentarios);
        }

        TextField txtComentario = new TextField();
        txtComentario.setPromptText("comentar...");
        HBox.setHgrow(txtComentario, Priority.ALWAYS);
        Button btnComentar = new Button("Comentar");
        btnComentar.getStyleClass().add("btn-soft");
        Runnable enviar = () -> comentar(r, txtComentario);
        btnComentar.setOnAction(e -> enviar.run());
        txtComentario.setOnAction(e -> enviar.run());
        HBox linha = new HBox(8, txtComentario, btnComentar);
        card.getChildren().add(linha);
        return card;
    }

    private void comentar(Review r, TextField campo) {
        if (visitante()) return;
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isEmpty()) {
            Ui.erro("Escreva um comentário antes de enviar.");
            return;
        }
        Comentario c = new Comentario();
        c.setTexto(texto);
        c.setIdUsuario(Sessao.getUsuario().getId());
        c.setIdReview(r.getId());
        try {
            comentarioDAO.inserir(c);
            carregarReviews();
        } catch (SQLException e) {
            Ui.erro(e);
        }
    }
}
