package common.request;

public class PrintUniqueCostRequest extends BaseRequest {
    private static final long serialVersionUID = 1L;

    @Override
    public CommandType getCommandType() { return CommandType.PRINT_UNIQUE_COST; }
}