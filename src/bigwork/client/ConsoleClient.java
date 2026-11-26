package bigwork.client;

import bigwork.common.Result;
import bigwork.facade.GameFacade;
import bigwork.ui.ConsoleView;

import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * 控制台客户端主循环。
 * <p>
 * 它只负责读取输入、派发命令和渲染界面；所有棋局逻辑都通过 GameFacade 完成。
 */
public final class ConsoleClient {

    public void run() {
        GameFacade facade = new GameFacade();
        ConsoleView view = ConsoleView.createDefault();
        CommandRegistry registry = new CommandRegistry();
        ClientContext context = new ClientContext();
        context.setRegistry(registry);
        CommandParser parser = new CommandParser();
        Scanner scanner = new Scanner(System.in);

        while (context.isRunning()) {
            view.render(facade.getViewData(), context.getFeedback(), context.isTipsVisible());

            String line;
            try {
                line = scanner.nextLine();
            } catch (NoSuchElementException e) {
                break;
            }

            CommandParser.ParsedCommand parsed = parser.parse(line);
            if (parsed.isEmpty()) {
                context.setFeedback("[提示] 请输入指令，或输入 help 查看帮助。");
                continue;
            }

            Command command = registry.find(parsed.getName());
            CommandResult result;
            if (command == null) {
                result = CommandResult.from(Result.error(
                        "未知指令：" + parsed.getName() + "。输入 help 查看可用指令。"));
            } else {
                result = command.execute(facade, parsed.getArgs(), context);
            }

            context.setFeedback(result.getMessage());
            if (result.isExit()) {
                context.stop();
            }
        }

        scanner.close();
        System.out.println("程序已退出。");
    }
}
