package app.dao;

import app.db.Conexao;
import app.modelo.Avaliacao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** Acesso à tabela AVALIACAO. Toda alteração recalcula JOGO.notaMedia na mesma transação. */
public class AvaliacaoDAO {

    private final JogoDAO jogoDAO = new JogoDAO();

    /** Avaliação do usuário para o jogo, ou null se ainda não avaliou. */
    public Avaliacao buscar(int idUsuario, int idJogo) throws SQLException {
        String sql = "SELECT idAvaliacao, notaAtribuida, dataAvaliacao, idUsuario, idJogo "
                   + "FROM AVALIACAO WHERE idUsuario = ? AND idJogo = ?";
        try (Connection c = Conexao.obter(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idJogo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /** Insere a avaliação ou, se o usuário já avaliou o jogo (UNIQUE), atualiza a nota. */
    public void salvar(int idUsuario, int idJogo, BigDecimal nota) throws SQLException {
        try (Connection c = Conexao.obter()) {
            c.setAutoCommit(false);
            try {
                Integer idExistente = null;
                String sqlBusca = "SELECT idAvaliacao FROM AVALIACAO WHERE idUsuario = ? AND idJogo = ?";
                try (PreparedStatement ps = c.prepareStatement(sqlBusca)) {
                    ps.setInt(1, idUsuario);
                    ps.setInt(2, idJogo);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) idExistente = rs.getInt(1);
                    }
                }
                if (idExistente == null) {
                    String sql = "INSERT INTO AVALIACAO (notaAtribuida, idUsuario, idJogo) VALUES (?, ?, ?)";
                    try (PreparedStatement ps = c.prepareStatement(sql)) {
                        ps.setBigDecimal(1, nota);
                        ps.setInt(2, idUsuario);
                        ps.setInt(3, idJogo);
                        ps.executeUpdate();
                    }
                } else {
                    String sql = "UPDATE AVALIACAO SET notaAtribuida = ?, dataAvaliacao = CURRENT_TIMESTAMP "
                               + "WHERE idAvaliacao = ? AND idUsuario = ?";
                    try (PreparedStatement ps = c.prepareStatement(sql)) {
                        ps.setBigDecimal(1, nota);
                        ps.setInt(2, idExistente);
                        ps.setInt(3, idUsuario);
                        ps.executeUpdate();
                    }
                }
                jogoDAO.recalcularNotaMedia(c, idJogo);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Avaliações do usuário, da mais recente para a mais antiga, com o nome do jogo. */
    public List<Avaliacao> listarPorUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT a.idAvaliacao, a.notaAtribuida, a.dataAvaliacao, a.idUsuario, a.idJogo, j.nome "
                   + "FROM AVALIACAO a JOIN JOGO j ON j.idJogo = a.idJogo "
                   + "WHERE a.idUsuario = ? ORDER BY a.dataAvaliacao DESC, a.idAvaliacao DESC";
        List<Avaliacao> lista = new ArrayList<>();
        try (Connection c = Conexao.obter(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Avaliacao a = mapear(rs);
                    a.setNomeJogo(rs.getString("nome"));
                    lista.add(a);
                }
            }
        }
        return lista;
    }

    /** Altera a nota de uma avaliação do próprio usuário. Retorna false se não for dele. */
    public boolean alterarNota(Avaliacao a, int idUsuario, BigDecimal novaNota) throws SQLException {
        String sql = "UPDATE AVALIACAO SET notaAtribuida = ?, dataAvaliacao = CURRENT_TIMESTAMP "
                   + "WHERE idAvaliacao = ? AND idUsuario = ?";
        try (Connection c = Conexao.obter()) {
            c.setAutoCommit(false);
            try {
                int linhas;
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setBigDecimal(1, novaNota);
                    ps.setInt(2, a.getId());
                    ps.setInt(3, idUsuario);
                    linhas = ps.executeUpdate();
                }
                if (linhas > 0) jogoDAO.recalcularNotaMedia(c, a.getIdJogo());
                c.commit();
                return linhas > 0;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Remove uma avaliação do próprio usuário. Retorna false se não for dele. */
    public boolean remover(Avaliacao a, int idUsuario) throws SQLException {
        String sql = "DELETE FROM AVALIACAO WHERE idAvaliacao = ? AND idUsuario = ?";
        try (Connection c = Conexao.obter()) {
            c.setAutoCommit(false);
            try {
                int linhas;
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1, a.getId());
                    ps.setInt(2, idUsuario);
                    linhas = ps.executeUpdate();
                }
                if (linhas > 0) jogoDAO.recalcularNotaMedia(c, a.getIdJogo());
                c.commit();
                return linhas > 0;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private Avaliacao mapear(ResultSet rs) throws SQLException {
        Avaliacao a = new Avaliacao();
        a.setId(rs.getInt("idAvaliacao"));
        a.setNota(rs.getBigDecimal("notaAtribuida"));
        Timestamp t = rs.getTimestamp("dataAvaliacao");
        a.setData(t == null ? null : t.toLocalDateTime());
        a.setIdUsuario(rs.getInt("idUsuario"));
        a.setIdJogo(rs.getInt("idJogo"));
        return a;
    }
}
