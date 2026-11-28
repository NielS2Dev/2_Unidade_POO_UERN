package app.controller;

import app.Navegador;
import app.Sessao;
import app.modelo.Usuario;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

/**
 * Parte comum das telas com barra lateral (Catálogo, Detalhe, Cadastrar jogo,
 * Minhas reviews e Minhas avaliações): navegação, cabeçalho com o usuário e
 * visibilidade do botão "Cadastrar jogo" (só ADMIN).
 */
public abstract class TelaBase {

    @FXML protected Label lblNick;
    @FXML protected Label lblNivel;
    @FXML protected Label lblInicial;
    @FXML protected Button btnCadastrar;

    /** Preenche o cabeçalho. Retorna false (e volta ao Login) se não houver usuário logado. */
    protected boolean prepararTela() {
        Usuario u = Sessao.getUsuario();
        if (u == null) {
            Platform.runLater(() -> Navegador.ir("Login"));
            return false;
        }
        lblNick.setText(u.getNick());
        lblNivel.setText(u.getNivelExibicao());                  // ADM ou Membro
        String nick = u.getNick();
        lblInicial.setText(nick == null || nick.isEmpty() ? "?" : nick.substring(0, 1).toUpperCase());
        btnCadastrar.setVisible(u.isAdmin());
        btnCadastrar.setManaged(u.isAdmin());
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

    @FXML protected void sair() {
        Sessao.sair();
        Navegador.ir("Login");
    }
}
