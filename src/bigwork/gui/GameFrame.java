package bigwork.gui;

import bigwork.common.GameViewData;
import bigwork.common.Result;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;

/**
 * GUI 主窗口。
 * <p>
 * 先由布局设计确定组件及其位置（棋盘居中、控制区在右、反馈栏在底），
 * 再按设计建造界面；整体只实现 GuiView，不接触业务对象。
 */
public final class GameFrame extends JFrame implements GuiView {
    private static final long serialVersionUID = 1L;

    private final BoardPanel boardPanel;
    private final ControlPanel controlPanel;
    private final JLabel feedbackLabel = new JLabel("等待操作");

    public GameFrame(GuiController controller) {
        super("棋类对战平台");
        if (controller == null) {
            throw new IllegalArgumentException("控制器不能为空");
        }
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        boardPanel = new BoardPanel(controller::onBoardClick);
        controlPanel = new ControlPanel(controller);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.add(boardPanel, BorderLayout.CENTER);
        root.add(controlPanel, BorderLayout.EAST);
        root.add(buildFeedbackBar(), BorderLayout.SOUTH);
        setContentPane(root);

        setJMenuBar(buildMenuBar());
        pack();
        setLocationRelativeTo(null);
        controller.bind(this);
    }

    private JComponent buildFeedbackBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.add(new JLabel("反馈："));
        bar.add(feedbackLabel);
        return bar;
    }

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu help = new JMenu("帮助");
        JMenuItem guide = new JMenuItem("操作说明");
        guide.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "1. 选择棋种和棋盘大小，点击「开始游戏」。\n"
                        + "2. 鼠标点击棋盘交叉点落子，最后落子处有标记。\n"
                        + "3. 围棋可点「虚着」，双方连续虚着后自动终局计分。\n"
                        + "4. 「悔棋」每局最多 3 步，「投子认负」立即结束。\n"
                        + "5. 可保存局面到文件，或从存档恢复。\n"
                        + "6. 「隐藏提示」可收起操作提示区。",
                "操作说明", JOptionPane.INFORMATION_MESSAGE));
        help.add(guide);
        menuBar.add(help);
        return menuBar;
    }

    @Override
    public void render(GameViewData data) {
        boardPanel.setView(data);
        controlPanel.render(data);
        String suffix = data.isGameExists()
                ? data.getGameName() + " " + data.getSize() + "×" + data.getSize()
                : "未开始";
        setTitle("棋类对战平台 - " + suffix);
    }

    @Override
    public void showFeedback(Result result) {
        feedbackLabel.setText(result.toString());
        feedbackLabel.setForeground(result.isOk()
                ? new Color(0x1B7A3D) : new Color(0xB3261E));
    }

    @Override
    public void setTipsVisible(boolean visible) {
        controlPanel.setTipsVisible(visible);
    }

    /** 在事件派发线程中启动 GUI。 */
    public static void launch() {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // 无法设置系统外观时使用默认外观
            }
            new GameFrame(new GuiController()).setVisible(true);
        });
    }
}
