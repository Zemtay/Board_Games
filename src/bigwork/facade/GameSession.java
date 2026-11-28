package bigwork.facade;

import bigwork.common.GamePhase;
import bigwork.common.Move;
import bigwork.common.Result;
import bigwork.core.Game;
import bigwork.factory.GameFactory;
import bigwork.persist.MementoRepository;
import bigwork.persist.SaveLoadException;
import bigwork.session.FinishedState;
import bigwork.session.NotStartedState;
import bigwork.session.PlayingState;
import bigwork.session.SessionState;

/**
 * 会话上下文。
 * <p>
 * 它持有当前棋局并通过状态对象约束指令；状态的切换对客户端完全透明。
 */
public final class GameSession {
    private final GameFactory factory;
    private final MementoRepository repository;
    private SessionState state;
    private Game game;

    public GameSession(GameFactory factory, MementoRepository repository) {
        if (factory == null || repository == null) {
            throw new IllegalArgumentException("工厂与仓库不能为空");
        }
        this.factory = factory;
        this.repository = repository;
        this.state = NotStartedState.getInstance();
    }

    public Result start(String type, int size) {
        return state.start(this, type, size);
    }

    /**
     * 图形界面的“开始新局”入口：不论当前阶段，直接以指定棋种和尺寸创建新棋局。
     * <p>
     * 与 start 的区别是绕过阶段约束，用于 GUI 中切换棋种后立即开新局；
     * 命令行仍通过 start/restart 遵循状态模式约束。
     */
    public Result startNewGame(String type, int size) {
        return performStart(type, size);
    }

    public Result restart() {
        return state.restart(this);
    }

    public Result place(Move move) {
        return state.place(this, move);
    }

    public Result pass() {
        return state.pass(this);
    }

    public Result undo() {
        return state.undo(this);
    }

    public Result resign() {
        return state.resign(this);
    }

    public Result save(String path) {
        return state.save(this, path);
    }

    public Result load(String path) {
        return state.load(this, path);
    }

    public Result status() {
        return state.status(this);
    }

    public Game getCurrentGame() {
        return game;
    }

    // ------- 以下方法供各 SessionState 调用，客户端不应直接使用 -------

    public Result performStart(String type, int size) {
        try {
            game = factory.create(type, size);
            state = PlayingState.getInstance();
            return Result.ok("已开始 " + game.getType().getDisplayName()
                    + "，棋盘 " + size + "×" + size + "，黑方先行。");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    public Result performRestart() {
        if (game == null) {
            return Result.error("当前没有棋局，无法重新开始。");
        }
        return performStart(game.getType().getKey(), game.getSize());
    }

    public Result performPlace(Move move) {
        if (game == null) {
            return Result.error("尚未开始游戏，无法落子。");
        }
        Result result = game.play(move);
        syncState();
        return result;
    }

    public Result performUndo() {
        if (game == null) {
            return Result.error("尚未开始游戏，无法悔棋。");
        }
        return game.undo();
    }

    public Result performResign() {
        if (game == null) {
            return Result.error("尚未开始游戏，无法认负。");
        }
        Result result = game.resign(game.getCurrentPlayer());
        syncState();
        return result;
    }

    public Result performSave(String path) {
        if (game == null) {
            return Result.error("当前没有可保存的棋局。");
        }
        try {
            return repository.save(game, path);
        } catch (SaveLoadException e) {
            return Result.error(e.getMessage());
        }
    }

    public Result performLoad(String path) {
        try {
            Game loaded = repository.load(path);
            game = loaded;
            boolean finished = loaded.getPhase() == GamePhase.FINISHED;
            state = finished ? FinishedState.getInstance() : PlayingState.getInstance();
            String message = "已从存档恢复局面：" + path.trim()
                    + "，当前为 " + loaded.getType().getDisplayName() + "。";
            if (finished) {
                message += " 该存档是已结束的棋局，如需继续对局请点击「重新开始」或「开始新局」。";
            }
            return Result.ok(message);
        } catch (SaveLoadException e) {
            return Result.error(e.getMessage());
        }
    }

    public Result performStatus() {
        if (game == null) {
            return Result.ok("尚未开始游戏。输入 start <gomoku|go> <8-19> 开始。");
        }
        String winner = game.getWinner() == null ? "无" : game.getWinner().label();
        return Result.ok("当前棋局：" + game.getType().getDisplayName()
                + " " + game.getSize() + "×" + game.getSize()
                + "，阶段=" + game.getPhase().label()
                + "，行棋方=" + game.getCurrentPlayer().label()
                + "，胜者=" + winner
                + "，剩余悔棋=" + game.getRemainingUndo() + " 步。");
    }

    public void setState(SessionState state) {
        if (state != null) {
            this.state = state;
        }
    }

    /** 规则判定终局后，把会话状态切换到已结束。 */
    public void syncState() {
        if (game != null && game.getPhase() == GamePhase.FINISHED) {
            state = FinishedState.getInstance();
        }
    }
}
