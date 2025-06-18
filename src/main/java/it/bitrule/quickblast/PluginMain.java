package it.bitrule.quickblast;

import cn.nukkit.plugin.PluginBase;
import cn.nukkit.plugin.service.RegisteredServiceProvider;
import it.bitrule.factions.api.FactionHook;
import it.bitrule.quickblast.listener.CrateOpenListener;
import it.bitrule.quickblast.listener.EntityBlockChangeListener;
import it.bitrule.quickblast.listener.EntityDeathListener;
import it.bitrule.quickblast.object.AirdropLoot;
import it.bitrule.quickblast.object.MysteryBox;
import it.bitrule.quickblast.task.TreasureIslandUpdateTask;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class PluginMain extends PluginBase {

    public final static @NonNull String AIRDROPS_CRATE_NAME = "AirDrops";
    public final static @NonNull String PP_CRATE_NAME = "PartnerPackage";
    public final static @NonNull String MYSTERY_CRATE_NAME = "MysteryBox";

    private static @Nullable PluginMain instance = null;
    /**
     * The faction hook, if any is available.
     */
    private static @Nullable FactionHook factionHook = null;

    public static @NonNull PluginMain getInstance() {
        if (instance == null) {
            throw new IllegalStateException("PluginMain instance is null");
        }

        return instance;
    }

    public final static @NonNull Map<Long, Integer> HOLOGRAM_COOLDOWN = new ConcurrentHashMap<>();

    public final static @NonNull Map<Long, AirdropLoot> AIR_DROP_LOOT = new ConcurrentHashMap<>();

    @Override
    public void onEnable() {
        instance = this;

        this.saveDefaultConfig();

        RegisteredServiceProvider<FactionHook> factionHookProvider = this.getServer().getServiceManager().getProvider(FactionHook.class);
        if (factionHookProvider == null) {
            throw new IllegalStateException("FactionHook is null!");
        }

        factionHook = factionHookProvider.getProvider();

        this.getServer().getPluginManager().registerEvents(new CrateOpenListener(), this);
        this.getServer().getPluginManager().registerEvents(new EntityDeathListener(), this);
        this.getServer().getPluginManager().registerEvents(new EntityBlockChangeListener(), this);

        int countdown = this.getConfig().getInt("treasure-island-countdown", 0);
        this.getServer()
                .getScheduler()
                .scheduleRepeatingTask(
                        this,
                        new TreasureIslandUpdateTask(countdown, countdown),
                        20,
                        true
                );
    }

    @Override
    public void onDisable() {
        for (MysteryBox mysteryBox : MysteryBox.boxes.values()) {
            mysteryBox.finish(false);
        }
    }

    /**
     * Returns the faction hook, if any is available.
     *
     * @return The faction hook, if any is available.
     */
    public static @NonNull FactionHook getFactionHook() {
        if (factionHook == null) {
            throw new IllegalStateException("FactionHook is null!");
        }

        return factionHook;
    }
}