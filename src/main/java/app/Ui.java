package app;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Utilidades de interface: mensagens, alertas e formatação (nota 0-10, preço, data). */
public final class Ui {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Ui() { }

    // ---------- Alertas ----------
    public static void info(String msg) { mostrar(Alert.AlertType.INFORMATION, "Aviso", msg); }

    public static void erro(String msg) { mostrar(Alert.AlertType.ERROR, "Erro", msg); }

    public static void erro(SQLException e) { erro(mensagem(e)); }

    /** Pergunta de confirmação com botões em português. */
    public static boolean confirmar(String msg, String textoBotao) {
        ButtonType sim = new ButtonType(textoBotao, ButtonBar.ButtonData.OK_DONE);
        ButtonType nao = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, sim, nao);
        a.setHeaderText(null);
        a.setTitle("Confirmação");
        if (Navegador.getStage() != null) a.initOwner(Navegador.getStage());
        return a.showAndWait().orElse(nao) == sim;
    }

    private static void mostrar(Alert.AlertType tipo, String titulo, String msg) {
        Alert a = new Alert(tipo, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.setTitle(titulo);
        if (Navegador.getStage() != null) a.initOwner(Navegador.getStage());
        a.showAndWait();
    }

    // ---------- Rótulo de erro (lblErro) ----------
    public static void mostrarErro(Label lbl, String msg) {
        lbl.setText(msg);
        lbl.setManaged(true);
        lbl.setVisible(true);
    }

    public static void esconderErro(Label lbl) {
        lbl.setVisible(false);
        lbl.setManaged(false);
    }

    // ---------- Mensagens amigáveis para erros de SQL ----------
    public static String mensagem(SQLException e) {
        String estado = e.getSQLState() == null ? "" : e.getSQLState();
        int codigo = e.getErrorCode();
        if (estado.startsWith("08")) {
            return "Não foi possível conectar ao banco de dados.\nVerifique se o MySQL está ligado e se host, "
                 + "porta, usuário e senha estão corretos em app/db/Conexao.java.";
        }
        switch (codigo) {
            case 1045: return "Usuário ou senha do MySQL incorretos. Ajuste em app/db/Conexao.java.";
            case 1049: return "O banco 'ngamecritics' não existe. Execute o script SQL primeiro.";
            case 1146: return "Tabela não encontrada. Execute o script SQL do banco 'ngamecritics'.";
            case 1062: return "Já existe um registro com esses dados.";
            default:   return "Erro no banco de dados: " + e.getMessage();
        }
    }

    // ---------- Formatação ----------
    /** Nota na escala 0-10 com no mínimo 1 casa: 9.50 -> "9.5", 10.00 -> "10.0", 9.25 -> "9.25". */
    public static String nota(BigDecimal n) {
        if (n == null) return "0.0";
        String s = String.format(Locale.US, "%.2f", n);
        return s.endsWith("0") ? s.substring(0, s.length() - 1) : s;
    }

    public static String notaEstrela(BigDecimal n) { return "★ " + nota(n); }

    public static String preco(BigDecimal p) {
        if (p == null || p.signum() == 0) return "Grátis";
        return NumberFormat.getCurrencyInstance(PT_BR).format(p);
    }

    public static String data(LocalDateTime d) { return d == null ? "" : DATA.format(d); }
}
