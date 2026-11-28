package app.modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Tabela REVIEW (com os comentários carregados quando necessário). */
public class Review {
    private int id;
    private String titulo;
    private String texto;         // coluna textoDescritivo
    private LocalDateTime data;   // coluna dataPublicacao
    private int idUsuario;
    private int idJogo;
    private String nickAutor;     // só para exibição
    private String nomeJogo;      // só para exibição
    private List<Comentario> comentarios = new ArrayList<>();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
    public LocalDateTime getData() { return data; }
    public void setData(LocalDateTime data) { this.data = data; }
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public int getIdJogo() { return idJogo; }
    public void setIdJogo(int idJogo) { this.idJogo = idJogo; }
    public String getNickAutor() { return nickAutor; }
    public void setNickAutor(String nickAutor) { this.nickAutor = nickAutor; }
    public String getNomeJogo() { return nomeJogo; }
    public void setNomeJogo(String nomeJogo) { this.nomeJogo = nomeJogo; }
    public List<Comentario> getComentarios() { return comentarios; }
    public void setComentarios(List<Comentario> comentarios) { this.comentarios = comentarios; }
}
