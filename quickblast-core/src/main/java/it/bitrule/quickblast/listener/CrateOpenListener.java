package it.bitrule.quickblast.listener;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.entity.item.EntityFirework;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.item.ItemFirework;
import cn.nukkit.item.ItemFirework.FireworkExplosion;
import cn.nukkit.level.Location;
import cn.nukkit.level.Position;
import cn.nukkit.math.BlockFace;
import cn.nukkit.math.Vector3;
import cn.nukkit.nbt.NBTIO;
import cn.nukkit.nbt.tag.CompoundTag;
import cn.nukkit.nbt.tag.DoubleTag;
import cn.nukkit.nbt.tag.FloatTag;
import cn.nukkit.nbt.tag.ListTag;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cronclux.entities.impl.Hologram;
import it.bitrule.cronclux.entities.impl.line.HologramTextLine;
import it.bitrule.cronclux.registry.HologramRegistry;
import it.bitrule.plorex.crates.event.CrateOpenEvent;
import it.bitrule.plorex.crates.object.rewards.CrateReward;
import it.bitrule.quickblast.PluginMain;
import it.bitrule.quickblast.object.MysteryBox;
import it.bitrule.quickblast.provider.AirDropTextProvider;
import it.bitrule.quickblast.task.AirdropUpdateTask;
import it.bitrule.quickblast.task.MysteryBoxTickTask;
import lombok.NonNull;

public final class CrateOpenListener implements Listener {

    @EventHandler
    public void onCrateOpenEvent(@NonNull CrateOpenEvent ev) {
        if (ev.isWithCrate()) return;

        String crateName = ev.getCrate().getName();
        if (!crateName.equalsIgnoreCase(PluginMain.AIRDROPS_CRATE_NAME) && !crateName.equalsIgnoreCase(PluginMain.PP_CRATE_NAME) && !crateName.equalsIgnoreCase(PluginMain.MYSTERY_CRATE_NAME)) return;

        ev.setCancelled();

        Player player = ev.getPlayer();

        if (ev.getPosition().equals(new Vector3())) {
            player.sendMessage("You can't open a crate in this position!");

            return;
        }

        if (PluginMain.getFactionHook().isSystemFaction(ev.getPosition()) && !crateName.equalsIgnoreCase(PluginMain.PP_CRATE_NAME)) {
            player.sendMessage(TextFormat.RED + "You can't open a crate in a safe-zone!");

            return;
        }

        player.getInventory().setItemInHand(player.getInventory().getItemInHand().decrement(1));

        if (crateName.equalsIgnoreCase(PluginMain.AIRDROPS_CRATE_NAME)) {
            this.handleAirdropAnimation(ev.getPosition(), player.getHorizontalFacing(), ev.getRewards());
        } else if (crateName.equalsIgnoreCase(PluginMain.PP_CRATE_NAME)){
            this.handlePartnerPackageAnimation(ev.getPosition(), ev.getRewards(), player);
        } else {
            this.handleMysteryBox(player, ev.getPosition(), ev.getRewards());
        }
    }

    private void handleAirdropAnimation(@NonNull Position position, @NonNull BlockFace blockFace, @NonNull CrateReward[] rewards) {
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
                new AirdropUpdateTask(hologram, blockFace, rewards),
                20
        );
    }

    private void handlePartnerPackageAnimation(@NonNull Position position, @NonNull CrateReward[] rewards, @NonNull Player player) {
        ItemFirework item = new ItemFirework();
        item.addExplosion(new ItemFirework.FireworkExplosion()
                .setTrail(true)
                .type(FireworkExplosion.ExplosionType.STAR_SHAPED)
        );
        item.setFlight(0);

        CompoundTag nbt = new CompoundTag()
                .putList(new ListTag<DoubleTag>("Pos")
                        .add(new DoubleTag("", position.x + 0.5))
                        .add(new DoubleTag("", position.y + 0.5))
                        .add(new DoubleTag("", position.z + 0.5)))
                .putList(new ListTag<DoubleTag>("Motion")
                        .add(new DoubleTag("", 0))
                        .add(new DoubleTag("", 0))
                        .add(new DoubleTag("", 0)))
                .putList(new ListTag<FloatTag>("Rotation")
                        .add(new FloatTag("", 0))
                        .add(new FloatTag("", 0)))
                .putCompound("FireworkItem", NBTIO.putItemHelper(item));

        EntityFirework entity = new EntityFirework(position.getLevel().getChunk(position.getFloorX() >> 4, position.getFloorZ() >> 4), nbt);
        entity.setLifetime(15);
        entity.spawnToAll();

        for (CrateReward crateReward : rewards) {
            crateReward.submit(player);
        }
    }

    private void handleMysteryBox(@NonNull Player source, @NonNull Position position, @NonNull CrateReward[] rewards) {
        ItemFirework item = new ItemFirework();
        item.addExplosion(new ItemFirework.FireworkExplosion()
                .setTrail(true)
                .type(FireworkExplosion.ExplosionType.STAR_SHAPED)
        );
        item.setFlight(0);

        CompoundTag nbt = new CompoundTag()
                .putList(new ListTag<DoubleTag>("Pos")
                        .add(new DoubleTag("", position.x + 0.5))
                        .add(new DoubleTag("", position.y + 0.5))
                        .add(new DoubleTag("", position.z + 0.5)))
                .putList(new ListTag<DoubleTag>("Motion")
                        .add(new DoubleTag("", 0))
                        .add(new DoubleTag("", 0))
                        .add(new DoubleTag("", 0)))
                .putList(new ListTag<FloatTag>("Rotation")
                        .add(new FloatTag("", 0))
                        .add(new FloatTag("", 0)))
                .putCompound("FireworkItem", NBTIO.putItemHelper(item));

        EntityFirework entity = new EntityFirework(position.getLevel().getChunk(position.getFloorX() >> 4, position.getFloorZ() >> 4), nbt);
        entity.setLifetime(15);
        entity.spawnToAll();

        source.getInventory().setItemInHand(source.getInventory().getItemInHand().decrement(1));

        Location location = Location.fromObject(position.add(0.5, 3, 0.5), position.getLevel());
        MysteryBox mysteryBox = new MysteryBox(
                location,
                rewards,
                Hologram.create(location),
                source.getSkin()
        );
        mysteryBox.load();

        Server.getInstance().getScheduler().scheduleRepeatingTask(
                PluginMain.getInstance(),
                new MysteryBoxTickTask(mysteryBox),
                3
        );
    }
}