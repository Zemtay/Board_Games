package bigwork.rule;

import bigwork.common.Move;
import bigwork.common.Position;
import bigwork.common.StoneColor;
import bigwork.core.Board;
import bigwork.core.Game;
import bigwork.core.MoveOutcome;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Locale;
import java.util.Queue;
import java.util.Set;

/**
 * 围棋规则：提子、禁自杀、简单劫、虚着、双方连续虚着终局。
 * 胜负采用中国数子法，白棋贴 6.5 目。
 */
public final class GoRule implements RuleStrategy {
    private static final long serialVersionUID = 1L;

    private static final int[][] NEIGHBORS = {
            {1, 0}, {-1, 0}, {0, 1}, {0, -1}
    };
    private static final double KOMI = 6.5;

    @Override
    public String description() {
        return "围棋：提子、禁自杀、简单劫、可虚着；双方连续虚着终局；中国数子法，白贴 6.5 目。";
    }

    @Override
    public ValidationResult validate(Game game, Move move) {
        if (move.isPass()) {
            return ValidationResult.ok("虚着合法。");
        }
        Position position = move.getPosition();
        Board board = game.getBoard();
        if (!board.isInside(position)) {
            return ValidationResult.error("落子位置 " + position + " 超出棋盘范围。");
        }
        if (!board.isEmpty(position)) {
            return ValidationResult.error("位置 " + position + " 已有棋子，请重新选择。");
        }

        Board simulation = board.copy();
        StoneColor color = game.getCurrentPlayer();
        simulation.place(position, color);
        int captured = captureAround(simulation, position, color.opposite());

        StoneGroup ownGroup = findGroup(simulation, position);
        if (!ownGroup.hasLiberty()) {
            return ValidationResult.error("位置 " + position + " 是自杀手，不合法。");
        }

        if (captured == 1) {
            Board previousBoard = game.getPriorBoard(0);
            if (previousBoard != null && previousBoard.equals(simulation)) {
                return ValidationResult.error("位置 " + position + " 构成劫争，请先在别处落子。");
            }
        }
        return ValidationResult.ok("落子位置合法。");
    }

    @Override
    public MoveOutcome apply(Game game, Move move) {
        StoneColor color = game.getCurrentPlayer();

        if (move.isPass()) {
            int passes = game.getConsecutivePasses() + 1;
            game.setConsecutivePasses(passes);
            if (passes >= 2) {
                Score score = scoreChinese(game.getBoard());
                String message = color.label() + "虚着，双方连续虚着，棋局结束。" + score.getDescription();
                return MoveOutcome.finish(score.getWinner(), message, 0);
            }
            return MoveOutcome.continueGame(color.label() + "选择虚着，连续虚着 " + passes + " 手。", 0);
        }

        Board simulation = game.getBoard().copy();
        simulation.place(move.getPosition(), color);
        int captured = captureAround(simulation, move.getPosition(), color.opposite());
        game.setBoard(simulation);
        game.setConsecutivePasses(0);

        if (simulation.isFull()) {
            Score score = scoreChinese(simulation);
            return MoveOutcome.finish(score.getWinner(), "棋盘已满，棋局结束。" + score.getDescription(), captured);
        }

        String message = captured > 0
                ? "落子成功，提走 " + captured + " 子。"
                : "落子成功。";
        return MoveOutcome.continueGame(message, captured);
    }

    private int captureAround(Board board, Position placed, StoneColor opponent) {
        int total = 0;
        for (int[] offset : NEIGHBORS) {
            Position neighbor = Position.of(placed.getX() + offset[0], placed.getY() + offset[1]);
            if (!board.isInside(neighbor) || board.getColor(neighbor) != opponent) {
                continue;
            }
            StoneGroup group = findGroup(board, neighbor);
            if (!group.hasLiberty()) {
                for (Position stone : group.getStones()) {
                    board.remove(stone);
                }
                total += group.getStones().size();
            }
        }
        return total;
    }

