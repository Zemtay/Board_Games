package bigwork.memento;

import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;

/**
 * 备忘录管理者：维护悔棋栈与悔棋次数上限。
 * 它不解释备忘录内容，只负责保存和取出。
 */
public final class Caretaker implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Deque<GameMemento> history = new ArrayDeque<GameMemento>();
    private final int undoLimit;
    private int undoCount;

    public Caretaker(int undoLimit) {
        if (undoLimit < 0) {
            throw new IllegalArgumentException("悔棋上限不能为负数");
        }
        this.undoLimit = undoLimit;
    }

    public void push(GameMemento memento) {
        if (memento != null) {
            history.push(memento);
        }
    }

    public boolean isEmpty() {
        return history.isEmpty();
    }

    public boolean canUndo() {
        return !history.isEmpty() && undoCount < undoLimit;
    }

    public GameMemento pop() {
        return history.pop();
    }

    public void recordUndo() {
        undoCount++;
    }

    public int remainingUndo() {
        return Math.max(0, undoLimit - undoCount);
    }

    /** 按栈从栈顶开始取第 index 个快照，0 表示上一次落子之前。 */
    public GameMemento peek(int index) {
        if (index < 0) {
            return null;
        }
        Iterator<GameMemento> iterator = history.iterator();
        int current = 0;
        while (iterator.hasNext()) {
            GameMemento memento = iterator.next();
            if (current == index) {
                return memento;
            }
            current++;
        }
        return null;
    }

    public void clear() {
        history.clear();
        undoCount = 0;
    }
}
