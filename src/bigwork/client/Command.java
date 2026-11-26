package bigwork.client;

import bigwork.facade.GameFacade;

/**
 * 命令模式接口：把一行输入映射为可执行对象。
 */
public interface Command {
    String name();

    String usage();

    String description();

    CommandResult execute(GameFacade facade, String[] args, ClientContext context);
}
