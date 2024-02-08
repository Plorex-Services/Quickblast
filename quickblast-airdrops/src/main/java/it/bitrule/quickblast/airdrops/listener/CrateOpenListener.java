package it.bitrule.quickblast.airdrops.listener;

import cn.nukkit.Server;
import cn.nukkit.entity.Entity;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.level.Location;
import cn.nukkit.level.Position;
import it.bitrule.plorex.crates.event.CrateOpenEvent;
import it.bitrule.plorex.crates.object.Crate;
import it.bitrule.plorex.fenix.LocalRegistry;
import it.bitrule.plorex.fenix.controller.HologramTextController;
import it.bitrule.plorex.fenix.hologram.Hologram;
import it.bitrule.plorex.fenix.hologram.line.UpdatableTextLineImpl;
import it.bitrule.quickblast.airdrops.PluginMain;
import it.bitrule.quickblast.airdrops.provider.AirDropTextProvider;
import it.bitrule.quickblast.airdrops.task.AirdropUpdateTask;
import lombok.NonNull;

import java.util.UUID;

public final class CrateOpenListener implements Listener {

    @EventHandler
    public void onCrateOpenEvent(@NonNull CrateOpenEvent ev) {
        if (ev.isWithCrate()) return;

        Crate crate = ev.getCrate();
        if (!crate.getName().equalsIgnoreCase(PluginMain.CRATE_NAME)) return;

        ev.setCancelled();

        this.startAirdrop(ev.getPosition());
    }

    private void startAirdrop(@NonNull Position position) {
        Hologram hologram = new Hologram(
                UUID.randomUUID(),
                Entity.entityCount++,
                Location.fromObject(position.add(0, 1, 0), position.getLevel())
        );
        hologram.addLine(new UpdatableTextLineImpl(
                new AirDropTextProvider(),
                HologramTextController.defaultDataProperties(),
                Entity.entityCount++,
                1
        ));
        hologram.setRenderDistance(20);
        LocalRegistry.getHologramController().addActiveHologram(hologram);

        Server.getInstance().getScheduler().scheduleRepeatingTask(
                PluginMain.getInstance(),
                new AirdropUpdateTask(hologram),
                20
        );
    }
}