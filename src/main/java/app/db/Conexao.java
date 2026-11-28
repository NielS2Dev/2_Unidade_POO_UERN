package app.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Conexão JDBC com o MySQL.
 * >>> É AQUI (e só aqui) que se configura host, porta, banco, usuário e senha. <<<
 */
public final class Conexao {

    // ======== CONFIGURAÇÃO DO BANCO ========
    public static final String HOST    = "localhost";
    public static final int    PORTA   = 3306;
    public static final String BANCO   = "ngamecritics";
    public static final String USUARIO = "root";
    public static final String SENHA   = "12345678";
    // =======================================

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORTA + "/" + BANCO
            + "?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=UTF-8&connectTimeout=5000";

    private Conexao() { }

    /** Abre uma nova conexão. Quem chamar deve fechar (try-with-resources). */
    public static Connection obter() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
