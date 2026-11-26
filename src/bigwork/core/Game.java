package bigwork.core;

import bigwork.common.GamePhase;
import bigwork.common.GameType;
import bigwork.common.GameViewData;
import bigwork.common.Move;
import bigwork.common.Position;
import bigwork.common.Result;
import bigwork.common.StoneColor;
import bigwork.memento.Caretaker;
import bigwork.memento.GameMemento;
import bigwork.rule.RuleStrategy;
import bigwork.rule.ValidationResult;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 通用棋局对象。
 * <p>
 * 它只维护“所有棋类共有”的状态与流程，具体合法性、提子、胜负判断全部委托给
 * {@link RuleStrategy}。这是模板方法 + 策略模式的组合：新增棋类时无需修改本类。
 */
public class Game implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 每局最多悔棋 3 步，对应需求中的“悔棋次数超过限制”异常场景。 */
    public static final int UNDO_LIMIT = 3;

    private final GameType type;
    private final int size;
    private final RuleStrategy rules;

    private Board board;
    private StoneColor currentPlayer;
    private GamePhase phase;
    private StoneColor winner;
    private String message;
    private int consecutivePasses;
    private final Caretaker caretaker;
    private final List<String> moveLog;
    private Move lastMove;

    public Game(GameType type, int size, RuleStrategy rules) {
        if (type == null || rules == null) {
            throw new IllegalArgumentException("棋类类型和规则策略不能为空");
        }
        this.type = type;
        this.size = size;
        this.rules = rules;
        this.board = new Board(size);
        this.currentPlayer = StoneColor.BLACK;
        this.phase = GamePhase.PLAYING;
        this.winner = null;
        this.message = "黑方先行。";
        this.consecutivePasses = 0;
        this.caretaker = new Caretaker(UNDO_LIMIT);
        this.moveLog = new ArrayList<String>();
    }

    /**
     * 行棋模板方法：校验 -> 快照 -> 执行规则 -> 记录 -> 判胜/换手。
     */
    public Result play(Move move) {
        if (phase != GamePhase.PLAYING) {
            return Result.error("当前棋局不在进行中，无法行棋。");
        }
        if (move == null) {
            return Result.error("行棋动作不能为空。");
        }

        ValidationResult validation = rules.validate(this, move);
        if (!validation.isOk()) {
            return Result.error(validation.getMessage());
        }

        GameMemento before = createMemento();
        MoveOutcome outcome = rules.apply(this, move);
        caretaker.push(before);

        String notation = formatMove(move, currentPlayer, outcome.getCapturedCount());
        moveLog.add(notation);
        lastMove = move;

        if (outcome.isFinished()) {
            phase = GamePhase.FINISHED;
            winner = outcome.getWinner();
            message = outcome.getMessage();
        } else {
            currentPlayer = currentPlayer.opposite();
            message = outcome.getMessage();
        }
        return Result.ok(outcome.getMessage());
    }

    /** 悔棋一步；快照恢复由备忘录模式完成。 */
    public Result undo() {
        if (caretaker.isEmpty()) {
            return Result.error("没有可悔的棋步。");
        }
        if (!caretaker.canUndo()) {
            return Result.error("悔棋次数已达上限：每局最多 " + UNDO_LIMIT + " 步。");
        }
        GameMemento memento = caretaker.pop();
        caretaker.recordUndo();
        restore(memento);
        message = "已悔棋一步，剩余悔棋次数：" + caretaker.remainingUndo() + "。";
        return Result.ok(message);
    }

    /** 一方投子认负，棋局立即结束。 */
    public Result resign(StoneColor player) {
        if (phase != GamePhase.PLAYING) {
            return Result.error("当前棋局不在进行中，无法认负。");
        }
        StoneColor resigner = player == null ? currentPlayer : player;
        winner = resigner.opposite();
        phase = GamePhase.FINISHED;
        message = resigner.label() + "投子认负，" + winner.label() + "获胜。";
        return Result.ok(message);
    }

    public GameMemento createMemento() {
        return new GameMemento(
                board,
                currentPlayer,
                phase,
                winner,
                message,
                consecutivePasses,
                new ArrayList<String>(moveLog),
                lastMove
        );
    }

    public void restore(GameMemento memento) {
        if (memento == null) {
            throw new IllegalArgumentException("局面快照不能为空");
        }
        this.board = memento.getBoard().copy();
        this.currentPlayer = memento.getCurrentPlayer();
        this.phase = memento.getPhase();
        this.winner = memento.getWinner();
        this.message = memento.getMessage();
        this.consecutivePasses = memento.getConsecutivePasses();
        this.moveLog.clear();
        this.moveLog.addAll(memento.getMoveLog());
        this.lastMove = memento.getLastMove();
    }

    /** 读档后的完整性检查。 */
    public Result validateLoadedState() {
        if (board == null || board.getSize() != size) {
            return Result.error("存档棋盘大小与棋局不一致。");
        }
        if (currentPlayer == null || !currentPlayer.isPlayer()) {
            return Result.error("存档中的行棋方不合法。");
        }
        if (phase == null) {
            return Result.error("存档中的棋局阶段不合法。");
        }
        if (phase == GamePhase.FINISHED && winner == null && (message == null || message.indexOf("平局") < 0)) {
            return Result.error("存档中的终局信息不完整。");
        }
        return Result.ok("存档校验通过。");
    }

    public GameViewData toViewData() {
        Position lastPosition = null;
        if (lastMove != null && !lastMove.isPass()) {
            lastPosition = lastMove.getPosition();
        }
        return new GameViewData(
                type.getDisplayName(),
                rules.description(),
                size,
                board.toColorMatrix(),
                currentPlayer,
                phase,
                winner,
                message,
                moveLog,
                lastPosition,
                caretaker.remainingUndo(),
                consecutivePasses,
                true
        );
    }

    private String formatMove(Move move, StoneColor player, int capturedCount) {
        StringBuilder sb = new StringBuilder(player.label());
        if (move.isPass()) {
            sb.append(" 虚着");
        } else {
            sb.append(" 落子 ").append(move.getPosition());
        }
        if (capturedCount > 0) {
            sb.append("（提 ").append(capturedCount).append(" 子）");
        }
        return sb.toString();
    }

    public GameType getType() {
        return type;
    }

    public int getSize() {
        return size;
    }

    public Board getBoard() {
        return board;
    }

    public void setBoard(Board board) {
        if (board == null || board.getSize() != size) {
            throw new IllegalArgumentException("棋盘大小与棋局不一致");
        }
        this.board = board;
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

    public void setConsecutivePasses(int consecutivePasses) {
        this.consecutivePasses = consecutivePasses;
    }

    public RuleStrategy getRules() {
        return rules;
    }

    /** 取第 index 步之前的棋盘（0 = 上一步之前），用于简单劫判断。 */
    public Board getPriorBoard(int index) {
        GameMemento memento = caretaker.peek(index);
        return memento == null ? null : memento.getBoard();
    }

    public int getRemainingUndo() {
        return caretaker.remainingUndo();
    }
}
