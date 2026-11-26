package bigwork.ui;

/**
 * 界面组件接口。所有组件都只负责渲染，不修改后端状态。
 */
public interface UIComponent {
    void render(StringBuilder out, RenderContext context);
}
