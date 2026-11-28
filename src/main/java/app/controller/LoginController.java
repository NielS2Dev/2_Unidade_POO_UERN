package app.controller;

import app.Navegador;
import app.Sessao;
import app.Ui;
import app.dao.UsuarioDAO;
import app.modelo.Usuario;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.prefs.Preferences;

/** Tela de login: e-mail ou nick + senha. Com os campos vazios, entra como visitante. */
public class LoginController {

    private static final String CHAVE_LOGIN = "ultimoLogin";

    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtSenha;
    @FXML private CheckBox chkLembrar;
    @FXML private Hyperlink lnkEsqueci;
    @FXML private Hyperlink lnkCadastro;
    @FXML private Label lblErro;
    @FXML private Button btnEntrar;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final Preferences prefs = Preferences.userNodeForPackage(LoginController.class);

    @FXML
    private void initialize() {
        // "Lembrar da Conta": guarda só o login (nunca a senha)
        String lembrado = prefs.get(CHAVE_LOGIN, "");
        if (!lembrado.isEmpty()) {
            txtUsuario.setText(lembrado);
            chkLembrar.setSelected(true);
        }
    }

    @FXML
    private void entrar() {
        Ui.esconderErro(lblErro);
        String login = txtUsuario.getText() == null ? "" : txtUsuario.getText().trim();
        String senha = txtSenha.getText() == null ? "" : txtSenha.getText();

        // Sem digitar nada: entra como visitante (só navega, não avalia nem escreve)
        if (login.isEmpty() && senha.isEmpty()) {
            Sessao.entrar(Usuario.visitante());
            Navegador.ir("Catalogo");
            return;
        }
        if (login.isEmpty() || senha.isEmpty()) {
            Ui.mostrarErro(lblErro, "Informe usuário e senha (ou deixe os dois vazios para entrar como visitante).");
            return;
        }
        try {
            Usuario u = usuarioDAO.autenticar(login, senha);
            if (u == null) {
                Ui.mostrarErro(lblErro, "Usuário ou senha inválidos");
                return;
            }
            if (chkLembrar.isSelected()) prefs.put(CHAVE_LOGIN, login);
            else prefs.remove(CHAVE_LOGIN);
            Sessao.entrar(u);
            Navegador.ir("Catalogo");
        } catch (SQLException e) {
            Ui.mostrarErro(lblErro, Ui.mensagem(e));
        }
    }

    @FXML private void esqueciSenha() { Ui.info("Recuperação de senha ainda não implementada."); }

    @FXML private void irCadastro() { Navegador.ir("Cadastro"); }
}
