package bigwork.rule;

import bigwork.common.Move;
import bigwork.common.Position;
import bigwork.common.StoneColor;
import bigwork.core.Board;
import bigwork.core.Game;
import bigwork.core.MoveOutcome;

/**
 * 五子棋规则：交替落子、横竖斜连五获胜、棋盘满平局、不允许虚着。
 */
public final class GomokuRule implements RuleStrategy {
    private static final long serialVersionUID = 1L;

    private static final int[][] DIRECTIONS = {
            {1, 0}, {0, 1}, {1, 1}, {1, -1}
    };

    @Override
    public String description() {
        return "五子棋：横、竖、斜任意方向连成五子获胜；棋盘占满则平局。";
    }

    @Override
    public ValidationResult validate(Game game, Move move) {
        if (move.isPass()) {
            return ValidationResult.error("五子棋不允许虚着，请在指定位置落子。");
        }
        Position position = move.getPosition();
        Board board = game.getBoard();
        if (!board.isInside(position)) {
            return ValidationResult.error("落子位置 " + position + " 超出棋盘范围。");
        }
        if (!board.isEmpty(position)) {
            return ValidationResult.error("位置 " + position + " 已有棋子，请重新选择。");
        }
        return ValidationResult.ok("落子位置合法。");
    }

    @Override
    public MoveOutcome apply(Game game, Move move) {
        Board board = game.getBoard();
        StoneColor color = game.getCurrentPlayer();
        board.place(move.getPosition(), color);

        if (hasFive(board, move.getPosition(), color)) {
            return MoveOutcome.finish(color, color.label() + "连成五子，获胜！", 0);
        }
        if (board.isFull()) {
            return MoveOutcome.draw("棋盘已被占满，本局平局。", 0);
        }
        return MoveOutcome.continueGame("落子成功。", 0);
    }

    private boolean hasFive(Board board, Position last, StoneColor color) {
        for (int[] direction : DIRECTIONS) {
            int dx = direction[0];
            int dy = direction[1];
            int count = 1 + countDirection(board, last, dx, dy, color)
                    + countDirection(board, last, -dx, -dy, color);
            if (count >= 5) {
                return true;
            }
        }
        return false;
    }

    private int countDirection(Board board, Position start, int dx, int dy, StoneColor color) {
        int count = 0;
        Position current = Position.of(start.getX() + dx, start.getY() + dy);
        while (board.isInside(current) && board.getColor(current) == color) {
            count++;
            current = Position.of(current.getX() + dx, current.getY() + dy);
        }
        return count;
    }
}
