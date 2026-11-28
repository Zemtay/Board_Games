package bigwork.gui;

import bigwork.common.GamePhase;
import bigwork.common.GameType;
import bigwork.common.GameViewData;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;

/**
 * 右侧控制面板。
 * <p>
 * 负责收集用户操作并转交控制器，自身不访问任何后端对象。
 * 界面组件按功能分组组装，体现“先设计、后建造”。
 */
public final class ControlPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final GuiController controller;
    private final JComboBox<GameType> typeCombo = new JComboBox<GameType>(GameType.values());
    private final JSpinner sizeSpinner = new JSpinner(new SpinnerNumberModel(19, 8, 19, 1));
    private final JTextArea statusArea = createReadOnlyArea(3);
    private final JTextArea logArea = createReadOnlyArea(5);
    private final JTextArea hintArea = createReadOnlyArea(4);
    private final JPanel hintBox = new JPanel(new BorderLayout());

    private final JButton startButton = new JButton("开始游戏");
    private final JButton restartButton = new JButton("重新开始");
    private final JButton passButton = new JButton("虚着（围棋）");
    private final JButton undoButton = new JButton("悔棋");
    private final JButton resignButton = new JButton("投子认负");
    private final JButton saveButton = new JButton("保存局面");
    private final JButton loadButton = new JButton("读取存档");
    private final JButton tipsButton = new JButton("隐藏提示");

    public ControlPanel(GuiController controller) {
        if (controller == null) {
            throw new IllegalArgumentException("控制器不能为空");
        }
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        typeCombo.setRenderer(new GameTypeRenderer());
        typeCombo.setSelectedItem(GameType.GO);
        typeCombo.addActionListener(e -> {
            GameType type = (GameType) typeCombo.getSelectedItem();
            if (type == GameType.GOMOKU) {
                sizeSpinner.setValue(Integer.valueOf(15));
            } else if (type == GameType.GO) {
                sizeSpinner.setValue(Integer.valueOf(19));
            }
            if (type != null) {
                controller.showMessage("已选择" + type.getDisplayName()
                        + "，点击「" + startButton.getText() + "」即可开始新对局。");
                controller.refresh();
            }
        });

        add(buildSetupArea(), BorderLayout.NORTH);
        add(buildButtonArea(), BorderLayout.CENTER);
        add(buildInfoArea(), BorderLayout.SOUTH);
        wireActions();
    }

    private JComponent buildSetupArea() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("新对局"));

        JPanel fields = new JPanel(new java.awt.GridLayout(2, 2, 6, 6));
        fields.add(new JLabel("棋种："));
        fields.add(typeCombo);
        fields.add(new JLabel("棋盘大小："));
        fields.add(sizeSpinner);
        panel.add(fields, BorderLayout.CENTER);

        JPanel action = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        action.add(startButton);
        panel.add(action, BorderLayout.SOUTH);
        return panel;
    }

    private JComponent buildButtonArea() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("对局操作"));
        JButton[] buttons = {restartButton, passButton, undoButton, resignButton,
                saveButton, loadButton, tipsButton};
        for (JButton button : buttons) {
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.setMaximumSize(new Dimension(220, 30));
            panel.add(button);
            panel.add(javax.swing.Box.createVerticalStrut(6));
        }
        return panel;
    }

    private JComponent buildInfoArea() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));

        JPanel statusBox = new JPanel(new BorderLayout());
        statusBox.setBorder(BorderFactory.createTitledBorder("局面状态"));
        statusBox.add(new JScrollPane(statusArea), BorderLayout.CENTER);
        panel.add(statusBox, BorderLayout.NORTH);

        hintBox.setBorder(BorderFactory.createTitledBorder("操作提示"));
        hintBox.add(new JScrollPane(hintArea), BorderLayout.CENTER);
        panel.add(hintBox, BorderLayout.CENTER);

        JPanel logBox = new JPanel(new BorderLayout());
        logBox.setBorder(BorderFactory.createTitledBorder("最近行棋"));
        logBox.add(new JScrollPane(logArea), BorderLayout.CENTER);
        panel.add(logBox, BorderLayout.SOUTH);
        return panel;
    }

    private void wireActions() {
        startButton.addActionListener(e -> {
            GameType type = (GameType) typeCombo.getSelectedItem();
            if (type == null) {
                return;
            }
            controller.startGame(type.getKey(), ((Integer) sizeSpinner.getValue()).intValue());
        });
        restartButton.addActionListener(e -> controller.restart());
        passButton.addActionListener(e -> controller.pass());
        undoButton.addActionListener(e -> controller.undo());
        resignButton.addActionListener(e -> controller.resign());
        saveButton.addActionListener(e -> chooseSavePath());
        loadButton.addActionListener(e -> chooseLoadPath());
        tipsButton.addActionListener(e -> controller.toggleTips());
    }

    private void chooseSavePath() {
        JFileChooser chooser = new JFileChooser(new File("saves"));
        chooser.setDialogTitle("保存当前局面");
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (file != null) {
                controller.save(file.getPath());
            }
        }
    }

    private void chooseLoadPath() {
        JFileChooser chooser = new JFileChooser(new File("saves"));
        chooser.setDialogTitle("选择存档文件");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (file != null) {
                controller.load(file.getPath());
            }
        }
    }

    public void render(GameViewData data) {
        boolean started = data.isGameExists();
        boolean playing = data.getPhase() == GamePhase.PLAYING;
        boolean isGo = data.getGameName().contains("围棋");

        startButton.setText(started ? "开始新局" : "开始游戏");
        GameType pendingType = (GameType) typeCombo.getSelectedItem();
        int pendingSize = ((Integer) sizeSpinner.getValue()).intValue();
        statusArea.setText(buildStatusText(data, pendingType, pendingSize));
        logArea.setText(buildLogText(data));
        hintArea.setText(buildHintText(data, started, playing));

        restartButton.setEnabled(started);
        passButton.setEnabled(started && playing && isGo);
        undoButton.setEnabled(started && playing && data.getRemainingUndo() > 0);
        resignButton.setEnabled(started && playing);
        saveButton.setEnabled(started);
    }

    public void setTipsVisible(boolean visible) {
        hintBox.setVisible(visible);
        tipsButton.setText(visible ? "隐藏提示" : "显示提示");
        revalidate();
        repaint();
    }

    private static JTextArea createReadOnlyArea(int rows) {
        JTextArea area = new JTextArea(rows, 18);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        return area;
    }

    private static String buildStatusText(GameViewData data, GameType pendingType, int pendingSize) {
        if (!data.isGameExists()) {
            return "尚未开始游戏。\n选择棋种与棋盘大小后点击「开始游戏」。";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("棋种：").append(data.getGameName())
                .append("　棋盘：").append(data.getSize()).append("×").append(data.getSize())
                .append("\n阶段：").append(data.getPhase().label())
                .append("　行棋方：").append(data.getCurrentPlayer().label())
                .append("\n剩余悔棋：").append(data.getRemainingUndo()).append(" 步");
        if (data.getPhase() == GamePhase.FINISHED) {
            sb.append("\n结果：").append(data.getResultMessage());
        }
        if (pendingType != null) {
            boolean different = !data.getGameName().equals(pendingType.getDisplayName())
                    || data.getSize() != pendingSize;
            if (different) {
                sb.append("\n待开新局：").append(pendingType.getDisplayName())
                        .append(" ").append(pendingSize).append("×").append(pendingSize);
            }
        }
        return sb.toString();
    }

    private static String buildLogText(GameViewData data) {
        java.util.List<String> moves = data.getMoveLog();
        if (moves.isEmpty()) {
            return "（暂无行棋记录）";
        }
        StringBuilder sb = new StringBuilder();
        int from = Math.max(0, moves.size() - 5);
        for (int i = from; i < moves.size(); i++) {
            sb.append(i + 1).append(". ").append(moves.get(i)).append("\n");
        }
        return sb.toString().trim();
    }

    private static String buildHintText(GameViewData data, boolean started, boolean playing) {
        if (!started) {
            return "1. 选择棋种和棋盘大小（8–19）\n2. 点击「开始游戏」创建对局";
        }
        if (playing) {
            return "鼠标点击棋盘交叉点落子\n围棋可点「虚着」，双方连续虚着终局\n悔棋每局最多 3 步，认负立即结束";
        }
        return "本局已结束。\n点击「重新开始」或选择新棋种后再开始。";
    }

    private static final class GameTypeRenderer extends DefaultListCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                                                      int index, boolean selected, boolean focused) {
            super.getListCellRendererComponent(list, value, index, selected, focused);
            if (value instanceof GameType) {
                setText(((GameType) value).getDisplayName());
            }
            return this;
        }
    }
}
