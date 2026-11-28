import bigwork.client.ConsoleClient;
import bigwork.gui.GameFrame;

import javax.swing.JOptionPane;
import java.awt.HeadlessException;
import java.util.Locale;

/**
 * 棋类对战平台入口。
 * <p>
 * 用户可选择命令行或 GUI 界面，两种界面共用同一个 GameFacade 后端。
 * 支持 --cli / --gui 参数直接指定；无参数时在交互终端弹出选择框。
 */
public final class Main {
    public static void main(String[] args) {
        String mode = resolveMode(args);
        if ("gui".equals(mode)) {
            GameFrame.launch();
        } else {
            new ConsoleClient().run();
        }
    }

    private static String resolveMode(String[] args) {
        String explicit = explicitMode(args);
        if (explicit != null) {
            return explicit;
        }
        if (System.console() == null) {
            System.out.println("提示：使用 --gui 参数或 run-gui 脚本可启动图形界面。");
            return "cli";
        }
        return askMode();
    }

    private static String explicitMode(String[] args) {
        if (args == null || args.length == 0) {
            return null;
        }
        String first = args[0].toLowerCase(Locale.ROOT);
        if ("--gui".equals(first) || "-g".equals(first) || "gui".equals(first)) {
            return "gui";
        }
        if ("--cli".equals(first) || "-c".equals(first) || "cli".equals(first)) {
            return "cli";
        }
        return null;
    }

    private static String askMode() {
        try {
            Object[] options = {"命令行界面", "图形界面 (GUI)"};
            int choice = JOptionPane.showOptionDialog(null,
                    "请选择本次使用的界面形式：",
                    "棋类对战平台",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null, options, options[0]);
            return choice == 1 ? "gui" : "cli";
        } catch (HeadlessException e) {
            System.out.println("当前环境不支持图形界面，已使用命令行模式。");
            return "cli";
        }
    }
}
