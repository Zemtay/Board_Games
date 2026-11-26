package bigwork.ui;

import java.util.ArrayList;
import java.util.List;

/**
 * 合成组件：把多个界面组件组合成一棵树，递归渲染。
 */
public final class CompositeComponent implements UIComponent {
    private final String name;
    private final List<UIComponent> children = new ArrayList<UIComponent>();

    public CompositeComponent(String name) {
        this.name = name == null ? "root" : name;
    }

    public CompositeComponent add(UIComponent child) {
        if (child != null) {
            children.add(child);
        }
        return this;
    }

    @Override
    public void render(StringBuilder out, RenderContext context) {
        for (UIComponent child : children) {
            child.render(out, context);
        }
    }

    public String getName() {
        return name;
    }

    public int size() {
        return children.size();
    }
}
