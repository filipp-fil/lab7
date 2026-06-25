package common.request;

import java.io.Serializable;

public enum CommandType implements Serializable {
    HELP,
    INFO,
    SHOW,
    ADD,
    UPDATE,
    REMOVE_BY_ID,
    CLEAR,
    ADD_IF_MAX,
    ADD_IF_MIN,
    REMOVE_GREATER,
    FILTER_BY_MANUFACTURER,
    PRINT_DESCENDING,
    PRINT_UNIQUE_COST,
    EXECUTE_SCRIPT,
    LOGIN,
}