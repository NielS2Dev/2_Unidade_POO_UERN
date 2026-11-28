package app;

import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Rectangle;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Capas dos jogos. O banco guarda só o nome do arquivo (JOGO.capa); as imagens ficam na
 * pasta "capas/" (na raiz do projeto, ao lado do pom.xml). Se o arquivo não existir
 * (ou der erro), aparece a imagem padrão /fxml/capa_padrao.png.
 */
public final class Capas {

    public static final String PASTA = "capas";
    private static final String PADRAO = "/fxml/capa_padrao.png";

    private Capas() { }

    public static Path pasta() { return Paths.get(PASTA).toAbsolutePath(); }

    /**
     * Cria um ImageView largura x altura (recortando a imagem para preencher, sem distorcer)
     * com os cantos de cima arredondados (raio) como o card do CSS.
     */
    public static ImageView criarView(String nomeArquivo, double largura, double altura, double raio) {
        Image img = carregar(nomeArquivo, altura);
        ImageView view = new ImageView(img);
        double w = img.getWidth(), h = img.getHeight();
        if (w > 0 && h > 0) {
            double alvo = largura / altura;
            if (w / h > alvo) {
                double vw = h * alvo;
                view.setViewport(new Rectangle2D((w - vw) / 2, 0, vw, h));
            } else {
                double vh = w / alvo;
                view.setViewport(new Rectangle2D(0, (h - vh) / 2, w, vh));
            }
        }
        view.setFitWidth(largura);
        view.setFitHeight(altura);
        view.setPreserveRatio(false);
        view.setSmooth(true);
        // altura extra no recorte: só os cantos de cima ficam arredondados
        Rectangle recorte = new Rectangle(largura, altura + raio);
        recorte.setArcWidth(raio * 2);
        recorte.setArcHeight(raio * 2);
        view.setClip(recorte);
        return view;
    }

    private static Image carregar(String nome, double altura) {
        Image img = null;
        try {
            if (nome != null && !nome.isBlank()) {
                String limpo = Paths.get(nome).getFileName().toString();   // ignora subpastas
                Path arq = pasta().resolve(limpo);
                if (Files.isRegularFile(arq)) {
                    img = new Image(arq.toUri().toString(), 0, altura * 2, true, true);
                } else {
                    URL r = Capas.class.getResource("/capas/" + limpo);    // também aceita no classpath
                    if (r != null) img = new Image(r.toString(), 0, altura * 2, true, true);
                }
            }
        } catch (Exception e) {
            img = null;
        }
        if (img == null || img.isError()) {
            img = new Image(Capas.class.getResource(PADRAO).toString());
        }
        return img;
    }

    /** Copia o arquivo escolhido para a pasta capas/ e devolve só o nome salvo. */
    public static String importar(File origem) throws IOException {
        Path destinoPasta = pasta();
        Files.createDirectories(destinoPasta);
        String nome = origem.getName().replaceAll("[^A-Za-z0-9._-]", "_");
        int ponto = nome.lastIndexOf('.');
        String base = ponto > 0 ? nome.substring(0, ponto) : nome;
        String ext = ponto > 0 ? nome.substring(ponto) : "";
        Path destino = destinoPasta.resolve(nome);
        int n = 1;
        while (Files.exists(destino)) {                       // não sobrescreve capa existente
            nome = base + "_" + n++ + ext;
            destino = destinoPasta.resolve(nome);
        }
        Files.copy(origem.toPath(), destino);
        return nome;
    }

    /** Remove uma capa copiada (usado se o cadastro no banco falhar). */
    public static void apagar(String nome) {
        try {
            Files.deleteIfExists(pasta().resolve(nome));
        } catch (IOException ignorado) {
            // sem problema: sobra apenas um arquivo na pasta
        }
    }
}
