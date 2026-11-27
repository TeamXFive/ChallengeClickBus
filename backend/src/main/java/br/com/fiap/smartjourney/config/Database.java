package br.com.fiap.smartjourney.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    // DB_CLOSE_DELAY=-1 mantém o banco em memória vivo enquanto a API estiver rodando
    private static String url = "jdbc:h2:mem:smartjourney;DB_CLOSE_DELAY=-1";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, "sa", "");
    }

    // Cria as tabelas e a carga inicial com os mesmos scripts da pasta /database
    public static void init(String databaseName) {
        url = "jdbc:h2:mem:" + databaseName + ";DB_CLOSE_DELAY=-1";
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            st.execute("RUNSCRIPT FROM 'classpath:db/01_schema.sql'");
            st.execute("RUNSCRIPT FROM 'classpath:db/02_insert_dados.sql'");
        } catch (SQLException e) {
            throw new IllegalStateException("Could not create the database", e);
        }
    }
}
