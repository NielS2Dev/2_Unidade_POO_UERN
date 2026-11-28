package app.dao;

import app.db.Conexao;
import app.modelo.Comentario;
import app.modelo.Review;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Acesso à tabela REVIEW. */
public class ReviewDAO {

    public void inserir(Review r) throws SQLException {
        String sql = "INSERT INTO REVIEW (titulo, textoDescritivo, idUsuario, idJogo) VALUES (?, ?, ?, ?)";
        try (Connection c = Conexao.obter(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.getTitulo());
            ps.setString(2, r.getTexto());
            ps.setInt(3, r.getIdUsuario());
            ps.setInt(4, r.getIdJogo());
            ps.executeUpdate();
        }
    }

    /** Reviews da comunidade para um jogo (mais recentes primeiro), já com seus comentários. */
    public List<Review> listarPorJogo(int idJogo) throws SQLException {
        String sql = "SELECT r.idReview, r.titulo, r.textoDescritivo, r.dataPublicacao, r.idUsuario, r.idJogo, u.nick "
                   + "FROM REVIEW r JOIN USUARIO u ON u.idUsuario = r.idUsuario "
                   + "WHERE r.idJogo = ? ORDER BY r.dataPublicacao DESC, r.idReview DESC";
        List<Review> lista = new ArrayList<>();
        Map<Integer, Review> porId = new HashMap<>();
        try (Connection c = Conexao.obter(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idJogo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Review r = mapear(rs);
                    r.setNickAutor(rs.getString("nick"));
                    lista.add(r);
                    porId.put(r.getId(), r);
                }
            }
        }
        for (Comentario cm : new ComentarioDAO().listarPorJogo(idJogo)) {
            Review r = porId.get(cm.getIdReview());
            if (r != null) r.getComentarios().add(cm);
        }
        return lista;
    }

    /** Reviews do usuário (mais recentes primeiro), com o nome do jogo. */
    public List<Review> listarPorUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT r.idReview, r.titulo, r.textoDescritivo, r.dataPublicacao, r.idUsuario, r.idJogo, j.nome "
                   + "FROM REVIEW r JOIN JOGO j ON j.idJogo = r.idJogo "
                   + "WHERE r.idUsuario = ? ORDER BY r.dataPublicacao DESC, r.idReview DESC";
        List<Review> lista = new ArrayList<>();
        try (Connection c = Conexao.obter(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Review r = mapear(rs);
                    r.setNomeJogo(rs.getString("nome"));
                    lista.add(r);
                }
            }
        }
        return lista;
    }

    /** Edita título e texto de uma review do próprio usuário. Retorna false se não for dele. */
    public boolean atualizar(Review r, int idUsuario) throws SQLException {
        String sql = "UPDATE REVIEW SET titulo = ?, textoDescritivo = ? WHERE idReview = ? AND idUsuario = ?";
        try (Connection c = Conexao.obter(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.getTitulo());
            ps.setString(2, r.getTexto());
            ps.setInt(3, r.getId());
            ps.setInt(4, idUsuario);
            return ps.executeUpdate() > 0;
        }
    }

    /** Exclui uma review do próprio usuário (os comentários vão junto, por ON DELETE CASCADE). */
    public boolean excluir(int idReview, int idUsuario) throws SQLException {
        String sql = "DELETE FROM REVIEW WHERE idReview = ? AND idUsuario = ?";
        try (Connection c = Conexao.obter(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idReview);
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() > 0;
        }
    }

    private Review mapear(ResultSet rs) throws SQLException {
        Review r = new Review();
        r.setId(rs.getInt("idReview"));
        r.setTitulo(rs.getString("titulo"));
        r.setTexto(rs.getString("textoDescritivo"));
        Timestamp t = rs.getTimestamp("dataPublicacao");
        r.setData(t == null ? null : t.toLocalDateTime());
        r.setIdUsuario(rs.getInt("idUsuario"));
        r.setIdJogo(rs.getInt("idJogo"));
        return r;
    }
}
