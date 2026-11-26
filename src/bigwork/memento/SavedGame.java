package bigwork.memento;

import java.io.Serializable;

/**
 * 存档文件的数据载体。包含版本号，便于后续阶段扩展时做兼容检查。
 */
public final class SavedGame implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int CURRENT_VERSION = 1;

    private final int version;
    private final String gameTypeKey;
    private final int boardSize;
    private final GameMemento memento;
    private final long savedAt;

    public SavedGame(String gameTypeKey, int boardSize, GameMemento memento) {
        this.version = CURRENT_VERSION;
        this.gameTypeKey = gameTypeKey;
        this.boardSize = boardSize;
        this.memento = memento;
        this.savedAt = System.currentTimeMillis();
    }

    public int getVersion() {
        return version;
    }

    public String getGameTypeKey() {
        return gameTypeKey;
    }

    public int getBoardSize() {
        return boardSize;
    }

    public GameMemento getMemento() {
        return memento;
    }

    public long getSavedAt() {
        return savedAt;
    }
}
