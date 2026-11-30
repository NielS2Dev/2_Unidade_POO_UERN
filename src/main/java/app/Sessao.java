package app;

import app.modelo.Usuario;

public final class Sessao {
    private static Usuario usuario;
    private static Integer jogoSelecionadoId;

    private Sessao() { }

    public static Usuario getUsuario() { return usuario; }
    public static void entrar(Usuario u) { usuario = u; }

    public static Integer getJogoSelecionadoId() { return jogoSelecionadoId; }
    public static void setJogoSelecionadoId(Integer id) { jogoSelecionadoId = id; }

    public static void sair() {
        usuario = null;
        jogoSelecionadoId = null;
    }
}
