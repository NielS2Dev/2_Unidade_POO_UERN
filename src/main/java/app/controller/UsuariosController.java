package app.controller;

public package app.controller;

import app.Navegador;
import app.Sessao;
import app.Ui;
import app.dao.UsuarioDAO;
import app.modelo.Usuario;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UsuariosController extends TelaBase {

    @FXML private TextField txtBusca;
    @FXML private Label lblTotalUsuarios;
    @FXML private TableView<Usuario> tbUsuarios;
    @FXML private TableColumn<Usuario, Number> colId;
    @FXML private TableColumn<Usuario, String> colNome;
    @FXML private TableColumn<Usuario, String> colNick;
    @FXML private TableColumn<Usuario, String> colEmail;
    @FXML private TableColumn<Usuario, String> colNivel;

    @FXML private Label lblDetalheNome;
    @FXML private Label lblDetalheEmail;
    @FXML private Label lblDetalheNivel;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private List<Usuario> todosUsuarios = new ArrayList<>();

    @FXML
    public void initialize() {
        if (!prepararTela()) return;

        // Bloqueio extra: se não for ADMIN, redireciona para o catálogo
        if (!Sessao.getUsuario().isAdmin()) {
            Navegador.ir("Catalogo");
            return;
        }

        configurarColunas();
        carregarUsuarios();

        // Filtro em tempo real ao digitar na busca
        txtBusca.textProperty().addListener((obs, antigo, novo) -> filtrar(novo));

        // Atualiza o painel inferior ao selecionar uma linha na tabela
        tbUsuarios.getSelectionModel().selectedItemProperty().addListener((obs, antigo, selecionado) -> {
            if (selecionado != null) {
                lblDetalheNome.setText("#" + selecionado.getId() + " — " + selecionado.getNomeCompleto() + " (@" + selecionado.getNick() + ")");
                lblDetalheEmail.setText("E-mail: " + selecionado.getEmail());
                lblDetalheNivel.setText(selecionado.isAdmin() ? "ADMINISTRADOR (ADMIN)" : "MEMBRO (USER)");
            }
        });
    }

    private void configurarColunas() {
        colId.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getId()));
        colNome.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNomeCompleto()));
        colNick.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNick()));
        colEmail.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEmail()));
        colNivel.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().isAdmin() ? "ADM (ADMIN)" : "Membro (USER)"
        ));
    }

    private void carregarUsuarios() {
        try {
            todosUsuarios = usuarioDAO.listarTodos();
            atualizarTabela(todosUsuarios);
        } catch (SQLException e) {
            e.printStackTrace();
            Ui.erro("Erro ao carregar usuários: " + e.getMessage());
        }
    }

    private void filtrar(String termo) {
        if (termo == null || termo.isBlank()) {
            atualizarTabela(todosUsuarios);
            return;
        }
        String busca = termo.toLowerCase().trim();
        List<Usuario> filtrados = new ArrayList<>();
        for (Usuario u : todosUsuarios) {
            boolean bateNome = u.getNomeCompleto() != null && u.getNomeCompleto().toLowerCase().contains(busca);
            boolean bateNick = u.getNick() != null && u.getNick().toLowerCase().contains(busca);
            boolean bateEmail = u.getEmail() != null && u.getEmail().toLowerCase().contains(busca);
            if (bateNome || bateNick || bateEmail) {
                filtrados.add(u);
            }
        }
        atualizarTabela(filtrados);
    }

    private void atualizarTabela(List<Usuario> lista) {
        ObservableList<Usuario> dados = FXCollections.observableArrayList(lista);
        tbUsuarios.setItems(dados);
        lblTotalUsuarios.setText(lista.size() + (lista.size() == 1 ? " usuário" : " usuários"));
    }
} {
    
}
