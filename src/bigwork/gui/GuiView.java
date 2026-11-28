package bigwork.gui;

import bigwork.common.GameViewData;
import bigwork.common.Result;

/**
 * GUI 视图接口。
 * <p>
 * 控制器只依赖该接口，不依赖 JFrame 具体实现，便于替换界面或做无界面测试。
 */
public interface GuiView {
    /** 用最新视图数据重绘界面。 */
    void render(GameViewData data);

    /** 显示一次操作的结果反馈。 */
    void showFeedback(Result result);

    /** 显示或隐藏操作提示区。 */
    void setTipsVisible(boolean visible);
}
