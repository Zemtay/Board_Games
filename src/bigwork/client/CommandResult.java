package bigwork.client;

import bigwork.common.Result;

/**
 * 客户端指令执行结果。exit 标记用于退出主循环。
 */
public final class CommandResult {
    private final boolean exit;
    private final String message;

    private CommandResult(boolean exit, String message) {
        this.exit = exit;
        this.message = message == null ? "" : message;
    }

    public static CommandResult from(Result result) {
        return new CommandResult(false, result.toString());
    }

    public static CommandResult info(String message) {
        return new CommandResult(false, "[提示] " + message);
    }

    public static CommandResult exit(String message) {
        return new CommandResult(true, "[系统] " + message);
    }

    public boolean isExit() {
        return exit;
    }

    public String getMessage() {
        return message;
    }
}
