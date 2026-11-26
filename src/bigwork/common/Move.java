package bigwork.common;

import java.io.Serializable;

/**
 * 一次行棋动作：落子或虚着（pass）。
 * 使用不可变对象表示命令数据，避免后端与界面共享可变状态。
 */
public final class Move implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Position position;
    private final boolean pass;

    private Move(Position position, boolean pass) {
        this.position = position;
        this.pass = pass;
    }

    public static Move place(Position position) {
        if (position == null) {
            throw new IllegalArgumentException("落子位置不能为空");
        }
        return new Move(position, false);
    }

    public static Move pass() {
        return new Move(null, true);
    }

    public boolean isPass() {
        return pass;
    }

    public Position getPosition() {
        return position;
    }

    @Override
    public String toString() {
        return pass ? "虚着" : "落子 " + position;
    }
}
