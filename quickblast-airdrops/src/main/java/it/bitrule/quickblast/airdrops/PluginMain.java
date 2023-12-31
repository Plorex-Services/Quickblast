package it.bitrule.quickblast.airdrops;

import cn.nukkit.plugin.PluginBase;
import it.bitrule.quickblast.airdrops.listener.CrateOpenListener;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class PluginMain extends PluginBase {

    public final static @NonNull String CRATE_NAME = "AirDrops";

    private static @Nullable PluginMain instance = null;

    public static @NonNull PluginMain getInstance() {
        if (instance == null) {
            throw new IllegalStateException("PluginMain instance is null");
        }

        return instance;
    }

    public final static @NonNull Map<Long, Integer> HOLOGRAM_COOLDOWN = new ConcurrentHashMap<>();

    @Override
    public void onEnable() {
        instance = this;

        this.getServer().getPluginManager().registerEvents(new CrateOpenListener(), this);
    }
}