package bigwork.gui;

/**
 * 棋盘点击回调接口。
 * <p>
 * 棋盘面板只依赖该接口，不知道控制器或后端的存在，
 * 从而降低界面组件之间的耦合。传入的 row、col 均为 1 基坐标。
 */
public interface BoardClickListener {
    void onCellClicked(int row, int col);
}
