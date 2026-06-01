package org.example.dataBaseUtility;

import org.example.utility.Console;
import java.sql.*;
import java.util.LinkedList;

public class DBUserManager {
    private final DBConnector dbConnector;

    public DBUserManager(DBConnector dbConnector) {
        this.dbConnector = dbConnector;
    }

    public LinkedList<User> select() {
        LinkedList<User> users = new LinkedList<>();
        String sql = "SELECT id, login, password, role FROM Tuser";

        try (Statement stmt = dbConnector.getStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                User user = new User(
                        rs.getInt("id"),
                        rs.getString("login"),
                        rs.getString("password"),
                        rs.getString("role")
                );
                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    public boolean insert(User user) {
        String sql = "INSERT INTO Tuser (login, password, role) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = dbConnector.getPreparedStatementRGK(sql)) {
            stmt.setString(1, user.getLogin());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getRole());

            if (stmt.executeUpdate() == 0) {
                return false;
            }

            try (ResultSet gk = stmt.getGeneratedKeys()) {
                if (gk.next()) {
                    user.setId(gk.getInt(1));
                    return true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(User user) {
        String sql = "UPDATE Tuser SET login = ?, password = ?, role = ? WHERE id = ?";

        try (PreparedStatement stmt = dbConnector.getPreparedStatement(sql)) {
            stmt.setString(1, user.getLogin());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getRole());
            stmt.setInt(4, (int) user.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public LinkedList<String> selectFunctionality(String role) {
        LinkedList<String> functions = new LinkedList<>();
        String sql = "SELECT functionality FROM Tuserfunc WHERE role = ?";

        try (PreparedStatement stmt = dbConnector.getPreparedStatement(sql)) {
            stmt.setString(1, role);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                functions.add(rs.getString("functionality"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return functions;
    }

    public boolean insertFunctionality(String role, String[] functions) {
        String sql = "INSERT INTO Tuserfunc (role, functionality) VALUES (?, ?) ON CONFLICT DO NOTHING";

        try (PreparedStatement stmt = dbConnector.getPreparedStatement(sql)) {
            for (String func : functions) {
                stmt.setString(1, role);
                stmt.setString(2, func);
                stmt.executeUpdate();
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean removeFunctionality(String role, String[] functions) {
        String sql = "DELETE FROM Tuserfunc WHERE role = ? AND functionality = ?";

        try (PreparedStatement stmt = dbConnector.getPreparedStatement(sql)) {
            for (String func : functions) {
                stmt.setString(1, role);
                stmt.setString(2, func);
                stmt.executeUpdate();
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}