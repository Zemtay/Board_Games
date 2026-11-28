package bigwork.facade;

import bigwork.common.GameViewData;
import bigwork.common.Move;
import bigwork.common.Position;
import bigwork.common.Result;
import bigwork.core.Game;
import bigwork.factory.GameFactory;
import bigwork.persist.MementoRepository;

/**
 * 应用外观。
 * <p>
 * 客户端只调用本类的方法，不接触 GameSession、规则、棋盘或存档实现。
 * 这是前后端分离的关键接口。
 */
public final class GameFacade {
    private final GameFactory factory;
    private final GameSession session;

    public GameFacade() {
        this(new GameFactory());
    }

    public GameFacade(GameFactory factory) {
        if (factory == null) {
            throw new IllegalArgumentException("GameFactory 不能为空");
        }
        this.factory = factory;
        this.session = new GameSession(factory, new MementoRepository(factory));
    }

    public Result start(String type, int size) {
        return session.start(type, size);
    }

    /** GUI 专用：任意阶段均可按选定棋种和大小开始新局，当前对局会被放弃。 */
    public Result startNewGame(String type, int size) {
        return session.startNewGame(type, size);
    }

    public Result restart() {
        return session.restart();
    }

    /** row、col 使用界面上的 1 基坐标，语义为“先行后列”。 */
    public Result place(int row, int col) {
        return session.place(Move.place(Position.of(col - 1, row - 1)));
    }

    public Result pass() {
        return session.pass();
    }

    public Result undo() {
        return session.undo();
    }

    public Result resign() {
        return session.resign();
    }

    public Result save(String path) {
        return session.save(path);
    }

    public Result load(String path) {
        return session.load(path);
    }

    public Result status() {
        return session.status();
    }

    public GameViewData getViewData() {
        Game game = session.getCurrentGame();
        return game == null ? GameViewData.empty() : game.toViewData();
    }

    public int getBoardSize() {
        Game game = session.getCurrentGame();
        return game == null ? 0 : game.getSize();
    }

    public boolean isGameStarted() {
        return session.getCurrentGame() != null;
    }

    public boolean isValidBoardSize(int size) {
        return factory.isValidSize(size);
    }
}
