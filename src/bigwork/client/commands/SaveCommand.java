package bigwork.client.commands;

import bigwork.client.ClientContext;
import bigwork.client.Command;
import bigwork.client.CommandParser;
import bigwork.client.CommandResult;
import bigwork.common.Result;
import bigwork.facade.GameFacade;

/**
 * 保存当前局面。
 */
public final class SaveCommand implements Command {
    @Override
    public String name() {
        return "save";
    }

    @Override
    public String usage() {
        return "save <文件名>";
    }

    @Override
    public String description() {
        return "把当前局面保存到指定文件";
    }

    @Override
    public CommandResult execute(GameFacade facade, String[] args, ClientContext context) {
        String path = CommandParser.join(args);
        if (path.trim().isEmpty()) {
            return CommandResult.from(Result.error("用法：" + usage()));
        }
        return CommandResult.from(facade.save(path));
    }
}
