package bigwork.common;

import java.util.Locale;

/**
 * 平台支持的棋类。新增棋类时只需在此扩展，并在 GameFactory 注册对应规则。
 */
public enum GameType {
    GOMOKU("gomoku", "五子棋"),
    GO("go", "围棋");

    private final String key;
    private final String displayName;

    GameType(String key, String displayName) {
        this.key = key;
        this.displayName = displayName;
    }

    public String getKey() {
        return key;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static GameType fromKey(String key) {
        if (key == null) {
            return null;
        }
        String normalized = key.trim().toLowerCase(Locale.ROOT);
        for (GameType type : values()) {
            if (type.key.equals(normalized) || type.name().toLowerCase(Locale.ROOT).equals(normalized)) {
                return type;
            }
        }
        return null;
    }
}
