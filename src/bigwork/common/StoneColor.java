package bigwork.common;

/**
 * 棋子颜色。EMPTY 只用于棋盘空格，不参与行棋方切换。
 */
public enum StoneColor {
    BLACK("●", "黑方"),
    WHITE("○", "白方"),
    EMPTY("·", "空");

    private final String symbol;
    private final String label;

    StoneColor(String symbol, String label) {
        this.symbol = symbol;
        this.label = label;
    }

    public String symbol() {
        return symbol;
    }

    public String label() {
        return label;
    }

    public StoneColor opposite() {
        switch (this) {
            case BLACK:
                return WHITE;
            case WHITE:
                return BLACK;
            default:
                throw new IllegalStateException("空格没有对方颜色");
        }
    }

    public boolean isPlayer() {
        return this != EMPTY;
    }
}
