package bigwork.client.commands;

import bigwork.client.ClientContext;
import bigwork.client.Command;
import bigwork.client.CommandParser;
import bigwork.client.CommandResult;
import bigwork.common.Result;
import bigwork.facade.GameFacade;

/**
 * 从存档恢复局面。
 */
public final class LoadCommand implements Command {
    @Override
    public String name() {
        return "load";
    }

    @Override
    public String usage() {
        return "load <文件名>";
    }

    @Override
    public String description() {
        return "读取存档并覆盖当前局面";
    }

    @Override
    public CommandResult execute(GameFacade facade, String[] args, ClientContext context) {
        String path = CommandParser.join(args);
        if (path.trim().isEmpty()) {
            return CommandResult.from(Result.error("用法：" + usage()));
        }
        return CommandResult.from(facade.load(path));
    }
}
