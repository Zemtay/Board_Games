package bigwork.ui;

import bigwork.common.GameViewData;

/**
 * 控制台视图门面。客户端只调用 render，不了解内部组件结构。
 */
public final class ConsoleView {
    private final CompositeComponent root;

    public ConsoleView(CompositeComponent root) {
        if (root == null) {
            throw new IllegalArgumentException("根组件不能为空");
        }
        this.root = root;
    }

    public static ConsoleView createDefault() {
        return new UIComponentBuilder().build(ConsoleUIDesign.standard());
    }

    public void render(GameViewData data, String feedback, boolean tipsVisible) {
        StringBuilder out = new StringBuilder();
        out.append(System.lineSeparator());
        root.render(out, new RenderContext(data, feedback, tipsVisible));
        out.append(System.lineSeparator());
        System.out.print(out.toString());
    }

    public int getComponentCount() {
        return root.size();
    }
}
