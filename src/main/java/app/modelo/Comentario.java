package app.modelo;

import java.time.LocalDateTime;

/** Tabela COMENTARIO (comentário em uma review). */
public class Comentario {
    private int id;
    private String texto;
    private LocalDateTime data;
    private int idUsuario;
    private int idReview;
    private String nickAutor;     // só para exibição

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
    public LocalDateTime getData() { return data; }
    public void setData(LocalDateTime data) { this.data = data; }
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public int getIdReview() { return idReview; }
    public void setIdReview(int idReview) { this.idReview = idReview; }
    public String getNickAutor() { return nickAutor; }
    public void setNickAutor(String nickAutor) { this.nickAutor = nickAutor; }
}
