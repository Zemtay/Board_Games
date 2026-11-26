package bigwork.client.commands;

import bigwork.client.ClientContext;
import bigwork.client.Command;
import bigwork.client.CommandResult;
import bigwork.common.Result;
import bigwork.facade.GameFacade;

/**
 * 虚着：仅围棋可用。
 */
public final class PassCommand implements Command {
    @Override
    public String name() {
        return "pass";
    }

    @Override
    public String usage() {
        return "pass";
    }

    @Override
    public String description() {
        return "虚着，本手不落子（仅围棋）";
    }

    @Override
    public CommandResult execute(GameFacade facade, String[] args, ClientContext context) {
        if (args.length != 0) {
            return CommandResult.from(Result.error("用法：" + usage() + "，该指令不需要参数。"));
        }
        return CommandResult.from(facade.pass());
    }
}
