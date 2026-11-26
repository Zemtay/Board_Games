package bigwork.client.commands;

import bigwork.client.ClientContext;
import bigwork.client.Command;
import bigwork.client.CommandResult;
import bigwork.common.Result;
import bigwork.facade.GameFacade;

/**
 * 开始新游戏：start &lt;gomoku|go&gt; &lt;8-19&gt;。
 */
public final class StartCommand implements Command {
    @Override
    public String name() {
        return "start";
    }

    @Override
    public String usage() {
        return "start <gomoku|go> <8-19>";
    }

    @Override
    public String description() {
        return "开始新游戏并设置棋盘大小";
    }

    @Override
    public CommandResult execute(GameFacade facade, String[] args, ClientContext context) {
        if (args.length != 2) {
            return CommandResult.from(Result.error("用法：" + usage()));
        }
        int size;
        try {
            size = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            return CommandResult.from(Result.error("棋盘大小必须是整数，收到：" + args[1]));
        }
        return CommandResult.from(facade.start(args[0], size));
    }
}
