package com.forbium.giveYourHeart;

import org.bukkit.plugin.java.JavaPlugin;

public final class GiveYourHeart extends JavaPlugin {
    private GYHManager manager;
    @Override
    public void onEnable() {
        // Plugin startup logic
        manager = new GYHManager(this);
        getCommand("heart").setExecutor(new HeartGiveCommand(this));
        getCommand("heartheir").setExecutor(new SetHeirCommand(this, manager));
        getCommand("gethearts").setExecutor(new GetHeartsCommand(this, manager));
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
