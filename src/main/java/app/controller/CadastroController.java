package app.controller;

import app.Navegador;
import app.Ui;
import app.dao.UsuarioDAO;
import app.modelo.Usuario;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.regex.Pattern;

/** Tela de cadastro de usuário (nível USER). */
public class CadastroController {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    @FXML private TextField txtNomeCompleto;
    @FXML private TextField txtNick;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtSenha;
    @FXML private Button btnEscolherFoto;
    @FXML private Label lblArquivo;
    @FXML private Label lblErro;
    @FXML private Button btnCriarConta;
    @FXML private Hyperlink lnkEntrar;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    private void initialize() {
        // O banco não tem coluna para foto de perfil, então o recurso fica desativado.
        btnEscolherFoto.setDisable(true);
        lblArquivo.setText("indisponível");
    }

    @FXML private void escolherFoto() { Ui.info("O banco de dados não possui campo para foto de perfil."); }

    @FXML
    private void criarConta() {
        Ui.esconderErro(lblErro);
        String nome = txtNomeCompleto.getText() == null ? "" : txtNomeCompleto.getText().trim();
        String nick = txtNick.getText() == null ? "" : txtNick.getText().trim();
        String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();
        String senha = txtSenha.getText() == null ? "" : txtSenha.getText();

        String erro = validar(nome, nick, email, senha);
        if (erro != null) {
            Ui.mostrarErro(lblErro, erro);
            return;
        }
        try {
            if (usuarioDAO.existeEmail(email)) {
                Ui.mostrarErro(lblErro, "Este e-mail já está cadastrado.");
                return;
            }
            if (usuarioDAO.existeNick(nick)) {
                Ui.mostrarErro(lblErro, "Este nick já está em uso. Escolha outro.");
                return;
            }
            if (usuarioDAO.existeNomeCompleto(nome)) {
                Ui.mostrarErro(lblErro, "Já existe um usuário cadastrado com este nome completo.");
                return;
            }
            Usuario u = new Usuario();
            u.setNomeCompleto(nome);
            u.setNick(nick);
            u.setEmail(email);
            u.setSenha(senha);           // texto puro, como o banco já funciona
            usuarioDAO.inserir(u);
            Ui.info("Conta criada com sucesso! Faça login para continuar.");
            Navegador.ir("Login");
        } catch (SQLException e) {
            Ui.mostrarErro(lblErro, Ui.mensagem(e));
        }
    }

    private String validar(String nome, String nick, String email, String senha) {
        if (nome.isEmpty() || nick.isEmpty() || email.isEmpty() || senha.isEmpty()) {
            return "Preencha todos os campos.";
        }
        if (nome.length() > 150) return "O nome completo pode ter no máximo 150 caracteres.";
        if (nick.length() > 50) return "O nick pode ter no máximo 50 caracteres.";
        if (nick.contains(" ")) return "O nick não pode conter espaços.";
        if (email.length() > 150) return "O e-mail pode ter no máximo 150 caracteres.";
        if (!EMAIL.matcher(email).matches()) return "Informe um e-mail válido.";
        if (senha.length() < 4) return "A senha deve ter pelo menos 4 caracteres.";
        if (senha.length() > 255) return "A senha pode ter no máximo 255 caracteres.";
        return null;
    }

    @FXML private void irLogin() { Navegador.ir("Login"); }
}
