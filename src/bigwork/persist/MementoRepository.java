package bigwork.persist;

import bigwork.common.GameType;
import bigwork.common.Result;
import bigwork.core.Game;
import bigwork.factory.GameFactory;
import bigwork.memento.GameMemento;
import bigwork.memento.SavedGame;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * 局面仓库：把 GameMemento 序列化到文件，或从文件恢复为新的 Game。
 * 后端规则对象由 GameFactory 重新注入，存档文件不保存规则实例。
 */
public final class MementoRepository {
    private final GameFactory factory;

    public MementoRepository(GameFactory factory) {
        if (factory == null) {
            throw new IllegalArgumentException("GameFactory 不能为空");
        }
        this.factory = factory;
    }

    public Result save(Game game, String path) throws SaveLoadException {
        if (game == null) {
            throw new SaveLoadException("当前没有可保存的棋局。");
        }
        File file = resolveFile(path);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new SaveLoadException("无法创建存档目录：" + parent.getAbsolutePath());
        }

        SavedGame saved = new SavedGame(game.getType().getKey(), game.getSize(), game.createMemento());
        try {
            ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file));
            try {
                out.writeObject(saved);
                out.flush();
            } finally {
                out.close();
            }
        } catch (IOException e) {
            throw new SaveLoadException("保存局面失败：" + e.getMessage(), e);
        }
        return Result.ok("局面已保存到：" + file.getAbsolutePath());
    }

    public Game load(String path) throws SaveLoadException {
        File file = resolveFile(path);
        if (!file.exists() || !file.isFile()) {
            throw new SaveLoadException("存档文件不存在：" + file.getAbsolutePath());
        }

        Object object;
        try {
            ObjectInputStream in = new ObjectInputStream(new FileInputStream(file));
            try {
                object = in.readObject();
            } finally {
                in.close();
            }
        } catch (IOException e) {
            throw new SaveLoadException("读取存档失败：" + e.getMessage(), e);
        } catch (ClassNotFoundException e) {
            throw new SaveLoadException("存档格式无法识别：" + e.getMessage(), e);
        }

        if (!(object instanceof SavedGame)) {
            throw new SaveLoadException("存档内容不是合法的棋局快照。");
        }
        SavedGame saved = (SavedGame) object;
        if (saved.getVersion() != SavedGame.CURRENT_VERSION) {
            throw new SaveLoadException("存档版本不兼容：文件版本 " + saved.getVersion()
                    + "，当前版本 " + SavedGame.CURRENT_VERSION + "。");
        }
        GameType type = GameType.fromKey(saved.getGameTypeKey());
        if (type == null) {
            throw new SaveLoadException("存档中的棋类无法识别：" + saved.getGameTypeKey());
        }
        if (!factory.isValidSize(saved.getBoardSize())) {
            throw new SaveLoadException("存档中的棋盘大小不合法：" + saved.getBoardSize());
        }

        GameMemento memento = saved.getMemento();
        if (memento == null || memento.getBoard() == null
                || memento.getBoard().getSize() != saved.getBoardSize()) {
            throw new SaveLoadException("存档中的局面数据不完整或棋盘大小不一致。");
        }

        Game game = factory.create(type, saved.getBoardSize());
        game.restore(memento);
        Result validation = game.validateLoadedState();
        if (!validation.isOk()) {
            throw new SaveLoadException(validation.getMessage());
        }
        return game;
    }

    private File resolveFile(String path) throws SaveLoadException {
        if (path == null || path.trim().isEmpty()) {
            throw new SaveLoadException("请先指定存档文件路径。");
        }
        return new File(path.trim());
    }
}
