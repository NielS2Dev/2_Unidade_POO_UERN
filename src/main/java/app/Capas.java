package app;

import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class Capas {

    public static final String PASTA = "capas";
    private static final String PADRAO = "/fxml/capa_padrao.png";

    private Capas() { }

    public static Path pasta() { return Paths.get(PASTA).toAbsolutePath(); }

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
                String limpo = Paths.get(nome).getFileName().toString();
                Path arq = pasta().resolve(limpo);
                if (Files.isRegularFile(arq)) {
                    img = new Image(arq.toUri().toString(), 0, altura * 2, true, true);
                } else {
                    URL r = Capas.class.getResource("/capas/" + limpo);
                    if (r != null) img = new Image(r.toString(), 0, altura * 2, true, true);
                }
            }
        } catch (Exception e) {
            img = null;
        }
        if (img == null || img.isError()) {
            img = imagemPadrao();
        }
        return img;
    }

    private static Image padraoGerada;

    private static Image imagemPadrao() {
        try {
            URL r = Capas.class.getResource(PADRAO);
            if (r != null) {
                Image p = new Image(r.toString());
                if (!p.isError()) return p;
            }
        } catch (Exception ignorado) {
        }
        if (padraoGerada == null) {
            int w = 300, h = 400;
            WritableImage gerada = new WritableImage(w, h);
            PixelWriter pw = gerada.getPixelWriter();
            Color topo = Color.web("#1E1B4B");
            Color base = Color.web("#4C1D95");
            for (int y = 0; y < h; y++) {
                Color cor = topo.interpolate(base, (double) y / (h - 1));
                for (int x = 0; x < w; x++) pw.setColor(x, y, cor);
            }
            padraoGerada = gerada;
        }
        return padraoGerada;
    }

    public static String importar(File origem) throws IOException {
        Path destinoPasta = pasta();
        Files.createDirectories(destinoPasta);
        String nome = origem.getName().replaceAll("[^A-Za-z0-9._-]", "_");
        int ponto = nome.lastIndexOf('.');
        String base = ponto > 0 ? nome.substring(0, ponto) : nome;
        String ext = ponto > 0 ? nome.substring(ponto) : "";
        Path destino = destinoPasta.resolve(nome);
        int n = 1;
        while (Files.exists(destino)) {
            nome = base + "_" + n++ + ext;
            destino = destinoPasta.resolve(nome);
        }
        Files.copy(origem.toPath(), destino);
        return nome;
    }

    public static void apagar(String nome) {
        try {
            Files.deleteIfExists(pasta().resolve(nome));
        } catch (IOException ignorado) {
        }
    }
}
