package it.bitrule.quickblast.mysterybox.listener;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.entity.Entity;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.level.Location;
import cn.nukkit.math.Vector3;
import it.bitrule.plorex.crates.event.CrateOpenEvent;
import it.bitrule.plorex.crates.object.Crate;
import it.bitrule.plorex.fenix.hologram.Hologram;
import it.bitrule.quickblast.mysterybox.PluginMain;
import it.bitrule.quickblast.mysterybox.object.MysteryBox;
import it.bitrule.quickblast.mysterybox.task.MysteryBoxTickTask;
import lombok.NonNull;

import java.util.UUID;

public final class CrateOpenListener implements Listener {

    @EventHandler
    public void onCrateOpenEvent(@NonNull CrateOpenEvent ev) {
        if (ev.isWithCrate()) return;

        Player player = ev.getPlayer();
        if (!player.isOnline()) {
            throw new RuntimeException("Player is not online!");
        }

        Crate crate = ev.getCrate();
        if (!crate.getName().equalsIgnoreCase(PluginMain.CRATE_NAME)) return;

        ev.setCancelled();

        if (ev.getPosition().equals(Vector3.ZERO)) {
            player.sendMessage("You can't open a crate in this position!");

            return;
        }

        player.getInventory().setItemInHand(player.getInventory().getItemInHand().decrement(1));

        Location location = Location.fromObject(ev.getPosition().add(0.5, 3, 0.5), ev.getPosition().getLevel());
        MysteryBox mysteryBox = new MysteryBox(
                location,
                ev.getRewards(),
                new Hologram(
                    UUID.randomUUID(),
                    Entity.entityCount++,
                    location
                ),
                player.getSkin()
        );
        mysteryBox.load();

        Server.getInstance().getScheduler().scheduleRepeatingTask(
                PluginMain.getInstance(),
                new MysteryBoxTickTask(mysteryBox),
                3
        );
    }
}