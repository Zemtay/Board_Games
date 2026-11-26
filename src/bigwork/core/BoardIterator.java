package bigwork.core;

import bigwork.common.Position;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * 棋盘迭代器。界面和规则可以通过它遍历棋盘，而无需了解二维数组结构。
 */
public final class BoardIterator implements Iterator<Cell> {
    private final Board board;
    private int x;
    private int y;

    public BoardIterator(Board board) {
        this.board = board;
        this.x = 0;
        this.y = 0;
    }

    @Override
    public boolean hasNext() {
        return x < board.getSize();
    }

    @Override
    public Cell next() {
        if (!hasNext()) {
            throw new NoSuchElementException("棋盘已遍历完毕");
        }
        Cell cell = new Cell(Position.of(x, y), board.get(Position.of(x, y)));
        y++;
        if (y >= board.getSize()) {
            y = 0;
            x++;
        }
        return cell;
    }

    @Override
    public void remove() {
        throw new UnsupportedOperationException("棋盘迭代器不支持删除");
    }
}
