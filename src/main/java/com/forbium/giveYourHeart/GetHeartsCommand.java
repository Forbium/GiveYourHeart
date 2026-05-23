package com.forbium.giveYourHeart;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public class GetHeartsCommand implements CommandExecutor {
    private final GiveYourHeart plugin;
    private final GYHManager manager;

    public GetHeartsCommand(GiveYourHeart plugin, GYHManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }



    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) return true;
        Player player = (Player) sender;

        if (!player.getWorld().isHardcore()) {
            player.sendMessage(ChatColor.GRAY + "You need this command only in hardcore mode");
            return true;
        }

        if (args.length > 1) return false;

        if (args.length == 1) {
            String playername = args[0];
            Player target = plugin.getServer().getPlayer(playername);
            if (target == null) {
                player.sendMessage(ChatColor.GRAY + "Player is offline");
                return true;
            }

            NamespacedKey key = new NamespacedKey(plugin, "hearts");

            // Проверяем режим доступа
            String data = target.getPersistentDataContainer().get(key, PersistentDataType.STRING);
            boolean forAll = "all".equals(data);
            boolean forPlayer = data != null && data.contains(player.getUniqueId().toString());

            if (!forAll && !forPlayer) {
                player.sendMessage(ChatColor.GRAY + "You are not allowed to take hearts from this player");
                return true;
            }

            Location targetLoc = manager.getEntityLocation(player, target);
            if (targetLoc == null) return true;
            double dx = player.getLocation().getX() - targetLoc.getX();
            double dz = player.getLocation().getZ() - targetLoc.getZ();
            double distance = Math.sqrt(dx * dx + dz * dz);

            if (distance < plugin.getConfig().getInt("distance", 5)) {
                manager.removeEntityLocation(player, target);
                manager.removeData(key, player);

                AttributeInstance playerAttr = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
                AttributeInstance targetAttr = target.getAttribute(Attribute.GENERIC_MAX_HEALTH);
                if (playerAttr == null || targetAttr == null) return true;

                playerAttr.setBaseValue(playerAttr.getBaseValue() + (targetAttr.getBaseValue() - 2));
            } else {
                player.sendMessage(ChatColor.GRAY + "Location of hearts is " + targetLoc.getBlockX() + " " + targetLoc.getBlockY() + " " + targetLoc.getBlockZ());
            }
            return true;
        }

        // args.length == 0 — показываем список
        NamespacedKey key = new NamespacedKey(plugin, "hearts");
        List<Entity> entities = manager.getData(key, player);

        if (entities.isEmpty()) {
            player.sendMessage(ChatColor.GRAY + "No hearts saved");
            return true;
        }
        player.sendMessage(Component.text("Players's hearts:", NamedTextColor.YELLOW));
        for (Entity entity : entities) {
            String name = entity instanceof Player p ? p.getName() : entity.getType().name();
            player.sendMessage(Component.text("• " + name, NamedTextColor.WHITE));
        }
        return true;
    }
}
