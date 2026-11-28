package bigwork.ui;

/**
 * 操作提示组件。可通过 tips 指令隐藏或重新显示。
 */
public final class HelpComponent implements UIComponent {
    @Override
    public void render(StringBuilder out, RenderContext context) {
        String line = System.lineSeparator();
        if (!context.isTipsVisible()) {
            out.append("提示已隐藏（输入 tips 可重新显示）。").append(line);
            return;
        }
        out.append("可用指令：").append(line);
        out.append("  start <gomoku|go> <8-19>   开始新游戏").append(line);
        out.append("  restart                    重新开始当前棋局").append(line);
        out.append("  play <行> <列>             在指定行列落子，先行后列，均从 1 开始").append(line);
        out.append("  pass                       虚着（仅围棋）").append(line);
        out.append("  undo                       悔棋一步，每局最多 3 步").append(line);
        out.append("  resign                     投子认负").append(line);
        out.append("  save <文件名>              保存当前局面").append(line);
        out.append("  load <文件名>              读取存档覆盖当前局面").append(line);
        out.append("  status / help / tips / exit").append(line);
    }
}
