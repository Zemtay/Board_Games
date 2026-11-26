package bigwork.ui;

import bigwork.common.GameViewData;

/**
 * 界面组件共享的渲染上下文。
 */
public final class RenderContext {
    private final GameViewData data;
    private final String feedback;
    private final boolean tipsVisible;

    public RenderContext(GameViewData data, String feedback, boolean tipsVisible) {
        this.data = data == null ? GameViewData.empty() : data;
        this.feedback = feedback == null ? "" : feedback;
        this.tipsVisible = tipsVisible;
    }

    public GameViewData getData() {
        return data;
    }

    public String getFeedback() {
        return feedback;
    }

    public boolean isTipsVisible() {
        return tipsVisible;
    }
}
