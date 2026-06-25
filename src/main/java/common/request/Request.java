package common.request;

import java.io.Serializable;

public interface Request extends Serializable {
    CommandType getCommandType();
    String getLogin();
    String getPassword();
    void setCredentials(String login, String password);
    int getUserId();
    void setUserId(int userId);
}