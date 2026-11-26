package bigwork.client.commands;

import bigwork.client.ClientContext;
import bigwork.client.Command;
import bigwork.client.CommandResult;
import bigwork.common.Result;
import bigwork.facade.GameFacade;

/**
 * 查看当前对局摘要。
 */
public final class StatusCommand implements Command {
    @Override
    public String name() {
        return "status";
    }

    @Override
    public String usage() {
        return "status";
    }

    @Override
    public String description() {
        return "查看棋局、行棋方、阶段和剩余悔棋次数";
    }

    @Override
    public CommandResult execute(GameFacade facade, String[] args, ClientContext context) {
        if (args.length != 0) {
            return CommandResult.from(Result.error("用法：" + usage() + "，该指令不需要参数。"));
        }
        return CommandResult.from(facade.status());
    }
}
