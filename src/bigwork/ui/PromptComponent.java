package bigwork.ui;

/**
 * 输入提示组件。
 */
public final class PromptComponent implements UIComponent {
    @Override
    public void render(StringBuilder out, RenderContext context) {
        out.append("请输入指令 > ");
    }
}
