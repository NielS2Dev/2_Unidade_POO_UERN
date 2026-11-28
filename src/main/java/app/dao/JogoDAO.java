package app.dao;

import app.db.Conexao;
import app.modelo.Jogo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Acesso à tabela JOGO e às ligações JOGO_GENERO / JOGO_PLATAFORMA. */
public class JogoDAO {

    // Colunas do JOGO + lista de plataformas já montada pelo banco ("PC • Xbox One")
    private static final String SELECT_JOGO =
        "SELECT j.idJogo, j.nome, j.capa, j.resumo, j.preco, j.emPromocao, j.notaMedia, "
      + "(SELECT GROUP_CONCAT(p.nomePlataforma ORDER BY p.idPlataforma SEPARATOR ' • ') "
      + "   FROM JOGO_PLATAFORMA jp JOIN PLATAFORMA p ON p.idPlataforma = jp.idPlataforma "
      + "  WHERE jp.idJogo = j.idJogo) AS plataformas "
      + "FROM JOGO j ";

    /**
     * Lista jogos com filtros opcionais. Os valores sempre vão por parâmetro (?);
     * só os pedaços fixos de SQL são concatenados.
     */
    public List<Jogo> listar(String busca, Integer idGenero, Integer idPlataforma, boolean soPromocao)
            throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_JOGO).append("WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();

        if (busca != null && !busca.isBlank()) {
            sql.append("AND j.nome LIKE ? ");
            String t = busca.trim().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
            params.add("%" + t + "%");
        }
        if (idGenero != null) {
            sql.append("AND EXISTS (SELECT 1 FROM JOGO_GENERO jg WHERE jg.idJogo = j.idJogo AND jg.idGenero = ?) ");
            params.add(idGenero);
        }
        if (idPlataforma != null) {
            sql.append("AND EXISTS (SELECT 1 FROM JOGO_PLATAFORMA jp2 WHERE jp2.idJogo = j.idJogo AND jp2.idPlataforma = ?) ");
            params.add(idPlataforma);
        }
        if (soPromocao) sql.append("AND j.emPromocao = TRUE ");
        sql.append("ORDER BY j.nome");

        List<Jogo> lista = new ArrayList<>();
        try (Connection c = Conexao.obter(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof Integer) ps.setInt(i + 1, (Integer) p);
                else ps.setString(i + 1, (String) p);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /** Busca um jogo pelo id, já com gêneros e plataformas. Retorna null se não existir. */
    public Jogo buscarPorId(int idJogo) throws SQLException {
        Jogo jogo = null;
        try (Connection c = Conexao.obter();
             PreparedStatement ps = c.prepareStatement(SELECT_JOGO + "WHERE j.idJogo = ?")) {
            ps.setInt(1, idJogo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) jogo = mapear(rs);
            }
        }
        if (jogo != null) {
            jogo.setGeneros(new GeneroDAO().listarPorJogo(idJogo));
            jogo.setPlataformas(new PlataformaDAO().listarPorJogo(idJogo));
        }
        return jogo;
    }

    /**
     * Insere o jogo e suas ligações com gêneros e plataformas em UMA transação.
     * notaMedia e emPromocao ficam com o valor padrão do banco.
     */
    public int inserir(Jogo jogo, List<Integer> idsGeneros, List<Integer> idsPlataformas) throws SQLException {
        String sqlJogo = "INSERT INTO JOGO (nome, capa, resumo, preco) VALUES (?, ?, ?, ?)";
        String sqlGenero = "INSERT INTO JOGO_GENERO (idJogo, idGenero) VALUES (?, ?)";
        String sqlPlataforma = "INSERT INTO JOGO_PLATAFORMA (idJogo, idPlataforma) VALUES (?, ?)";

        try (Connection c = Conexao.obter()) {
            c.setAutoCommit(false);
            try {
                int idJogo;
                try (PreparedStatement ps = c.prepareStatement(sqlJogo, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, jogo.getNome());
                    ps.setString(2, jogo.getCapa());      // null se não escolheu capa
                    ps.setString(3, jogo.getResumo());
                    ps.setBigDecimal(4, jogo.getPreco());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) throw new SQLException("O banco não devolveu o id do jogo.");
                        idJogo = rs.getInt(1);
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(sqlGenero)) {
                    for (int idGenero : idsGeneros) {
                        ps.setInt(1, idJogo);
                        ps.setInt(2, idGenero);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                try (PreparedStatement ps = c.prepareStatement(sqlPlataforma)) {
                    for (int idPlataforma : idsPlataformas) {
                        ps.setInt(1, idJogo);
                        ps.setInt(2, idPlataforma);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                c.commit();
                return idJogo;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /**
     * Recalcula JOGO.notaMedia = AVG(notaAtribuida) das avaliações do jogo (0.00 se não houver).
     * Usa a conexão recebida para participar da mesma transação da avaliação.
     */
    public void recalcularNotaMedia(Connection c, int idJogo) throws SQLException {
        String sql = "UPDATE JOGO SET notaMedia = COALESCE("
                   + "(SELECT ROUND(AVG(a.notaAtribuida), 2) FROM AVALIACAO a WHERE a.idJogo = ?), 0) "
                   + "WHERE idJogo = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idJogo);
            ps.setInt(2, idJogo);
            ps.executeUpdate();
        }
    }

    private Jogo mapear(ResultSet rs) throws SQLException {
        Jogo j = new Jogo();
        j.setId(rs.getInt("idJogo"));
        j.setNome(rs.getString("nome"));
        j.setCapa(rs.getString("capa"));
        j.setResumo(rs.getString("resumo"));
        j.setPreco(rs.getBigDecimal("preco"));
        j.setEmPromocao(rs.getBoolean("emPromocao"));
        j.setNotaMedia(rs.getBigDecimal("notaMedia"));
        j.setPlataformasResumo(rs.getString("plataformas"));
        return j;
    }
}
