package dev.saintkappa.skarbowkaNotifier;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class SkarbowkaNotifier extends JavaPlugin {

    private Settings settings;
    private AlertService alerts;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.settings = new Settings(getConfig(), getLogger());
        this.alerts = new AlertService(this);
        getServer().getPluginManager().registerEvents(new PatrolListener(this), this);

        PluginCommand command = getCommand("skarbowka");
        if (command == null) {
            getLogger().severe("Missing skarbowka command in plugin.yml — disabling the plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        SkarbowkaCommand executor = new SkarbowkaCommand(this);
        command.setExecutor(executor);
        command.setTabCompleter(executor);

        getLogger().info("SkarbowkaNotifier v" + getPluginMeta().getVersion() + " ready. Let them tremble.");
    }

    @Override
    public void onDisable() {
        if (alerts != null) {
            alerts.close();
        }
    }

    Settings settings() {
        return settings;
    }

    AlertService alerts() {
        return alerts;
    }

    void reload() {
        reloadConfig();
        this.settings = new Settings(getConfig(), getLogger());
    }

    boolean toggle() {
        boolean enabled = !settings.enabled;
        getConfig().set("enabled", enabled);
        saveConfig();
        reload();
        return enabled;
    }
}
