package bigwork.core;

import bigwork.common.StoneColor;

/**
 * 规则执行后的结果。只描述“发生了什么”，不负责修改游戏状态。
 */
public final class MoveOutcome {
    private final boolean finished;
    private final StoneColor winner;
    private final String message;
    private final int capturedCount;

    private MoveOutcome(boolean finished, StoneColor winner, String message, int capturedCount) {
        this.finished = finished;
        this.winner = winner;
        this.message = message;
        this.capturedCount = capturedCount;
    }

    public static MoveOutcome continueGame(String message, int capturedCount) {
        return new MoveOutcome(false, null, message, capturedCount);
    }

    public static MoveOutcome finish(StoneColor winner, String message, int capturedCount) {
        return new MoveOutcome(true, winner, message, capturedCount);
    }

    public static MoveOutcome draw(String message, int capturedCount) {
        return new MoveOutcome(true, null, message, capturedCount);
    }

    public boolean isFinished() {
        return finished;
    }

    public StoneColor getWinner() {
        return winner;
    }

    public String getMessage() {
        return message;
    }

    public int getCapturedCount() {
        return capturedCount;
    }
}
