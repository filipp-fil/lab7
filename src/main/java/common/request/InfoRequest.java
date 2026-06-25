package common.request;

public class InfoRequest extends BaseRequest {
    private static final long serialVersionUID = 1L;

    @Override
    public CommandType getCommandType() { return CommandType.INFO; }
}