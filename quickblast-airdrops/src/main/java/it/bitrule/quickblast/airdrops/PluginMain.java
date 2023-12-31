package it.bitrule.quickblast.airdrops;

import cn.nukkit.plugin.PluginBase;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

public final class PluginMain extends PluginBase {

    public final static @NonNull String CRATE_NAME = "AirDrops";

    private static @Nullable PluginMain instance = null;

    public static @NonNull PluginMain getInstance() {
        if (instance == null) {
            throw new IllegalStateException("PluginMain instance is null");
        }

        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;
    }
}