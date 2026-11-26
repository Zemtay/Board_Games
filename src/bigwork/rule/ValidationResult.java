package bigwork.rule;

import java.io.Serializable;

/**
 * 规则校验结果。成功时 message 可作为提示，失败时 message 作为错误反馈。
 */
public final class ValidationResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private final boolean ok;
    private final String message;

    private ValidationResult(boolean ok, String message) {
        this.ok = ok;
        this.message = message == null ? "" : message;
    }

    public static ValidationResult ok(String message) {
        return new ValidationResult(true, message);
    }

    public static ValidationResult error(String message) {
        return new ValidationResult(false, message);
    }

    public boolean isOk() {
        return ok;
    }

    public String getMessage() {
        return message;
    }
}