    private StoneGroup findGroup(Board board, Position start) {
        StoneGroup group = new StoneGroup();
        StoneColor color = board.getColor(start);
        if (color == StoneColor.EMPTY) {
            return group;
        }

        Queue<Position> queue = new ArrayDeque<Position>();
        Set<Position> visited = new HashSet<Position>();
        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            Position current = queue.poll();
            group.addStone(current);
            for (int[] offset : NEIGHBORS) {
                Position neighbor = Position.of(current.getX() + offset[0], current.getY() + offset[1]);
                if (!board.isInside(neighbor)) {
                    continue;
                }
                StoneColor neighborColor = board.getColor(neighbor);
                if (neighborColor == StoneColor.EMPTY) {
                    group.addLiberty(neighbor);
                } else if (neighborColor == color && visited.add(neighbor)) {
                    queue.add(neighbor);
                }
            }
        }
        return group;
    }

    /** 中国数子法：棋盘上的棋子数 + 围空，白棋加 6.5 目贴目。 */
    private Score scoreChinese(Board board) {
        int black = 0;
        int white = 0;
        int size = board.getSize();
        boolean[][] visited = new boolean[size][size];

        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                StoneColor color = board.getColor(Position.of(x, y));
                if (color == StoneColor.BLACK) {
                    black++;
                } else if (color == StoneColor.WHITE) {
                    white++;
                }
            }
        }

        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                if (visited[x][y] || board.getColor(Position.of(x, y)) != StoneColor.EMPTY) {
                    continue;
                }
                Territory territory = floodFillTerritory(board, visited, Position.of(x, y));
                if (territory.touchesBlack && !territory.touchesWhite) {
                    black += territory.size;
                } else if (territory.touchesWhite && !territory.touchesBlack) {
                    white += territory.size;
                }
            }
        }

        double whiteScore = white + KOMI;
        StoneColor winner = black > whiteScore ? StoneColor.BLACK
                : (whiteScore > black ? StoneColor.WHITE : null);
        String result = winner == null ? "平局" : winner.label() + "获胜";
        String description = String.format(Locale.ROOT,
                "中国数子：黑 %d 目，白 %.1f 目（含 %.1f 贴目），%s。",
                black, whiteScore, KOMI, result);
        return new Score(winner, description, black, whiteScore);
    }

    private Territory floodFillTerritory(Board board, boolean[][] visited, Position start) {
        Territory territory = new Territory();
        Queue<Position> queue = new ArrayDeque<Position>();
        queue.add(start);
        visited[start.getX()][start.getY()] = true;

        while (!queue.isEmpty()) {
            Position current = queue.poll();
            territory.size++;
            for (int[] offset : NEIGHBORS) {
                Position neighbor = Position.of(current.getX() + offset[0], current.getY() + offset[1]);
                if (!board.isInside(neighbor)) {
                    continue;
                }
                StoneColor color = board.getColor(neighbor);
                if (color == StoneColor.EMPTY) {
                    if (!visited[neighbor.getX()][neighbor.getY()]) {
                        visited[neighbor.getX()][neighbor.getY()] = true;
                        queue.add(neighbor);
                    }
                } else if (color == StoneColor.BLACK) {
                    territory.touchesBlack = true;
                } else {
                    territory.touchesWhite = true;
                }
            }
        }
        return territory;
    }

    private static final class Territory {
        private int size;
        private boolean touchesBlack;
        private boolean touchesWhite;
    }

    /** 终局得分封装。 */
    public static final class Score {
        private final StoneColor winner;
        private final String description;
        private final int black;
        private final double white;

        private Score(StoneColor winner, String description, int black, double white) {
            this.winner = winner;
            this.description = description;
            this.black = black;
            this.white = white;
        }

        public StoneColor getWinner() {
            return winner;
        }

        public String getDescription() {
            return description;
        }

        public int getBlack() {
            return black;
        }

        public double getWhite() {
            return white;
        }
    }
}
