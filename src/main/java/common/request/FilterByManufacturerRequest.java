package common.request;

public class FilterByManufacturerRequest extends BaseRequest {
    private static final long serialVersionUID = 1L;
    private final String name;

    public FilterByManufacturerRequest(String name) {
        this.name = name;
    }

    public String getName() { return name; }

    @Override
    public CommandType getCommandType() { return CommandType.FILTER_BY_MANUFACTURER; }
}