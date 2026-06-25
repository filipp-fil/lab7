package server.storage;

import common.model.SecretQuestion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UserRepository {

    private final DatabaseConnectionProvider connectionProvider;

    public UserRepository(DatabaseConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    public Optional<Integer> authenticate(String login, String password) {
        String hash = hashMD2(password);
        String query = "SELECT id FROM users WHERE login = ? AND password_hash = ?";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, login);
            pstmt.setString(2, hash);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(rs.getInt("id"));
            }
        } catch (SQLException e) {
            System.err.println("Auth error: " + e.getMessage());
        }
        return Optional.empty();
    }

    public boolean register(String login, String password, String secretQuestion, String secretAnswer) {
        String hash = hashMD2(password);
        String answerHash = hashMD2(secretAnswer);
        String query = "INSERT INTO users (login, password_hash, secret_question, secret_answer_hash) VALUES (?, ?, ?, ?)";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, login);
            pstmt.setString(2, hash);
            pstmt.setString(3, secretQuestion);
            pstmt.setString(4, answerHash);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Registration error: " + e.getMessage());
            return false;
        }
    }

    public boolean resetPassword(String login, String secretQuestion, String secretAnswer, String newPassword) {
        String answerHash = hashMD2(secretAnswer);
        String newHash = hashMD2(newPassword);
        String query = "UPDATE users SET password_hash = ? WHERE login = ? AND secret_question = ? AND secret_answer_hash = ?";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, newHash);
            pstmt.setString(2, login);
            pstmt.setString(3, secretQuestion);
            pstmt.setString(4, answerHash);
            int affected = pstmt.executeUpdate();
            return affected > 0;
        } catch (SQLException e) {
            System.err.println("Reset password error: " + e.getMessage());
            return false;
        }
    }

    public boolean userExists(String login) {
        String query = "SELECT id FROM users WHERE login = ?";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, login);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.err.println("User exists error: " + e.getMessage());
            return false;
        }
    }

    public String getSecretQuestion(String login) {
        String query = "SELECT secret_question FROM users WHERE login = ?";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, login);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("secret_question");
            }
        } catch (SQLException e) {
            System.err.println("Get secret question error: " + e.getMessage());
        }
        return null;
    }

    private String hashMD2(String input) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD2");
            byte[] digest = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("MD2 not available", e);
        }
    }
}