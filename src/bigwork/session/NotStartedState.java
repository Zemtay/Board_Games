package bigwork.session;

import bigwork.common.Move;
import bigwork.common.Result;
import bigwork.facade.GameSession;

/**
 * 未开始状态：只允许 start 和 load。
 * load 继承自基类，读档后会直接切换到对应状态。
 */
public final class NotStartedState extends SessionState {
    private static final NotStartedState INSTANCE = new NotStartedState();

    private NotStartedState() {
    }

    public static NotStartedState getInstance() {
        return INSTANCE;
    }

    @Override
    public Result start(GameSession session, String type, int size) {
        return session.performStart(type, size);
    }

    @Override
    public Result place(GameSession session, Move move) {
        return Result.error("尚未开始游戏，无法落子。请先使用 start 指令。");
    }

    @Override
    public Result pass(GameSession session) {
        return Result.error("尚未开始游戏，无法虚着。请先使用 start 指令。");
    }

    @Override
    public Result undo(GameSession session) {
        return Result.error("尚未开始游戏，无法悔棋。请先使用 start 指令。");
    }

    @Override
    public Result resign(GameSession session) {
        return Result.error("尚未开始游戏，无法认负。请先使用 start 指令。");
    }
}
