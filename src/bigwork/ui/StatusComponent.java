package bigwork.ui;

import bigwork.common.GameViewData;

/**
 * 对局状态组件。
 */
public final class StatusComponent implements UIComponent {
    @Override
    public void render(StringBuilder out, RenderContext context) {
        String line = System.lineSeparator();
        GameViewData data = context.getData();
        out.append("状态：").append(line);
        if (!data.isGameExists()) {
            out.append("  尚未开始游戏。").append(line);
            return;
        }
        out.append("  棋类：").append(data.getGameName())
                .append("   棋盘：").append(data.getSize()).append("×").append(data.getSize())
                .append("   阶段：").append(data.getPhase().label()).append(line);
        out.append("  当前行棋：").append(data.getCurrentPlayer().label())
                .append("   剩余悔棋：").append(data.getRemainingUndo()).append(" 步")
                .append("   连续虚着：").append(data.getConsecutivePasses()).append(" 手").append(line);
        out.append("  局面：").append(data.getResultMessage()).append(line);
        if (data.getWinner() != null) {
            out.append("  胜者：").append(data.getWinner().label()).append(line);
        }
        out.append("  规则：").append(data.getRuleDescription()).append(line);
    }
}
