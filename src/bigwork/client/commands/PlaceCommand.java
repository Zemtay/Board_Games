package bigwork.client.commands;

import bigwork.client.ClientContext;
import bigwork.client.Command;
import bigwork.client.CommandResult;
import bigwork.common.Result;
import bigwork.facade.GameFacade;

/**
 * 落子：play &lt;行&gt; &lt;列&gt;。行、列均从 1 开始计数。
 */
public final class PlaceCommand implements Command {
    @Override
    public String name() {
        return "play";
    }

    @Override
    public String usage() {
        return "play <行> <列>";
    }

    @Override
    public String description() {
        return "在指定行列落子，先行后列，均从 1 开始";
    }

    @Override
    public CommandResult execute(GameFacade facade, String[] args, ClientContext context) {
        if (args.length != 2) {
            return CommandResult.from(Result.error("用法：" + usage()));
        }
        int row;
        int col;
        try {
            row = Integer.parseInt(args[0]);
            col = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            return CommandResult.from(Result.error("行号和列号必须是整数，收到：" + args[0] + " " + args[1]));
        }
        if (row <= 0 || col <= 0) {
            return CommandResult.from(Result.error("行号和列号都从 1 开始，不能为负数或 0。"));
        }
        int size = facade.getBoardSize();
        if (size > 0 && (row > size || col > size)) {
            return CommandResult.from(Result.error("行列超出棋盘范围：当前棋盘为 " + size + "×" + size + "。"));
        }
        return CommandResult.from(facade.place(row, col));
    }
}
