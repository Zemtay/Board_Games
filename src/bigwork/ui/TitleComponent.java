package bigwork.ui;

/**
 * 标题与图例组件。
 */
public final class TitleComponent implements UIComponent {
    @Override
    public void render(StringBuilder out, RenderContext context) {
        String line = System.lineSeparator();
        out.append("========== 棋类对战平台（第一阶段） ==========").append(line);
        out.append("图例：● 黑方   ○ 白方   · 空位   * 最近落子").append(line);
        out.append("-------------------------------------------").append(line);
    }
}
