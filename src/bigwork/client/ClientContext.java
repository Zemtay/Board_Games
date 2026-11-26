package bigwork.client;

/**
 * 客户端会话状态：提示显隐、主循环开关、最近反馈等。
 * 这些状态与后端棋局无关，放在客户端避免全局变量。
 */
public final class ClientContext {
    private boolean tipsVisible = true;
    private boolean running = true;
    private String feedback = "[提示] 欢迎使用棋类对战平台。输入 help 查看指令。";
    private CommandRegistry registry;

    public boolean isTipsVisible() {
        return tipsVisible;
    }

    public void setTipsVisible(boolean tipsVisible) {
        this.tipsVisible = tipsVisible;
    }

    public boolean toggleTips() {
        tipsVisible = !tipsVisible;
        return tipsVisible;
    }

    public boolean isRunning() {
        return running;
    }

    public void stop() {
        running = false;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback == null ? "" : feedback;
    }

    public CommandRegistry getRegistry() {
        return registry;
    }

    public void setRegistry(CommandRegistry registry) {
        this.registry = registry;
    }
}
