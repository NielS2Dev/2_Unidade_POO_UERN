package app.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Tabela AVALIACAO (nota de 0 a 10; um usuário avalia cada jogo uma vez). */
public class Avaliacao {
    private int id;
    private BigDecimal nota;
    private LocalDateTime data;
    private int idUsuario;
    private int idJogo;
    private String nomeJogo;      // só para exibição nas tabelas

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public BigDecimal getNota() { return nota; }
    public void setNota(BigDecimal nota) { this.nota = nota; }
    public LocalDateTime getData() { return data; }
    public void setData(LocalDateTime data) { this.data = data; }
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public int getIdJogo() { return idJogo; }
    public void setIdJogo(int idJogo) { this.idJogo = idJogo; }
    public String getNomeJogo() { return nomeJogo; }
    public void setNomeJogo(String nomeJogo) { this.nomeJogo = nomeJogo; }
}
