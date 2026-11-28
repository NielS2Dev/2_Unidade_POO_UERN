package app.modelo;

/** Tabela PLATAFORMA. */
public class Plataforma {
    private int id;
    private String nome;

    public Plataforma() { }
    public Plataforma(int id, String nome) { this.id = id; this.nome = nome; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    @Override public String toString() { return nome; }   // usado pelo ComboBox
}
