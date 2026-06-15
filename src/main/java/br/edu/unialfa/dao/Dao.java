package br.edu.unialfa.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Dao {

    private static final String URL;
    private static final String USUARIO;
    private static final String SENHA;

    static {
        Properties props = new Properties();
        try (InputStream is = Dao.class.getResourceAsStream("/database.properties")) {
            if (is == null) throw new RuntimeException("Arquivo database.properties nao encontrado.");
            props.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao carregar configuracoes do banco: " + e.getMessage(), e);
        }
        URL     = props.getProperty("db.url");
        USUARIO = props.getProperty("db.usuario");
        SENHA   = props.getProperty("db.senha");
    }

    protected Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
