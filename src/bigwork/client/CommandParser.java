package bigwork.client;

import java.util.Arrays;
import java.util.Locale;

/**
 * 把控制台输入解析为命令名和参数。
 */
public final class CommandParser {

    public ParsedCommand parse(String line) {
        String trimmed = line == null ? "" : line.trim();
        if (trimmed.isEmpty()) {
            return new ParsedCommand("", new String[0]);
        }
        String[] parts = trimmed.split("\\s+");
        String name = parts[0].toLowerCase(Locale.ROOT);
        String[] args = Arrays.copyOfRange(parts, 1, parts.length);
        return new ParsedCommand(name, args);
    }

    /** 把参数拼回字符串，用于包含空格的文件名。 */
    public static String join(String[] args) {
        if (args == null || args.length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < args.length; i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(args[i]);
        }
        return sb.toString();
    }

    public static final class ParsedCommand {
        private final String name;
        private final String[] args;

        private ParsedCommand(String name, String[] args) {
            this.name = name;
            this.args = args;
        }

        public String getName() {
            return name;
        }

        public String[] getArgs() {
            return args;
        }

        public boolean isEmpty() {
            return name.isEmpty();
        }
    }
}
