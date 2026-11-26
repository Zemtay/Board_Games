package bigwork.common;

import java.io.Serializable;

/**
 * 统一的执行结果封装。
 * <p>
 * 后端不向客户端抛出异常来表达普通用户错误，而是返回 Result，
 * 这样客户端可以用同一种方式处理不同游戏、不同指令的反馈。
 */
public final class Result implements Serializable {
    private static final long serialVersionUID = 1L;

    private final boolean ok;
    private final String message;

    private Result(boolean ok, String message) {
        this.ok = ok;
        this.message = message == null ? "" : message;
    }

    public static Result ok(String message) {
        return new Result(true, message);
    }

    public static Result error(String message) {
        return new Result(false, message);
    }

    public boolean isOk() {
        return ok;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return (ok ? "[OK] " : "[错误] ") + message;
    }
}
