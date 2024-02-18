package it.bitrule.quickblast.airdrops.listener;

import cn.nukkit.Server;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.level.Location;
import cn.nukkit.level.Position;
import it.bitrule.cronclux.entities.impl.Hologram;
import it.bitrule.cronclux.entities.impl.line.HologramTextLine;
import it.bitrule.cronclux.registry.HologramRegistry;
import it.bitrule.plorex.crates.event.CrateOpenEvent;
import it.bitrule.plorex.crates.object.Crate;
import it.bitrule.quickblast.airdrops.PluginMain;
import it.bitrule.quickblast.airdrops.provider.AirDropTextProvider;
import it.bitrule.quickblast.airdrops.task.AirdropUpdateTask;
import lombok.NonNull;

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
        Hologram hologram = Hologram.create(Location.fromObject(position.add(0, 1, 0), position.getLevel()));
        hologram.insertLine(HologramTextLine.updatableLine(
                new AirDropTextProvider(),
                1,
                Hologram.LINE_SPACING
        ));
        hologram.setRenderDistance(20);

        HologramRegistry.getInstance().addActiveHologram(hologram);

        Server.getInstance().getScheduler().scheduleRepeatingTask(
                PluginMain.getInstance(),
                new AirdropUpdateTask(hologram),
                20
        );
    }
}