package app.dao;

import app.db.Conexao;
import app.modelo.Comentario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** Acesso à tabela COMENTARIO. */
public class ComentarioDAO {

    /** Todos os comentários das reviews de um jogo, do mais antigo para o mais novo. */
    public List<Comentario> listarPorJogo(int idJogo) throws SQLException {
        String sql = "SELECT c.idComentario, c.texto, c.dataComentario, c.idUsuario, c.idReview, u.nick "
                   + "FROM COMENTARIO c "
                   + "JOIN REVIEW r ON r.idReview = c.idReview "
                   + "JOIN USUARIO u ON u.idUsuario = c.idUsuario "
                   + "WHERE r.idJogo = ? ORDER BY c.dataComentario, c.idComentario";
        List<Comentario> lista = new ArrayList<>();
        try (Connection c = Conexao.obter(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idJogo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Comentario cm = new Comentario();
                    cm.setId(rs.getInt("idComentario"));
                    cm.setTexto(rs.getString("texto"));
                    Timestamp t = rs.getTimestamp("dataComentario");
                    cm.setData(t == null ? null : t.toLocalDateTime());
                    cm.setIdUsuario(rs.getInt("idUsuario"));
                    cm.setIdReview(rs.getInt("idReview"));
                    cm.setNickAutor(rs.getString("nick"));
                    lista.add(cm);
                }
            }
        }
        return lista;
    }

    public void inserir(Comentario cm) throws SQLException {
        String sql = "INSERT INTO COMENTARIO (texto, idUsuario, idReview) VALUES (?, ?, ?)";
        try (Connection c = Conexao.obter(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cm.getTexto());
            ps.setInt(2, cm.getIdUsuario());
            ps.setInt(3, cm.getIdReview());
            ps.executeUpdate();
        }
    }
}
