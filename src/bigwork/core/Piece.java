package bigwork.core;

import bigwork.common.StoneColor;

import java.io.Serializable;

/**
 * 棋子享元。
 * <p>
 * 构造方法是包级私有的，只能通过 {@link PieceFactory} 获取实例，
 * 因此黑白子在整个进程中只各有一个共享对象。
 */
public final class Piece implements Serializable {
    private static final long serialVersionUID = 1L;

    private final StoneColor color;
    private final String symbol;

    Piece(StoneColor color) {
        this.color = color;
        this.symbol = color.symbol();
    }

    public StoneColor color() {
        return color;
    }

    public String symbol() {
        return symbol;
    }

    public boolean isEmpty() {
        return color == StoneColor.EMPTY;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Piece)) {
            return false;
        }
        return color == ((Piece) obj).color;
    }

    @Override
    public int hashCode() {
        return color.hashCode();
    }

    @Override
    public String toString() {
        return symbol;
    }
}
