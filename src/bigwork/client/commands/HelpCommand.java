package bigwork.client.commands;

import bigwork.client.ClientContext;
import bigwork.client.Command;
import bigwork.client.CommandResult;
import bigwork.client.CommandRegistry;
import bigwork.common.Result;
import bigwork.facade.GameFacade;

/**
 * 显示全部可用指令。
 */
public final class HelpCommand implements Command {
    @Override
    public String name() {
        return "help";
    }

    @Override
    public String usage() {
        return "help";
    }

    @Override
    public String description() {
        return "显示全部指令及用途";
    }

    @Override
    public CommandResult execute(GameFacade facade, String[] args, ClientContext context) {
        if (args.length != 0) {
            return CommandResult.from(Result.error("用法：" + usage() + "，该指令不需要参数。"));
        }
        CommandRegistry registry = context.getRegistry();
        if (registry == null) {
            return CommandResult.from(Result.error("指令注册表尚未初始化。"));
        }
        StringBuilder sb = new StringBuilder("可用指令：");
        for (Command command : registry.uniqueCommands()) {
            sb.append(System.lineSeparator())
                    .append("  ").append(command.usage())
                    .append("  —— ").append(command.description());
        }
        return CommandResult.info(sb.toString());
    }
}
