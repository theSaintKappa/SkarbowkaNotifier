package dev.saintkappa.skarbowkaNotifier;

import java.util.List;
import java.util.Locale;
import net.kyori.adventure.text.Component;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

final class SkarbowkaCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of("reload", "test", "toggle", "version");
    private static final String NO_PERMISSION = "You do not have permission to use this command.";
    private static final String USAGE = "Usage: /skarbowka <reload|test|toggle|version>";

    private final SkarbowkaNotifier plugin;

    SkarbowkaCommand(SkarbowkaNotifier plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(Component.text(USAGE));
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "reload" -> {
                if (!sender.hasPermission("skarbowka.reload")) {
                    sender.sendMessage(Component.text(NO_PERMISSION));
                    return true;
                }
                plugin.reload();
                sender.sendMessage(Component.text("Config reloaded."));
            }
            case "test" -> {
                if (!sender.hasPermission("skarbowka.test")) {
                    sender.sendMessage(Component.text(NO_PERMISSION));
                    return true;
                }
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(Component.text("Test only works for a player."));
                    return true;
                }
                plugin.alerts().test(player.getLocation());
                sender.sendMessage(Component.text("Test jumpscare sent."));
            }
            case "toggle" -> {
                if (!sender.hasPermission("skarbowka.toggle")) {
                    sender.sendMessage(Component.text(NO_PERMISSION));
                    return true;
                }
                boolean enabled = plugin.toggle();
                sender.sendMessage(Component.text(enabled
                        ? "Notifications enabled for everyone."
                        : "Notifications disabled for everyone."));
            }
            case "version" -> sender.sendMessage(Component.text(
                    "SkarbowkaNotifier v" + plugin.getPluginMeta().getVersion() + " — patrols never sleep."));
            default -> sender.sendMessage(Component.text(USAGE));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return List.of();
        }
        String prefix = args[0].toLowerCase(Locale.ROOT);
        return SUBCOMMANDS.stream()
                .filter(subcommand -> subcommand.startsWith(prefix))
                .filter(subcommand -> switch (subcommand) {
                    case "reload" -> sender.hasPermission("skarbowka.reload");
                    case "test" -> sender.hasPermission("skarbowka.test");
                    case "toggle" -> sender.hasPermission("skarbowka.toggle");
                    default -> true;
                })
                .toList();
    }
}
