package cn.orwoe.commandshield;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.event.server.TabCompleteEvent;
import org.bukkit.plugin.java.JavaPlugin;


public final class CommandShieldPlugin extends JavaPlugin implements Listener {
    private static final String ADMIN_PERMISSION = "commandshield.admin";
    private static final String BYPASS_PERMISSION = "commandshield.bypass";

    private CommandMatcher matcher;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        reloadProtectionConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("CommandShield enabled. Blocking " + matcher.blockedCommandCount()
                + " command labels and " + matcher.blockedNamespaceCount() + " namespaces.");
    }

    private void reloadProtectionConfig() {
        reloadConfig();
        matcher = new CommandMatcher(
                getConfig().getStringList("blocked-commands"),
                getConfig().getStringList("blocked-namespaces")
        );
    }

    /** Enforces the block before Bukkit dispatches a player's command. */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onPlayerCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission(BYPASS_PERMISSION)) {
            return;
        }

        String message = event.getMessage();
        if (!matcher.isBlocked(message)) {
            return;
        }

        event.setCancelled(true);
        sendBlockedMessage(player);
        logAttempt(player, message);
    }

    /** Removes blocked command roots from the command tree sent to players. */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerCommandSend(PlayerCommandSendEvent event) {
        if (!isProtectedPlayer(event.getPlayer())
                || !getConfig().getBoolean("hide-from-tab-completion", true)) {
            return;
        }

        event.getCommands().removeIf(matcher::isBlocked);
    }

    /** Removes blocked labels from Bukkit tab-completion results where applicable. */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onTabComplete(TabCompleteEvent event) {
        if (!(event.getSender() instanceof Player player) || !isProtectedPlayer(player)) {
            return;
        }

        if (!getConfig().getBoolean("hide-from-tab-completion", true)) {
            return;
        }

        event.getCompletions().removeIf(matcher::isBlocked);
    }

    private boolean isProtectedPlayer(Player player) {
        return !player.hasPermission(BYPASS_PERMISSION);
    }

    private void sendBlockedMessage(Player player) {
        String message = getConfig().getString("blocked-message", "&c该指令不可用。");
        if (message != null && !message.isBlank()) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
        }
    }

    private void logAttempt(Player player, String commandLine) {
        if (!getConfig().getBoolean("log-blocked-commands", false)) {
            return;
        }
        // Log only the command root; arguments can contain private player data.
        String root = CommandMatcher.extractRootLabel(commandLine);
        getLogger().info("Blocked command from " + player.getName() + ": /" + root);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("commandshield")) {
            return false;
        }

        if (!sender.hasPermission(ADMIN_PERMISSION)) {
            sender.sendMessage(ChatColor.RED + "你没有权限执行此操作。");
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            reloadProtectionConfig();
            sender.sendMessage(ChatColor.GREEN + "CommandShield 配置已重载。当前拦截 "
                    + matcher.blockedCommandCount() + " 个命令标签，"
                    + matcher.blockedNamespaceCount() + " 个命名空间。");
            return true;
        }

        sender.sendMessage(ChatColor.YELLOW + "用法：/commandshield reload");
        return true;
    }
}
