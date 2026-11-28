package app.controller;

import app.Capas;
import app.Navegador;
import app.Sessao;
import app.Ui;
import app.dao.GeneroDAO;
import app.dao.JogoDAO;
import app.dao.PlataformaDAO;
import app.modelo.Genero;
import app.modelo.Jogo;
import app.modelo.Plataforma;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.List;

/** Catálogo: cards de jogos com busca por nome e filtros de gênero, plataforma e promoção. */
public class CatalogoController extends TelaBase {

    @FXML private Button btnNovoJogo;
    @FXML private TextField txtBusca;
    @FXML private ComboBox<Genero> cbGenero;
    @FXML private ComboBox<Plataforma> cbPlataforma;
    @FXML private CheckBox chkPromocao;
    @FXML private FlowPane flowJogos;

    // Itens "Todos": id 0 = sem filtro
    private final Genero todosGeneros = new Genero(0, "Todos os gêneros");
    private final Plataforma todasPlataformas = new Plataforma(0, "Todas as plataformas");

    private final JogoDAO jogoDAO = new JogoDAO();

    @FXML
    private void initialize() {
        if (!prepararTela()) return;
        boolean admin = Sessao.getUsuario().isAdmin();
        btnNovoJogo.setVisible(admin);
        btnNovoJogo.setManaged(admin);

        carregarFiltros();

        txtBusca.textProperty().addListener((obs, antigo, novo) -> carregarJogos());
        cbGenero.valueProperty().addListener((obs, antigo, novo) -> carregarJogos());
        cbPlataforma.valueProperty().addListener((obs, antigo, novo) -> carregarJogos());
        chkPromocao.selectedProperty().addListener((obs, antigo, novo) -> carregarJogos());

        carregarJogos();
    }

    /** Combos de gênero e plataforma vêm das tabelas GENERO e PLATAFORMA. */
    private void carregarFiltros() {
        try {
            cbGenero.getItems().add(todosGeneros);
            cbGenero.getItems().addAll(new GeneroDAO().listarTodos());
            cbPlataforma.getItems().add(todasPlataformas);
            cbPlataforma.getItems().addAll(new PlataformaDAO().listarTodas());
        } catch (SQLException e) {
            mostrarMensagem("Não foi possível carregar os filtros: " + Ui.mensagem(e));
        }
    }

    private void carregarJogos() {
        Genero g = cbGenero.getValue();
        Plataforma p = cbPlataforma.getValue();
        Integer idGenero = (g == null || g.getId() == 0) ? null : g.getId();
        Integer idPlataforma = (p == null || p.getId() == 0) ? null : p.getId();

        flowJogos.getChildren().clear();
        try {
            List<Jogo> jogos = jogoDAO.listar(txtBusca.getText(), idGenero, idPlataforma, chkPromocao.isSelected());
            if (jogos.isEmpty()) {
                mostrarMensagem("Nenhum jogo encontrado.");
                return;
            }
            for (Jogo j : jogos) flowJogos.getChildren().add(criarCard(j));
        } catch (SQLException e) {
            mostrarMensagem("Não foi possível carregar os jogos: " + Ui.mensagem(e));
        }
    }

    private void mostrarMensagem(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("muted");
        l.setWrapText(true);
        l.setMaxWidth(760);
        flowJogos.getChildren().add(l);
    }

    /** Monta o card com a mesma estrutura e as mesmas classes de estilo do FXML original. */
    private VBox criarCard(Jogo j) {
        VBox card = new VBox();
        card.getStyleClass().add("game-card");
        card.setPrefSize(210, 330);

        StackPane capa = new StackPane();
        capa.getStyleClass().add("game-cover");
        capa.setAlignment(Pos.TOP_LEFT);
        capa.setPrefHeight(225);
        capa.setMinHeight(225);
        capa.setMaxHeight(225);
        capa.getChildren().add(Capas.criarView(j.getCapa(), 210, 225, 20));
        if (j.isEmPromocao()) {
            Label promo = new Label("PROMOÇÃO");
            promo.getStyleClass().add("badge-promo");
            StackPane.setMargin(promo, new Insets(10, 0, 0, 10));
            capa.getChildren().add(promo);
        }

        VBox info = new VBox(4);
        info.setPadding(new Insets(12, 14, 12, 14));
        Label titulo = new Label(j.getNome());
        titulo.getStyleClass().add("game-title");
        titulo.setMaxWidth(182);
        Label meta = new Label(j.getPlataformasResumo());
        meta.getStyleClass().add("game-meta");
        meta.setMaxWidth(182);
        Label preco = new Label(Ui.preco(j.getPreco()));
        preco.getStyleClass().add("game-price");
        Label nota = new Label(Ui.notaEstrela(j.getNotaMedia()));
        nota.getStyleClass().add("game-rating");
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox linha = new HBox(preco, espaco, nota);
        linha.setAlignment(Pos.CENTER_LEFT);
        info.getChildren().addAll(titulo, meta, linha);

        card.getChildren().addAll(capa, info);
        card.setOnMouseClicked(e -> {
            Sessao.setJogoSelecionadoId(j.getId());
            Navegador.ir("DetalheJogo");
        });
        return card;
    }
}
