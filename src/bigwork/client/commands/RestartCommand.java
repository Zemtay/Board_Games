package bigwork.client.commands;

import bigwork.client.ClientContext;
import bigwork.client.Command;
import bigwork.client.CommandResult;
import bigwork.common.Result;
import bigwork.facade.GameFacade;

/**
 * 重新开始当前棋局。
 */
public final class RestartCommand implements Command {
    @Override
    public String name() {
        return "restart";
    }

    @Override
    public String usage() {
        return "restart";
    }

    @Override
    public String description() {
        return "重新开始当前棋局（沿用棋种和棋盘大小）";
    }

    @Override
    public CommandResult execute(GameFacade facade, String[] args, ClientContext context) {
        if (args.length != 0) {
            return CommandResult.from(Result.error("用法：" + usage() + "，该指令不需要参数。"));
        }
        return CommandResult.from(facade.restart());
    }
}
