package bigwork.client;

import bigwork.client.commands.ExitCommand;
import bigwork.client.commands.HelpCommand;
import bigwork.client.commands.LoadCommand;
import bigwork.client.commands.PassCommand;
import bigwork.client.commands.PlaceCommand;
import bigwork.client.commands.RestartCommand;
import bigwork.client.commands.ResignCommand;
import bigwork.client.commands.SaveCommand;
import bigwork.client.commands.StartCommand;
import bigwork.client.commands.StatusCommand;
import bigwork.client.commands.ToggleTipsCommand;
import bigwork.client.commands.UndoCommand;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Collection;

/**
 * 命令注册表。新增指令时只需在此注册，无需修改客户端主循环。
 */
public final class CommandRegistry {
    private final Map<String, Command> commands = new LinkedHashMap<String, Command>();

    public CommandRegistry() {
        register(new StartCommand(), "start", "new");
        register(new RestartCommand(), "restart");
        register(new PlaceCommand(), "play", "move");
        register(new PassCommand(), "pass");
        register(new UndoCommand(), "undo");
        register(new ResignCommand(), "resign");
        register(new SaveCommand(), "save");
        register(new LoadCommand(), "load");
        register(new StatusCommand(), "status");
        register(new HelpCommand(), "help", "?");
        register(new ToggleTipsCommand(), "tips", "tip");
        register(new ExitCommand(), "exit", "quit");
    }

    private void register(Command command, String... aliases) {
        for (String alias : aliases) {
            commands.put(alias.toLowerCase(Locale.ROOT), command);
        }
    }

    public Command find(String name) {
        if (name == null) {
            return null;
        }
        return commands.get(name.toLowerCase(Locale.ROOT));
    }

    /** 返回去重后的命令列表，用于 help 展示。 */
    public Collection<Command> uniqueCommands() {
        Map<Command, Boolean> unique = new LinkedHashMap<Command, Boolean>();
        for (Command command : commands.values()) {
            unique.put(command, Boolean.TRUE);
        }
        return new ArrayList<Command>(unique.keySet());
    }

    public List<String> aliases() {
        return new ArrayList<String>(commands.keySet());
    }
}
