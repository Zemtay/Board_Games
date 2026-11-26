package bigwork.client.commands;

import bigwork.client.ClientContext;
import bigwork.client.Command;
import bigwork.client.CommandResult;
import bigwork.common.Result;
import bigwork.facade.GameFacade;

/**
 * 落子：play x y。坐标从 1 开始计数。
 */
public final class PlaceCommand implements Command {
    @Override
    public String name() {
        return "play";
    }

    @Override
    public String usage() {
        return "play <x> <y>";
    }

    @Override
    public String description() {
        return "在指定坐标落子，坐标从 1 开始";
    }

    @Override
    public CommandResult execute(GameFacade facade, String[] args, ClientContext context) {
        if (args.length != 2) {
            return CommandResult.from(Result.error("用法：" + usage()));
        }
        int x;
        int y;
        try {
            x = Integer.parseInt(args[0]);
            y = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            return CommandResult.from(Result.error("坐标必须是整数，收到：" + args[0] + " " + args[1]));
        }
        if (x <= 0 || y <= 0) {
            return CommandResult.from(Result.error("坐标从 1 开始，不能为负数或 0。"));
        }
        int size = facade.getBoardSize();
        if (size > 0 && (x > size || y > size)) {
            return CommandResult.from(Result.error("坐标超出棋盘范围：当前棋盘为 " + size + "×" + size + "。"));
        }
        return CommandResult.from(facade.place(x, y));
    }
}
