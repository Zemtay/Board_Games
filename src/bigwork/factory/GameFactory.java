package bigwork.factory;

import bigwork.common.GameType;
import bigwork.core.Game;
import bigwork.rule.GoRule;
import bigwork.rule.GomokuRule;
import bigwork.rule.RuleStrategy;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 简单工厂：根据棋类名称创建对应规则的 Game 对象。
 * 客户端只接触工厂，不直接 new 具体规则。
 */
public final class GameFactory {
    public static final int MIN_SIZE = 8;
    public static final int MAX_SIZE = 19;

    private final Map<GameType, RuleStrategy> strategies = new EnumMap<GameType, RuleStrategy>(GameType.class);

    public GameFactory() {
        strategies.put(GameType.GOMOKU, new GomokuRule());
        strategies.put(GameType.GO, new GoRule());
    }

    public Game create(String typeKey, int size) {
        GameType type = GameType.fromKey(typeKey);
        if (type == null) {
            throw new IllegalArgumentException("不支持的棋类：" + typeKey + "。可选：" + supportedKeys());
        }
        return create(type, size);
    }

    public Game create(GameType type, int size) {
        if (type == null) {
            throw new IllegalArgumentException("棋类类型不能为空");
        }
        if (!isValidSize(size)) {
            throw new IllegalArgumentException("棋盘大小必须是 " + MIN_SIZE + " 到 " + MAX_SIZE + " 之间的整数，当前为：" + size);
        }
        RuleStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalArgumentException("棋类 " + type.getDisplayName() + " 尚未注册规则策略");
        }
        return new Game(type, size, strategy);
    }

    public boolean isValidSize(int size) {
        return size >= MIN_SIZE && size <= MAX_SIZE;
    }

    public boolean isSupported(String typeKey) {
        return GameType.fromKey(typeKey) != null;
    }

    public List<String> supportedKeys() {
        List<String> keys = new ArrayList<String>();
        for (GameType type : GameType.values()) {
            keys.add(type.getKey().toLowerCase(Locale.ROOT));
        }
        return keys;
    }
}
