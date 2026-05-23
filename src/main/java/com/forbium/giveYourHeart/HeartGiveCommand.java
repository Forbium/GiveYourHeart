package com.forbium.giveYourHeart;

import org.bukkit.ChatColor;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class HeartGiveCommand implements CommandExecutor {
    private final JavaPlugin plugin;

    public HeartGiveCommand(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) return true;
        Player player = (Player) sender;
        Player target;
        if(args.length != 2) return false;

        String playername = args[0];
        String hp = args[1];
        try {
            int hpValue = Integer.parseInt(hp);
            boolean isTargetMode = playername.equalsIgnoreCase("target");

            if (isTargetMode) {
                Entity targetEntity = player.getTargetEntity(plugin.getConfig().getInt("distance", 5));
                if (!(targetEntity instanceof Player)) {
                    player.sendMessage(ChatColor.GRAY + "You are not looking at a player");
                    return true;
                }
                target = (Player) targetEntity;
            } else {
                target = plugin.getServer().getPlayer(playername);
            }
            if (target == null) {
                player.sendMessage(ChatColor.GRAY + "Player is offline");
                return true;
            }
            if (hpValue <= 0 || hpValue > 20) {
                player.sendMessage(ChatColor.GRAY + "HP must be between 1 and 20");
                return true;
            }
            AttributeInstance playerAttr = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
            if (playerAttr == null) return true;
            if (playerAttr.getBaseValue() - hpValue <= 1) return true;
            if (player.getWorld() != target.getWorld()) return true;

            double dx = player.getLocation().getX() - target.getLocation().getX();
            double dz = player.getLocation().getZ() - target.getLocation().getZ();
            double distance = Math.sqrt(dx * dx + dz * dz);
            if (!isTargetMode && distance >= plugin.getConfig().getInt("distance", 5)) {
                player.sendMessage(ChatColor.GRAY + "Player is too far away");
                return true;
            }
            AttributeInstance targetAttr = target.getAttribute(Attribute.GENERIC_MAX_HEALTH);
            if (targetAttr == null) return true;
            targetAttr.setBaseValue(targetAttr.getBaseValue() + hpValue);
            playerAttr.setBaseValue(playerAttr.getBaseValue() - hpValue);

        } catch (NumberFormatException e) {
            player.sendMessage(ChatColor.GRAY + "HP must be between 1 to 20");
            return true;
        }
        return true;
    }
}
