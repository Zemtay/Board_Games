package bigwork.session;

import bigwork.common.Result;
import bigwork.facade.GameSession;

/**
 * 已结束状态：允许重新开始新局、保存、读取、查看状态；不允许继续行棋或悔棋。
 */
public final class FinishedState extends SessionState {
    private static final FinishedState INSTANCE = new FinishedState();

    private FinishedState() {
    }

    public static FinishedState getInstance() {
        return INSTANCE;
    }

    @Override
    public Result start(GameSession session, String type, int size) {
        return session.performStart(type, size);
    }

    @Override
    public Result restart(GameSession session) {
        return session.performRestart();
    }
}
