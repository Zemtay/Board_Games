package bigwork.common;

import java.io.Serializable;

/**
 * 棋盘坐标。内部使用 0 基坐标，界面上统一显示为 1 基坐标。
 * 该对象是不可变对象（不变模式），可安全地在后端与界面之间传递。
 */
public final class Position implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int x;
    private final int y;

    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public static Position of(int x, int y) {
        return new Position(x, y);
    }

    /** 内部 x 表示列，返回界面显示用的 1 基列号。 */
    public int getDisplayColumn() {
        return x + 1;
    }

    /** 内部 y 表示行，返回界面显示用的 1 基行号。 */
    public int getDisplayRow() {
        return y + 1;
    }

    /** 返回界面显示用的 1 基列号。 */
    public int getDisplayX() {
        return getDisplayColumn();
    }

    /** 返回界面显示用的 1 基行号。 */
    public int getDisplayY() {
        return getDisplayRow();
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Position)) {
            return false;
        }
        Position other = (Position) obj;
        return x == other.x && y == other.y;
    }

    @Override
    public int hashCode() {
        return 31 * x + y;
    }

    @Override
    public String toString() {
        return "(" + getDisplayRow() + "," + getDisplayColumn() + ")";
    }
}
