package org.example.dataBaseUtility;

import org.example.utility.Console;
import java.sql.*;

public class DBConnector {
    private final Console console;
    private final String DB_URL;
    private final String USER;
    private final String PASS;
    private Connection connection = null;

    public DBConnector(String DB_URL, String USER, String PASS, Console console) {
        this.console = console;
        this.DB_URL = DB_URL;
        this.USER = USER;
        this.PASS = PASS;
    }

    public boolean init() {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            console.printError("PostgreSQL JDBC Driver не найден!");
            return false;
        }

        try {
            connection = DriverManager.getConnection(DB_URL, USER, PASS);
            return true;
        } catch (SQLException e) {
            console.printError("Ошибка подключения к БД: " + e.getMessage());
            return false;
        }
    }

    public Statement getStatement() throws SQLException {
        return connection.createStatement();
    }

    public PreparedStatement getPreparedStatement(String sql) throws SQLException {
        return connection.prepareStatement(sql);
    }

    public PreparedStatement getPreparedStatementRGK(String sql) throws SQLException {
        return connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            console.printError("Ошибка закрытия: " + e.getMessage());
        }
    }
}