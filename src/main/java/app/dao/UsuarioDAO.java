package app.dao;

import app.db.Conexao;
import app.modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Acesso à tabela USUARIO. */
public class UsuarioDAO {

    private static final String COLUNAS = "idUsuario, email, senha, nivelAcesso, nomeCompleto, nick";

    /**
     * Login por e-mail OU nick. A senha é comparada exatamente como está no banco
     * (texto puro) e a comparação é feita em Java, para diferenciar maiúsculas de minúsculas.
     * Retorna null se não houver correspondência.
     */
    public Usuario autenticar(String login, String senha) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM USUARIO WHERE email = ? OR nick = ?";
        try (Connection c = Conexao.obter(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, login);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Usuario u = mapear(rs);
                    if (u.getSenha() != null && u.getSenha().equals(senha)) return u;
                }
            }
        }
        return null;
    }

    public boolean existeEmail(String email) throws SQLException {
        return existe("SELECT 1 FROM USUARIO WHERE email = ?", email);
    }

    public boolean existeNick(String nick) throws SQLException {
        return existe("SELECT 1 FROM USUARIO WHERE nick = ?", nick);
    }

    public boolean existeNomeCompleto(String nome) throws SQLException {
        return existe("SELECT 1 FROM USUARIO WHERE nomeCompleto = ?", nome);
    }

    /** Insere um novo usuário com nível USER (padrão do banco) e devolve o id gerado. */
    public int inserir(Usuario u) throws SQLException {
        String sql = "INSERT INTO USUARIO (email, senha, nivelAcesso, nomeCompleto, nick) VALUES (?, ?, 'USER', ?, ?)";
        try (Connection c = Conexao.obter();
             PreparedStatement ps = c.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getEmail());
            ps.setString(2, u.getSenha());
            ps.setString(3, u.getNomeCompleto());
            ps.setString(4, u.getNick());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private boolean existe(String sql, String valor) throws SQLException {
        try (Connection c = Conexao.obter(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, valor);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("idUsuario"));
        u.setEmail(rs.getString("email"));
        u.setSenha(rs.getString("senha"));
        u.setNivelAcesso(rs.getString("nivelAcesso"));
        u.setNomeCompleto(rs.getString("nomeCompleto"));
        u.setNick(rs.getString("nick"));
        return u;
    }
}
