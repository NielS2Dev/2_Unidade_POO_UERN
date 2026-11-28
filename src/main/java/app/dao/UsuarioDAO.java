package app.dao;

import app.db.Conexao;
import app.modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Acesso à tabela USUARIO. */
public class UsuarioDAO {

    private static final String COLUNAS = "idUsuario, email, senha, nivelAcesso, nomeCompleto, nick";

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

    /** Lista todos os usuários cadastrados (uso exclusivo da tela ADMIN). */
    public List<Usuario> listarTodos() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT " + COLUNAS + " FROM USUARIO ORDER BY idUsuario";
        try (Connection c = Conexao.obter();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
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