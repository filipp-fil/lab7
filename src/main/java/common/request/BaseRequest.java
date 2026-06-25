package common.request;

import java.io.Serializable;

public abstract class BaseRequest implements Request {
    private static final long serialVersionUID = 1L;
    protected String login;
    protected String password;
    protected int userId = -1;

    @Override
    public String getLogin() {
        return login;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public void setCredentials(String login, String password) {
        this.login = login;
        this.password = password;
    }

    @Override
    public int getUserId() {
        return userId;
    }

    @Override
    public void setUserId(int userId) {
        this.userId = userId;
    }
}