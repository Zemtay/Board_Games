package bigwork.client.commands;

import bigwork.client.ClientContext;
import bigwork.client.Command;
import bigwork.client.CommandResult;
import bigwork.common.Result;
import bigwork.facade.GameFacade;

/**
 * 隐藏或重新显示操作提示。
 */
public final class ToggleTipsCommand implements Command {
    @Override
    public String name() {
        return "tips";
    }

    @Override
    public String usage() {
        return "tips";
    }

    @Override
    public String description() {
        return "隐藏或重新显示操作提示";
    }

    @Override
    public CommandResult execute(GameFacade facade, String[] args, ClientContext context) {
        if (args.length != 0) {
            return CommandResult.from(Result.error("用法：" + usage() + "，该指令不需要参数。"));
        }
        boolean visible = context.toggleTips();
        return CommandResult.info(visible ? "操作提示已重新显示。" : "操作提示已隐藏。");
    }
}
