package bigwork.persist;

/**
 * 存档读写失败的统一异常，由外观层转换为用户可读的 Result。
 */
public final class SaveLoadException extends Exception {
    private static final long serialVersionUID = 1L;

    public SaveLoadException(String message) {
        super(message);
    }

    public SaveLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
