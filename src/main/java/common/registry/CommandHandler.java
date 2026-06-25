package common.registry;

import common.request.Request;
import common.response.Response;

public interface CommandHandler {
    Response execute(Request request);
    String getDescription();
    String getName();
}