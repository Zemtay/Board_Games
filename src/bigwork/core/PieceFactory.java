package bigwork.core;

import bigwork.common.StoneColor;

import java.util.EnumMap;
import java.util.Map;

/**
 * 棋子享元工厂。共享黑子、白子和空格对象，避免棋盘上大量重复创建棋子对象。
 */
public final class PieceFactory {
    private static final Map<StoneColor, Piece> CACHE = new EnumMap<StoneColor, Piece>(StoneColor.class);

    static {
        for (StoneColor color : StoneColor.values()) {
            CACHE.put(color, new Piece(color));
        }
    }

    private PieceFactory() {
    }

    public static Piece get(StoneColor color) {
        StoneColor key = color == null ? StoneColor.EMPTY : color;
        return CACHE.get(key);
    }

    public static Piece black() {
        return get(StoneColor.BLACK);
    }

    public static Piece white() {
        return get(StoneColor.WHITE);
    }

    public static Piece empty() {
        return get(StoneColor.EMPTY);
    }
}
