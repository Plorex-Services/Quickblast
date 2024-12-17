package it.bitrule.quickblast.listener;

import cn.nukkit.Server;
import cn.nukkit.blockentity.BlockEntity;
import cn.nukkit.blockentity.BlockEntityDropper;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.entity.EntityBlockChangeEvent;
import cn.nukkit.level.Position;
import cn.nukkit.nbt.tag.CompoundTag;
import it.bitrule.plorex.crates.object.rewards.CrateReward;
import it.bitrule.quickblast.PluginMain;
import it.bitrule.quickblast.object.AirdropLoot;
import lombok.NonNull;

public final class EntityBlockChangeListener implements Listener {

    @EventHandler
    public void onEntityBlockChangeEvent(@NonNull EntityBlockChangeEvent ev) {
        AirdropLoot loot = PluginMain.AIR_DROP_LOOT.remove(ev.getEntity().getId());
        if (loot == null) return;

        Position position = ev.getFrom().floor();

        Server.getInstance().getScheduler().scheduleDelayedTask(
                PluginMain.getInstance(),
                () -> {
                    BlockEntity blockEntityDropper = BlockEntityDropper.createBlockEntity(
                            BlockEntity.DROPPER,
                            position,
                            new CompoundTag("")
                                    .putString("id", BlockEntity.DROPPER)
                                    .putInt("x", position.getFloorX())
                                    .putInt("y", position.getFloorY())
                                    .putInt("z", position.getFloorZ())
                    );
                    if (!(blockEntityDropper instanceof BlockEntityDropper)) {
                        throw new IllegalStateException("BlockEntityDropper is not a BlockEntityDropper");
                    }

                    ((BlockEntityDropper) blockEntityDropper).spawnToAll();

                    for (CrateReward crateReward : loot.getCrateRewards()) {
                        crateReward.getGivenItems().forEach(crateItem -> ((BlockEntityDropper) blockEntityDropper).getInventory().addItem(crateItem.toItem()));
                    }
                },
                5
        );
    }
}