package bigwork.ui;

import java.util.List;

/**
 * 界面建造者：根据设计蓝图创建组件树。
 */
public final class UIComponentBuilder {
    public ConsoleView build(ConsoleUIDesign design) {
        if (design == null) {
            throw new IllegalArgumentException("界面设计不能为空");
        }
        CompositeComponent root = new CompositeComponent("console-root");
        List<ConsoleUIDesign.ComponentType> order = design.getComponents();
        for (ConsoleUIDesign.ComponentType type : order) {
            root.add(createComponent(type));
        }
        return new ConsoleView(root);
    }

    private UIComponent createComponent(ConsoleUIDesign.ComponentType type) {
        switch (type) {
            case TITLE:
                return new TitleComponent();
            case STATUS:
                return new StatusComponent();
            case BOARD:
                return new BoardComponent();
            case MOVE_LOG:
                return new MoveLogComponent();
            case FEEDBACK:
                return new FeedbackComponent();
            case HELP:
                return new HelpComponent();
            case PROMPT:
                return new PromptComponent();
            default:
                throw new IllegalArgumentException("未知界面组件：" + type);
        }
    }
}
