package bigwork.ui;

/**
 * 上一条指令的反馈组件。
 */
public final class FeedbackComponent implements UIComponent {
    @Override
    public void render(StringBuilder out, RenderContext context) {
        String line = System.lineSeparator();
        out.append("-------------------------------------------").append(line);
        out.append("反馈：").append(context.getFeedback().isEmpty() ? "（无）" : context.getFeedback()).append(line);
    }
}
