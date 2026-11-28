package app.dao;

import app.db.Conexao;
import app.modelo.Plataforma;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Acesso à tabela PLATAFORMA. */
public class PlataformaDAO {

    public List<Plataforma> listarTodas() throws SQLException {
        String sql = "SELECT idPlataforma, nomePlataforma FROM PLATAFORMA ORDER BY idPlataforma";
        List<Plataforma> lista = new ArrayList<>();
        try (Connection c = Conexao.obter(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(new Plataforma(rs.getInt("idPlataforma"), rs.getString("nomePlataforma")));
        }
        return lista;
    }

    public List<Plataforma> listarPorJogo(int idJogo) throws SQLException {
        String sql = "SELECT p.idPlataforma, p.nomePlataforma FROM PLATAFORMA p "
                   + "JOIN JOGO_PLATAFORMA jp ON jp.idPlataforma = p.idPlataforma "
                   + "WHERE jp.idJogo = ? ORDER BY p.idPlataforma";
        List<Plataforma> lista = new ArrayList<>();
        try (Connection c = Conexao.obter(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idJogo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(new Plataforma(rs.getInt("idPlataforma"), rs.getString("nomePlataforma")));
            }
        }
        return lista;
    }
}
