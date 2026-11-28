package bigwork.gui;

import bigwork.common.Result;
import bigwork.facade.GameFacade;

/**
 * GUI 控制器。
 * <p>
 * 它是界面与后端之间的适配层：所有按钮和点击先转成外观层调用，
 * 再把 Result 与 GameViewData 交回视图。与 ConsoleClient 共用同一个 GameFacade，
 * 因此两种界面看到的是完全相同的业务规则。
 */
public final class GuiController {
    private final GameFacade facade;
    private GuiView view;
    private boolean tipsVisible = true;

    public GuiController() {
        this(new GameFacade());
    }

    public GuiController(GameFacade facade) {
        if (facade == null) {
            throw new IllegalArgumentException("GameFacade 不能为空");
        }
        this.facade = facade;
    }

    public void bind(GuiView view) {
        if (view == null) {
            throw new IllegalArgumentException("视图不能为空");
        }
        this.view = view;
        view.setTipsVisible(tipsVisible);
        refresh();
    }

    public void startGame(String typeKey, int size) {
        apply(facade.startNewGame(typeKey, size));
    }

    /** 向界面显示一条普通提示，用于棋种/尺寸配置变化的即时反馈。 */
    public void showMessage(String message) {
        if (view != null) {
            view.showFeedback(Result.ok(message));
        }
    }

    public void restart() {
        apply(facade.restart());
    }

    public void onBoardClick(int row, int col) {
        apply(facade.place(row, col));
    }

    public void pass() {
        apply(facade.pass());
    }

    public void undo() {
        apply(facade.undo());
    }

    public void resign() {
        apply(facade.resign());
    }

    public void save(String path) {
        apply(facade.save(path));
    }

    public void load(String path) {
        apply(facade.load(path));
    }

    public void toggleTips() {
        tipsVisible = !tipsVisible;
        if (view != null) {
            view.setTipsVisible(tipsVisible);
        }
    }

    public boolean isTipsVisible() {
        return tipsVisible;
    }

    public GameFacade getFacade() {
        return facade;
    }

    public void refresh() {
        if (view != null) {
            view.render(facade.getViewData());
        }
    }

    private void apply(Result result) {
        if (view != null) {
            view.showFeedback(result);
        }
        refresh();
    }
}
