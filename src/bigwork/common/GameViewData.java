package bigwork.common;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 后端传给界面的只读视图数据。
 * <p>
 * 客户端只依赖该 DTO，而不依赖具体 Game / GoRule / GomokuRule，
 * 因此可以用同一种界面渲染不同棋类（适配器思想）。
 */
public final class GameViewData implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String gameName;
    private final String ruleDescription;
    private final int size;
    private final StoneColor[][] board;
    private final StoneColor currentPlayer;
    private final GamePhase phase;
    private final StoneColor winner;
    private final String resultMessage;
    private final List<String> moveLog;
    private final Position lastPosition;
    private final int remainingUndo;
    private final int consecutivePasses;
    private final boolean gameExists;

    public GameViewData(String gameName, String ruleDescription, int size, StoneColor[][] board,
                        StoneColor currentPlayer, GamePhase phase, StoneColor winner, String resultMessage,
                        List<String> moveLog, Position lastPosition, int remainingUndo,
                        int consecutivePasses, boolean gameExists) {
        this.gameName = gameName == null ? "未选择" : gameName;
        this.ruleDescription = ruleDescription == null ? "" : ruleDescription;
        this.size = size;
        this.board = copyBoard(board);
        this.currentPlayer = currentPlayer;
        this.phase = phase == null ? GamePhase.NOT_STARTED : phase;
        this.winner = winner;
        this.resultMessage = resultMessage == null ? "" : resultMessage;
        this.moveLog = Collections.unmodifiableList(new ArrayList<String>(moveLog == null ? new ArrayList<String>() : moveLog));
        this.lastPosition = lastPosition;
        this.remainingUndo = remainingUndo;
        this.consecutivePasses = consecutivePasses;
        this.gameExists = gameExists;
    }

    /** 构造尚未开始游戏时的空视图。 */
    public static GameViewData empty() {
        return new GameViewData(
                "未选择",
                "输入 start <gomoku|go> <8-19> 开始游戏",
                0,
                new StoneColor[0][0],
                StoneColor.BLACK,
                GamePhase.NOT_STARTED,
                null,
                "等待开始游戏",
                new ArrayList<String>(),
                null,
                0,
                0,
                false
        );
    }

    private static StoneColor[][] copyBoard(StoneColor[][] source) {
        if (source == null || source.length == 0) {
            return new StoneColor[0][0];
        }
        StoneColor[][] copy = new StoneColor[source.length][source.length];
        for (int i = 0; i < source.length; i++) {
            for (int j = 0; j < source[i].length; j++) {
                copy[i][j] = source[i][j] == null ? StoneColor.EMPTY : source[i][j];
            }
        }
        return copy;
    }

    public String getGameName() {
        return gameName;
    }

    public String getRuleDescription() {
        return ruleDescription;
    }

    public int getSize() {
        return size;
    }

    public StoneColor getBoardColor(int x, int y) {
        if (x < 0 || y < 0 || x >= size || y >= size) {
            return StoneColor.EMPTY;
        }
        return board[x][y];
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

    public String getResultMessage() {
        return resultMessage;
    }

    public List<String> getMoveLog() {
        return moveLog;
    }

    public Position getLastPosition() {
        return lastPosition;
    }

    public int getRemainingUndo() {
        return remainingUndo;
    }

    public int getConsecutivePasses() {
        return consecutivePasses;
    }

    public boolean isGameExists() {
        return gameExists;
    }
}
