package bigwork.rule;

import bigwork.common.Move;
import bigwork.core.Game;
import bigwork.core.MoveOutcome;

import java.io.Serializable;

/**
 * 棋类规则策略。
 * <p>
 * 不同棋类通过实现该接口接入同一个 Game 模板，客户端和 Game 都不需要知道具体棋种。
 */
public interface RuleStrategy extends Serializable {

    /** 规则描述，用于界面展示。 */
    String description();

    /** 判断一步棋是否合法。 */
    ValidationResult validate(Game game, Move move);

    /** 执行一步合法棋并返回结果；实现可以修改 game 的棋盘状态。 */
    MoveOutcome apply(Game game, Move move);
}
