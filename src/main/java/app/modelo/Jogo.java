package app.modelo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Tabela JOGO (mais gêneros e plataformas vindos das tabelas de ligação). */
public class Jogo {
    private int id;
    private String nome;
    private String capa;          // só o nome do arquivo, ex.: "fh4.png"
    private String resumo;
    private BigDecimal preco = BigDecimal.ZERO;
    private boolean emPromocao;
    private BigDecimal notaMedia = BigDecimal.ZERO;
    private String plataformasResumo = "";           // "PC • Xbox One" (para o card do catálogo)
    private List<Genero> generos = new ArrayList<>();
    private List<Plataforma> plataformas = new ArrayList<>();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCapa() { return capa; }
    public void setCapa(String capa) { this.capa = capa; }
    public String getResumo() { return resumo; }
    public void setResumo(String resumo) { this.resumo = resumo; }
    public BigDecimal getPreco() { return preco; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }
    public boolean isEmPromocao() { return emPromocao; }
    public void setEmPromocao(boolean emPromocao) { this.emPromocao = emPromocao; }
    public BigDecimal getNotaMedia() { return notaMedia; }
    public void setNotaMedia(BigDecimal notaMedia) { this.notaMedia = notaMedia; }
    public String getPlataformasResumo() { return plataformasResumo; }
    public void setPlataformasResumo(String p) { this.plataformasResumo = p == null ? "" : p; }
    public List<Genero> getGeneros() { return generos; }
    public void setGeneros(List<Genero> generos) { this.generos = generos; }
    public List<Plataforma> getPlataformas() { return plataformas; }
    public void setPlataformas(List<Plataforma> plataformas) { this.plataformas = plataformas; }
}
