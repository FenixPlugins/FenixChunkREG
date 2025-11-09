package me.fenix.chunkreg;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class FenixCommand implements CommandExecutor {

    private final FenixChunkREG plugin;

    public FenixCommand(FenixChunkREG plugin) {
        this.plugin = plugin;
    }

    private String msg(String path) {
        return ChatColor.translateAlternateColorCodes('&',
                plugin.getPluginConfig().getString("messages." + path, "&cОшибка: сообщение не найдено!"));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {

        if (args.length == 0) {
            sender.sendMessage("§6Использование: §e/fenixchunkreg <give|reload>");
            return true;
        }

        if (args[0].equalsIgnoreCase("give")) {
            if (!sender.hasPermission("fenixchunkreg.give")) {
                sender.sendMessage(msg("no-permission"));
                return true;
            }

            if (args.length < 2) {
                sender.sendMessage("§eИспользование: /fenixchunkreg give <ник>");
                return true;
            }

            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                sender.sendMessage(msg("player-not-found"));
                return true;
            }

            String blockName = plugin.getPluginConfig().getString("chunk-block", "BEACON");
            Material material = Material.matchMaterial(blockName);
            if (material == null) material = Material.BEACON;

            ItemStack item = new ItemStack(material);
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName("§bБлок прогрузчика чанков");
            meta.setLore(List.of("§7Установите, чтобы прогрузить чанк!"));
            item.setItemMeta(meta);

            target.getInventory().addItem(item);
            target.sendMessage(msg("received-loader").replace("%player%", target.getName()));
            sender.sendMessage(msg("given-loader").replace("%player%", target.getName()));
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("fenixchunkreg.reload")) {
                sender.sendMessage(msg("no-permission"));
                return true;
            }

            plugin.reloadPluginConfig();
            sender.sendMessage(msg("reloaded"));
            return true;
        }

        sender.sendMessage("§eНеизвестная подкоманда! Используйте /fenixchunkreg <give|reload>");
        return true;
    }
}
