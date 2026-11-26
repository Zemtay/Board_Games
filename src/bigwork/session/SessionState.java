package bigwork.session;

import bigwork.common.Move;
import bigwork.common.Result;
import bigwork.facade.GameSession;

/**
 * 棋局阶段状态的基类。
 * <p>
 * 默认实现统一返回“当前阶段不允许该操作”，具体状态只覆写自己允许的动作。
 */
public class SessionState {

    public Result start(GameSession session, String type, int size) {
        return Result.error("当前棋局尚未结束，请使用 restart 重新开始，或先结束本局。");
    }

    public Result restart(GameSession session) {
        return Result.error("尚未开始游戏，无法重新开始；请使用 start。");
    }

    public Result place(GameSession session, Move move) {
        return Result.error("当前阶段不能落子。");
    }

    public Result pass(GameSession session) {
        return Result.error("当前阶段不能虚着。");
    }

    public Result undo(GameSession session) {
        return Result.error("当前阶段不能悔棋。");
    }

    public Result resign(GameSession session) {
        return Result.error("当前阶段不能认负。");
    }

    public Result save(GameSession session, String path) {
        return session.performSave(path);
    }

    public Result load(GameSession session, String path) {
        return session.performLoad(path);
    }

    public Result status(GameSession session) {
        return session.performStatus();
    }
}
