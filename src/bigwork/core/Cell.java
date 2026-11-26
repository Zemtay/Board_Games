package bigwork.core;

import bigwork.common.Position;

/**
 * 棋盘单元格，供迭代器向界面提供“位置 + 棋子”的只读视图。
 */
public final class Cell {
    private final Position position;
    private final Piece piece;

    public Cell(Position position, Piece piece) {
        this.position = position;
        this.piece = piece;
    }

    public Position getPosition() {
        return position;
    }

    public Piece getPiece() {
        return piece;
    }
}
