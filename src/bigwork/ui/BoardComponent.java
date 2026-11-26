package bigwork.ui;

import bigwork.common.GameViewData;
import bigwork.common.Position;

/**
 * 棋盘组件。通过 GameViewData 渲染，不知道具体棋类规则。
 */
public final class BoardComponent implements UIComponent {
    @Override
    public void render(StringBuilder out, RenderContext context) {
        String line = System.lineSeparator();
        GameViewData data = context.getData();
        out.append("棋盘：").append(line);

        if (!data.isGameExists() || data.getSize() == 0) {
            out.append("  （尚未开始游戏）").append(line);
            return;
        }

        int size = data.getSize();
        out.append("   ");
        for (int x = 1; x <= size; x++) {
            out.append(String.format("%3d", x));
        }
        out.append(line);

        Position last = data.getLastPosition();
        for (int y = 0; y < size; y++) {
            out.append(String.format("%2d ", y + 1));
            for (int x = 0; x < size; x++) {
                String symbol = data.getBoardColor(x, y).symbol();
                if (last != null && last.getX() == x && last.getY() == y) {
                    symbol = symbol + "*";
                } else {
                    symbol = symbol + " ";
                }
                out.append(String.format("%3s", symbol));
            }
            out.append(line);
        }
    }
}
