package com.forbium.giveYourHeart;

import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public class GYHListener implements Listener {
    private final GiveYourHeart plugin;
    private final GYHManager manager;
    public GYHListener(GiveYourHeart plugin, GYHManager manager){
        this.plugin = plugin;
        this.manager = manager;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        Player killer = player.getKiller();

        if (player.getWorld().isHardcore()) {
            NamespacedKey key = new NamespacedKey(plugin, "heartsheir");
            NamespacedKey hkey = new NamespacedKey(plugin, "heirsdata");
            Player target = (Player) manager.getData(key, player);
            if (target != null) {
                List<Entity> list = manager.getData(hkey, player);
                manager.removeData(key, player);
                manager.removeData(hkey, player);
                manager.removeData(hkey, target);
                if (!list.isEmpty()) {
                    Player lasttarget = (Player) manager.getData(hkey, player).get(0);
                    manager.removeData(key, lasttarget);
                    manager.addData(key, lasttarget, target);
                    manager.addData(hkey, target, lasttarget);
                }

                key = new NamespacedKey(plugin, "hearts");
                manager.addData(key, target, player);
                manager.saveEntityLocation(target, player);
            } else {
                if (killer != null) {
                    AttributeInstance playerAttr = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
                    AttributeInstance killerAttr = killer.getAttribute(Attribute.GENERIC_MAX_HEALTH);
                    if (playerAttr == null || killerAttr == null) return;
                    killerAttr.setBaseValue(killerAttr.getBaseValue() + (playerAttr.getBaseValue() - 2));
                } else {
                    key = new NamespacedKey(plugin, "hearts");
                    player.getPersistentDataContainer().set(key, PersistentDataType.STRING, "all");
                }
            }
        }
    }
}
