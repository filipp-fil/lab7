package server.command;

import common.request.LoginRequest;
import common.request.Request;
import common.response.Response;
import server.storage.DatabaseManager;

public class LoginCommand implements Command {
    private final DatabaseManager dbManager;

    public LoginCommand(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public Response execute(Request request) {
        if (!(request instanceof LoginRequest loginReq)) {
            return Response.error("Invalid request type");
        }

        String login = request.getLogin();
        String password = request.getPassword();

        if (login == null || password == null) {
            return Response.error("Login and password required");
        }

        if (loginReq.isResetPassword()) {
            String question = loginReq.getSecretQuestion();
            String answer = loginReq.getSecretAnswer();
            String newPassword = loginReq.getNewPassword();

            if (question == null || answer == null || newPassword == null) {
                return Response.error("Secret question, answer and new password required");
            }

            if (dbManager.resetPassword(login, question, answer, newPassword)) {
                return Response.success("Password reset successfully");
            } else {
                return Response.error("Invalid secret question or answer");
            }
        }

        if (loginReq.isRegister()) {
            String question = loginReq.getSecretQuestion();
            String answer = loginReq.getSecretAnswer();

            if (question == null || answer == null) {
                return Response.error("Secret question and answer required for registration");
            }

            if (dbManager.registerUser(login, password, question, answer)) {
                return Response.success("Registration successful! Please login");
            } else {
                return Response.error("User already exists");
            }
        } else {
            var userIdOpt = dbManager.authenticate(login, password);
            if (userIdOpt.isPresent()) {
                int userId = userIdOpt.get();
                return Response.withUserId(userId);
            } else {
                return Response.error("Invalid login or password");
            }
        }
    }

    @Override
    public String getDescription() {
        return "login or register";
    }

    @Override
    public String getName() {
        return "login";
    }
}