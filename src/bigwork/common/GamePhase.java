package bigwork.common;

/**
 * 棋局阶段。该枚举配合状态模式使用，用于约束当前阶段允许的指令。
 */
public enum GamePhase {
    NOT_STARTED("未开始"),
    PLAYING("进行中"),
    FINISHED("已结束");

    private final String label;

    GamePhase(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
