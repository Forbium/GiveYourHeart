package com.forbium.giveYourHeart;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class GYHManager {

    private final GiveYourHeart plugin;
    public GYHManager(GiveYourHeart plugin) {
        this.plugin = plugin;
    }

    public void addData(NamespacedKey key, Player player, Entity entity) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        String existing = data.get(key, PersistentDataType.STRING);
        if (existing == null || existing.isEmpty()) {
            data.set(key, PersistentDataType.STRING, entity.getUniqueId().toString());
        } else {
            data.set(key, PersistentDataType.STRING, existing + "," + entity.getUniqueId().toString());
        }
    }

    public void removeData(NamespacedKey key, Player player, Entity entity) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        String uuidString = data.get(key, PersistentDataType.STRING);
        if (uuidString == null) return;
        List<String> list = new ArrayList<>(Arrays.asList(uuidString.split(",")));
        list.remove(entity.getUniqueId().toString());
        if (list.isEmpty()) {
            data.remove(key);
        } else {
            data.set(key, PersistentDataType.STRING, String.join(",", list));
        }
    }

    public void removeData(NamespacedKey key, Player player) {
        player.getPersistentDataContainer().remove(key);
    }

    public List<Entity> getData(NamespacedKey key, Player player) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        String uuidString = data.get(key, PersistentDataType.STRING);
        if (uuidString == null) return new ArrayList<>();
        List<Entity> entities = new ArrayList<>();
        for (String uuid : uuidString.split(",")) {
            Entity entity = Bukkit.getEntity(UUID.fromString(uuid));
            if (entity != null) entities.add(entity);
        }
        return entities;
    }


    public void saveEntityLocation(Player player, Entity entity) {
        Location loc = entity.getLocation();

        NamespacedKey locKey = new NamespacedKey(plugin, "entity_loc_" + entity.getUniqueId());

        String locationString = loc.getX() + "," + loc.getY() + "," + loc.getZ();
        player.getPersistentDataContainer().set(locKey, PersistentDataType.STRING, locationString);
    }

    public Location getEntityLocation(Player player, Entity entity) {
        NamespacedKey locKey = new NamespacedKey(plugin, "entity_loc_" + entity.getUniqueId());

        String raw = player.getPersistentDataContainer().get(locKey, PersistentDataType.STRING);
        if (raw == null) return null;

        String[] parts = raw.split(",");
        return new Location(
                entity.getWorld(),
                Double.parseDouble(parts[0]),
                Double.parseDouble(parts[1]),
                Double.parseDouble(parts[2])
        );
    }

    public void removeEntityLocation(Player player, Entity entity) {
        NamespacedKey locKey = new NamespacedKey(plugin, "entity_loc_" + entity.getUniqueId());
        player.getPersistentDataContainer().remove(locKey);
    }
}
