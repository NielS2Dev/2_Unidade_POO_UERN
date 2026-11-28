package app.controller;

import app.Navegador;
import app.Sessao;
import app.modelo.Usuario;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public abstract class TelaBase {

    @FXML protected Label lblNick;
    @FXML protected Label lblNivel;
    @FXML protected Label lblInicial;
    @FXML protected Button btnCadastrar;
    @FXML protected Button btnUsuarios;

    /** Preenche o cabeçalho. Retorna false (e volta ao Login) se não houver usuário logado. */
    protected boolean prepararTela() {
        Usuario u = Sessao.getUsuario();
        if (u == null) {
            Platform.runLater(() -> Navegador.ir("Login"));
            return false;
        }
        lblNick.setText(u.getNick());
        lblNivel.setText(u.getNivelExibicao());
        String nick = u.getNick();
        lblInicial.setText(nick == null || nick.isEmpty() ? "?" : nick.substring(0, 1).toUpperCase());

        boolean admin = u.isAdmin();
        btnCadastrar.setVisible(admin);
        btnCadastrar.setManaged(admin);

        if (btnUsuarios != null) {
            btnUsuarios.setVisible(admin);
            btnUsuarios.setManaged(admin);
        }
        return true;
    }

    // ---------- Navegação (barra lateral) ----------
    @FXML protected void irCatalogo()         { Navegador.ir("Catalogo"); }
    @FXML protected void irMinhasReviews()    { Navegador.ir("MinhasReviews"); }
    @FXML protected void irMinhasAvaliacoes() { Navegador.ir("MinhasAvaliacoes"); }

    @FXML protected void irCadastrarJogo() {
        Usuario u = Sessao.getUsuario();
        if (u != null && u.isAdmin()) Navegador.ir("CadastrarJogo");
    }

    @FXML protected void irUsuarios() {
        Usuario u = Sessao.getUsuario();
        if (u != null && u.isAdmin()) Navegador.ir("Usuarios");
    }

    @FXML protected void sair() {
        Sessao.sair();
        Navegador.ir("Login");
    }
}