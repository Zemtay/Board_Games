package bigwork.core;

import bigwork.common.Position;
import bigwork.common.StoneColor;

import java.io.Serializable;
import java.util.Iterator;

/**
 * 棋盘。只负责格子状态和基本访问，不包含任何棋类规则。
 */
public final class Board implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int size;
    private final Piece[][] cells;

    public Board(int size) {
        if (size < 8 || size > 19) {
            throw new IllegalArgumentException("棋盘大小必须在 8 到 19 之间");
        }
        this.size = size;
        this.cells = new Piece[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                cells[i][j] = PieceFactory.empty();
            }
        }
    }

    private Board(int size, Piece[][] source) {
        this.size = size;
        this.cells = new Piece[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                cells[i][j] = source[i][j];
            }
        }
    }

    public int getSize() {
        return size;
    }

    public boolean isInside(Position position) {
        if (position == null) {
            return false;
        }
        int x = position.getX();
        int y = position.getY();
        return x >= 0 && y >= 0 && x < size && y < size;
    }

    public Piece get(Position position) {
        if (!isInside(position)) {
            return PieceFactory.empty();
        }
        return cells[position.getX()][position.getY()];
    }

    public StoneColor getColor(Position position) {
        return get(position).color();
    }

    public void set(Position position, Piece piece) {
        if (!isInside(position)) {
            throw new IllegalArgumentException("位置超出棋盘范围：" + position);
        }
        cells[position.getX()][position.getY()] = piece == null ? PieceFactory.empty() : piece;
    }

    public void place(Position position, StoneColor color) {
        set(position, PieceFactory.get(color));
    }

    public void remove(Position position) {
        set(position, PieceFactory.empty());
    }

    public boolean isEmpty(Position position) {
        return isInside(position) && get(position).isEmpty();
    }

    public boolean isFull() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (cells[i][j].isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    public Board copy() {
        return new Board(size, cells);
    }

    public StoneColor[][] toColorMatrix() {
        StoneColor[][] matrix = new StoneColor[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                matrix[i][j] = cells[i][j].color();
            }
        }
        return matrix;
    }

    public Iterator<Cell> iterator() {
        return new BoardIterator(this);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Board)) {
            return false;
        }
        Board other = (Board) obj;
        if (size != other.size) {
            return false;
        }
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (cells[i][j].color() != other.cells[i][j].color()) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        int result = size;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                result = 31 * result + cells[i][j].color().hashCode();
            }
        }
        return result;
    }
}
