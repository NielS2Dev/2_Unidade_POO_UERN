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
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Cadastro de jogo (só ADMIN): grava JOGO, JOGO_GENERO e JOGO_PLATAFORMA em uma transação. */
public class CadastrarJogoController extends TelaBase {

    private static final BigDecimal PRECO_MAXIMO = new BigDecimal("99999999.99");   // DECIMAL(10,2)

    @FXML private TextField txtNome;
    @FXML private TextField txtPreco;
    @FXML private TextArea txtResumo;
    @FXML private Button btnEscolherCapa;
    @FXML private Label lblCapa;
    @FXML private FlowPane flowGeneros;
    @FXML private FlowPane flowPlataformas;
    @FXML private Label lblErro;
    @FXML private Button btnCancelar;
    @FXML private Button btnSalvarJogo;

    private final JogoDAO jogoDAO = new JogoDAO();
    private File arquivoCapa;

    @FXML
    private void initialize() {
        if (!prepararTela()) return;
        if (!Sessao.getUsuario().isAdmin()) {                 // só ADMIN cadastra jogos
            Platform.runLater(() -> Navegador.ir("Catalogo"));
            return;
        }
        carregarOpcoes();
    }

    /** Checkboxes de gêneros e plataformas gerados a partir das tabelas do banco. */
    private void carregarOpcoes() {
        try {
            for (Genero g : new GeneroDAO().listarTodos()) {
                CheckBox cb = new CheckBox(g.getNome());
                cb.setUserData(g.getId());
                flowGeneros.getChildren().add(cb);
            }
            for (Plataforma p : new PlataformaDAO().listarTodas()) {
                CheckBox cb = new CheckBox(p.getNome());
                cb.setUserData(p.getId());
                flowPlataformas.getChildren().add(cb);
            }
        } catch (SQLException e) {
            Ui.mostrarErro(lblErro, Ui.mensagem(e));
        }
    }

    @FXML
    private void escolherCapa() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Escolher capa do jogo");
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"));
        File f = fc.showOpenDialog(Navegador.getStage());
        if (f != null) {
            arquivoCapa = f;
            lblCapa.setText(f.getName());
        }
    }

    @FXML
    private void salvarJogo() {
        Ui.esconderErro(lblErro);

        String nome = txtNome.getText() == null ? "" : txtNome.getText().trim();
        if (nome.isEmpty()) { Ui.mostrarErro(lblErro, "O nome do jogo é obrigatório."); return; }
        if (nome.length() > 150) { Ui.mostrarErro(lblErro, "O nome pode ter no máximo 150 caracteres."); return; }

        BigDecimal preco = lerPreco(txtPreco.getText());
        if (preco == null) return;

        List<Integer> generos = marcados(flowGeneros);
        List<Integer> plataformas = marcados(flowPlataformas);
        if (generos.isEmpty()) { Ui.mostrarErro(lblErro, "Escolha pelo menos um gênero."); return; }
        if (plataformas.isEmpty()) { Ui.mostrarErro(lblErro, "Escolha pelo menos uma plataforma."); return; }

        // 1) copia a capa para a pasta capas/ (guarda só o nome do arquivo)
        String nomeCapa = null;
        if (arquivoCapa != null) {
            try {
                nomeCapa = Capas.importar(arquivoCapa);
            } catch (IOException e) {
                Ui.mostrarErro(lblErro, "Não foi possível copiar a capa: " + e.getMessage());
                return;
            }
        }

        // 2) grava no banco (transação)
        Jogo j = new Jogo();
        j.setNome(nome);
        j.setPreco(preco);
        j.setCapa(nomeCapa);
        String resumo = txtResumo.getText() == null ? "" : txtResumo.getText().trim();
        j.setResumo(resumo.isEmpty() ? null : resumo);
        try {
            jogoDAO.inserir(j, generos, plataformas);
        } catch (SQLException e) {
            if (nomeCapa != null) Capas.apagar(nomeCapa);     // desfaz a cópia da capa
            Ui.mostrarErro(lblErro, Ui.mensagem(e));
            return;
        }
        Ui.info("Jogo \"" + nome + "\" cadastrado com sucesso!");
        Navegador.ir("Catalogo");
    }

    /** Converte o preço aceitando vírgula ("67,90") e separador de milhar ("1.234,56"). */
    private BigDecimal lerPreco(String texto) {
        String t = texto == null ? "" : texto.trim().replace("R$", "").replace(" ", "");
        if (t.isEmpty()) {
            Ui.mostrarErro(lblErro, "Informe o preço (use 0 para jogo gratuito).");
            return null;
        }
        if (t.contains(",")) t = t.replace(".", "").replace(",", ".");
        BigDecimal valor;
        try {
            valor = new BigDecimal(t);
        } catch (NumberFormatException e) {
            Ui.mostrarErro(lblErro, "Preço inválido. Use apenas números, por exemplo 67,90.");
            return null;
        }
        if (valor.signum() < 0) { Ui.mostrarErro(lblErro, "O preço não pode ser negativo."); return null; }
        if (valor.stripTrailingZeros().scale() > 2) {
            Ui.mostrarErro(lblErro, "O preço deve ter no máximo 2 casas decimais.");
            return null;
        }
        if (valor.compareTo(PRECO_MAXIMO) > 0) { Ui.mostrarErro(lblErro, "Preço alto demais."); return null; }
        return valor.setScale(2);
    }

    private List<Integer> marcados(FlowPane painel) {
        List<Integer> ids = new ArrayList<>();
        for (Node n : painel.getChildren()) {
            if (n instanceof CheckBox && ((CheckBox) n).isSelected()) ids.add((Integer) n.getUserData());
        }
        return ids;
    }
}
