package bigwork.client.commands;

import bigwork.client.ClientContext;
import bigwork.client.Command;
import bigwork.client.CommandResult;
import bigwork.common.Result;
import bigwork.facade.GameFacade;

/**
 * 投子认负。
 */
public final class ResignCommand implements Command {
    @Override
    public String name() {
        return "resign";
    }

    @Override
    public String usage() {
        return "resign";
    }

    @Override
    public String description() {
        return "当前行棋方投子认负，棋局立即结束";
    }

    @Override
    public CommandResult execute(GameFacade facade, String[] args, ClientContext context) {
        if (args.length != 0) {
            return CommandResult.from(Result.error("用法：" + usage() + "，该指令不需要参数。"));
        }
        return CommandResult.from(facade.resign());
    }
}
