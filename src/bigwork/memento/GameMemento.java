package bigwork.memento;

import bigwork.common.GamePhase;
import bigwork.common.Move;
import bigwork.common.StoneColor;
import bigwork.core.Board;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 棋局备忘录：保存某一时刻的完整局面。
 * <p>
 * 该对象是不可变快照，既用于悔棋，也用于存档文件。
 */
public final class GameMemento implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Board board;
    private final StoneColor currentPlayer;
    private final GamePhase phase;
    private final StoneColor winner;
    private final String message;
    private final int consecutivePasses;
    private final List<String> moveLog;
    private final Move lastMove;

    public GameMemento(Board board, StoneColor currentPlayer, GamePhase phase, StoneColor winner,
                       String message, int consecutivePasses, List<String> moveLog, Move lastMove) {
        if (board == null) {
            throw new IllegalArgumentException("棋盘快照不能为空");
        }
        this.board = board.copy();
        this.currentPlayer = currentPlayer;
        this.phase = phase;
        this.winner = winner;
        this.message = message;
        this.consecutivePasses = consecutivePasses;
        this.moveLog = Collections.unmodifiableList(new ArrayList<String>(moveLog));
        this.lastMove = lastMove;
    }

    public Board getBoard() {
        return board;
    }

    public StoneColor getCurrentPlayer() {
        return currentPlayer;
    }

    public GamePhase getPhase() {
        return phase;
    }

    public StoneColor getWinner() {
        return winner;
    }

    public String getMessage() {
        return message;
    }

    public int getConsecutivePasses() {
        return consecutivePasses;
    }

    public List<String> getMoveLog() {
        return moveLog;
    }

    public Move getLastMove() {
        return lastMove;
    }
}
