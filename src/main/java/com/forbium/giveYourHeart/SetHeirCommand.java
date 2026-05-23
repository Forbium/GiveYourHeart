package com.forbium.giveYourHeart;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class SetHeirCommand implements CommandExecutor {
    private final JavaPlugin plugin;
    private final GYHManager manager;

    public SetHeirCommand(JavaPlugin plugin, GYHManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) return true;
        Player player = (Player) sender;
        if (player.getWorld().isHardcore()) {
            if (args.length != 1) return false;
            String playername = args[0];
            Player target = plugin.getServer().getPlayer(playername);
            if (target == null) {
                player.sendMessage(ChatColor.GRAY + "Player is offline");
                return true;
            }

            NamespacedKey key = new NamespacedKey(plugin, "heartsheir");
            NamespacedKey hkey = new NamespacedKey(plugin, "heirsdata");
            List<Entity> list = manager.getData(key, player);
            Player lastheir;
            if (!list.isEmpty()) {
                lastheir = (Player)list.get(0);
                manager.removeData(hkey, lastheir);
            }
            manager.removeData(key, player);
            manager.addData(key, player, target);
            manager.addData(hkey, target, player);


            player.sendMessage(ChatColor.GRAY + "heir of your hearts now is "+ target);
            return true;
        } else {
            player.sendMessage(ChatColor.GRAY + "You need this command only in hardcore mode");
            return true;
        }
    }
}
