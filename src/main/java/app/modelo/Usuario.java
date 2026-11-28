package app.modelo;

/** Tabela USUARIO. */
public class Usuario {
    private int id;
    private String email;
    private String senha;
    private String nivelAcesso;   // 'ADMIN' ou 'USER' (valores do ENUM)
    private String nomeCompleto;
    private String nick;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public String getNivelAcesso() { return nivelAcesso; }
    public void setNivelAcesso(String nivelAcesso) { this.nivelAcesso = nivelAcesso; }
    public String getNomeCompleto() { return nomeCompleto; }
    public void setNomeCompleto(String nomeCompleto) { this.nomeCompleto = nomeCompleto; }
    public String getNick() { return nick; }
    public void setNick(String nick) { this.nick = nick; }

    public boolean isAdmin() { return "ADMIN".equals(nivelAcesso); }

    /** Cria o usuário "Visitante" (entrou sem conta; não existe no banco, id 0). */
    public static Usuario visitante() {
        Usuario u = new Usuario();
        u.setId(0);
        u.setNick("Visitante");
        u.setNomeCompleto("Visitante");
        u.setNivelAcesso("USER");
        return u;
    }

    public boolean isVisitante() { return id == 0; }

    /** Texto mostrado na tela: ADMIN -> "ADM", USER -> "Membro", sem conta -> "Visitante". */
    public String getNivelExibicao() {
        if (isVisitante()) return "Visitante";
        return isAdmin() ? "ADM" : "Membro";
    }
}
