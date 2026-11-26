package bigwork.ui;

import bigwork.common.GameViewData;

import java.util.List;

/**
 * 最近行棋记录组件。
 */
public final class MoveLogComponent implements UIComponent {
    private static final int MAX_LINES = 5;

    @Override
    public void render(StringBuilder out, RenderContext context) {
        String line = System.lineSeparator();
        GameViewData data = context.getData();
        List<String> log = data.getMoveLog();
        out.append("最近行棋：").append(line);
        if (log.isEmpty()) {
            out.append("  （暂无记录）").append(line);
            return;
        }
        int from = Math.max(0, log.size() - MAX_LINES);
        for (int i = from; i < log.size(); i++) {
            out.append("  ").append(i + 1).append(". ").append(log.get(i)).append(line);
        }
    }
}
