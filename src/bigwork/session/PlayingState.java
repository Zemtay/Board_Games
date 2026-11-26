package bigwork.session;

import bigwork.common.Move;
import bigwork.common.Result;
import bigwork.facade.GameSession;

/**
 * 进行中状态：允许落子、虚着、悔棋、认负、重新开始、保存、读取、查看状态。
 */
public final class PlayingState extends SessionState {
    private static final PlayingState INSTANCE = new PlayingState();

    private PlayingState() {
    }

    public static PlayingState getInstance() {
        return INSTANCE;
    }

    @Override
    public Result restart(GameSession session) {
        return session.performRestart();
    }

    @Override
    public Result place(GameSession session, Move move) {
        return session.performPlace(move);
    }

    @Override
    public Result pass(GameSession session) {
        return session.performPlace(Move.pass());
    }

    @Override
    public Result undo(GameSession session) {
        return session.performUndo();
    }

    @Override
    public Result resign(GameSession session) {
        return session.performResign();
    }
}
