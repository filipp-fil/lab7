package common.request;

public class ExecuteScriptRequest extends BaseRequest {
    private static final long serialVersionUID = 1L;
    private final String content;
    private final String fileName;
    private int depth = 0;

    public ExecuteScriptRequest(String content) {
        this.content = content;
        this.fileName = null;
    }

    public ExecuteScriptRequest(String content, String fileName, int depth) {
        this.content = content;
        this.fileName = fileName;
        this.depth = depth;
    }

    public String getContent() { return content; }
    public String getFileName() { return fileName; }
    public int getDepth() { return depth; }

    public ExecuteScriptRequest withDepth(int newDepth) {
        return new ExecuteScriptRequest(this.content, this.fileName, newDepth);
    }

    @Override
    public CommandType getCommandType() {
        return CommandType.EXECUTE_SCRIPT;
    }
}