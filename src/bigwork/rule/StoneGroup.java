package bigwork.rule;

import bigwork.common.Position;

import java.util.HashSet;
import java.util.Set;

/**
 * 围棋中的一块棋：相连棋子集合及其气集合。
 */
public final class StoneGroup {
    private final Set<Position> stones = new HashSet<Position>();
    private final Set<Position> liberties = new HashSet<Position>();

    public void addStone(Position position) {
        stones.add(position);
    }

    public void addLiberty(Position position) {
        liberties.add(position);
    }

    public Set<Position> getStones() {
        return stones;
    }

    public Set<Position> getLiberties() {
        return liberties;
    }

    public boolean hasLiberty() {
        return !liberties.isEmpty();
    }
}
