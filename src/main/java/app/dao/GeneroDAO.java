package app.dao;

import app.db.Conexao;
import app.modelo.Genero;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Acesso à tabela GENERO. */
public class GeneroDAO {

    public List<Genero> listarTodos() throws SQLException {
        String sql = "SELECT idGenero, nomeGenero FROM GENERO ORDER BY nomeGenero";
        List<Genero> lista = new ArrayList<>();
        try (Connection c = Conexao.obter(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(new Genero(rs.getInt("idGenero"), rs.getString("nomeGenero")));
        }
        return lista;
    }

    public List<Genero> listarPorJogo(int idJogo) throws SQLException {
        String sql = "SELECT g.idGenero, g.nomeGenero FROM GENERO g "
                   + "JOIN JOGO_GENERO jg ON jg.idGenero = g.idGenero "
                   + "WHERE jg.idJogo = ? ORDER BY g.nomeGenero";
        List<Genero> lista = new ArrayList<>();
        try (Connection c = Conexao.obter(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idJogo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(new Genero(rs.getInt("idGenero"), rs.getString("nomeGenero")));
            }
        }
        return lista;
    }
}
