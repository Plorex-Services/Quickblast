package it.bitrule.quickblast.task;

import cn.nukkit.block.BlockID;
import cn.nukkit.entity.item.EntityFallingBlock;
import cn.nukkit.level.Location;
import cn.nukkit.level.Sound;
import cn.nukkit.math.BlockFace;
import cn.nukkit.nbt.tag.CompoundTag;
import cn.nukkit.nbt.tag.DoubleTag;
import cn.nukkit.nbt.tag.FloatTag;
import cn.nukkit.nbt.tag.ListTag;
import cn.nukkit.scheduler.Task;
import it.bitrule.cronclux.entities.impl.Hologram;
import it.bitrule.cronclux.registry.HologramRegistry;
import it.bitrule.plorex.crates.object.rewards.CrateReward;
import it.bitrule.quickblast.PluginMain;
import it.bitrule.quickblast.object.AirdropLoot;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class AirdropUpdateTask extends Task {

    private final @NonNull Hologram hologram;
    private final @NonNull BlockFace blockFace;
    private final @NonNull CrateReward[] crateRewards;

    private int ticks = 6;

    @Override
    public void onRun(int currentTick) {
        Location location = this.hologram.getLocation().clone();
        if (this.ticks-- <= 1) {
            HologramRegistry.getInstance().removeActiveHologram(this.hologram.getSavableId());

            location = location.add(0, 10, 0);

            EntityFallingBlock entityFallingBlock = new EntityFallingBlock(
                    this.hologram.getLocation().getChunk(),
                    new CompoundTag()
                            .putList(new ListTag<DoubleTag>("Pos")
                                    .add(new DoubleTag("", location.x + 0.5))
                                    .add(new DoubleTag("", location.y))
                                    .add(new DoubleTag("", location.z + 0.5)))
                            .putList(new ListTag<DoubleTag>("Motion")
                                    .add(new DoubleTag("", 0))
                                    .add(new DoubleTag("", 0))
                                    .add(new DoubleTag("", 0)))

                            .putList(new ListTag<FloatTag>("Rotation")
                                    .add(new FloatTag("", 0))
                                    .add(new FloatTag("", 0)))
                            .putInt("TileID", BlockID.DROPPER)
                            .putByte("Data", this.blockFace.getOpposite().getIndex())
            );

            PluginMain.AIR_DROP_LOOT.put(entityFallingBlock.getId(), new AirdropLoot(
                    entityFallingBlock.getId(),
                    this.crateRewards
            ));

            entityFallingBlock.spawnToAll();

            this.getHandler().cancel();

            PluginMain.HOLOGRAM_COOLDOWN.remove(this.hologram.getEntityId());

            return;
        }

        PluginMain.HOLOGRAM_COOLDOWN.put(this.hologram.getEntityId(), this.ticks);

        location.getLevel().addSound(location, Sound.RANDOM_ORB);

        // TODO: Update hologram
    }
}