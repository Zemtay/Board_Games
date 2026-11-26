package bigwork.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 控制台界面设计蓝图。
 * <p>
 * 先声明组件顺序，再由 {@link UIComponentBuilder} 建造，体现“先设计后建造”。
 */
public final class ConsoleUIDesign {
    public enum ComponentType {
        TITLE,
        STATUS,
        BOARD,
        MOVE_LOG,
        FEEDBACK,
        HELP,
        PROMPT
    }

    private final List<ComponentType> components;

    private ConsoleUIDesign(List<ComponentType> components) {
        this.components = Collections.unmodifiableList(new ArrayList<ComponentType>(components));
    }

    public static ConsoleUIDesign standard() {
        List<ComponentType> list = new ArrayList<ComponentType>();
        list.add(ComponentType.TITLE);
        list.add(ComponentType.STATUS);
        list.add(ComponentType.BOARD);
        list.add(ComponentType.MOVE_LOG);
        list.add(ComponentType.FEEDBACK);
        list.add(ComponentType.HELP);
        list.add(ComponentType.PROMPT);
        return new ConsoleUIDesign(list);
    }

    public List<ComponentType> getComponents() {
        return components;
    }
}
