package it.bitrule.quickblast.airdrops.task;

import cn.nukkit.block.BlockID;
import cn.nukkit.entity.item.EntityFallingBlock;
import cn.nukkit.level.Location;
import cn.nukkit.level.Sound;
import cn.nukkit.nbt.tag.CompoundTag;
import cn.nukkit.nbt.tag.DoubleTag;
import cn.nukkit.nbt.tag.FloatTag;
import cn.nukkit.nbt.tag.ListTag;
import cn.nukkit.scheduler.Task;
import it.bitrule.plorex.fenix.FenixService;
import it.bitrule.plorex.fenix.hologram.Hologram;
import lombok.NonNull;

public final class AirdropUpdateTask extends Task {

    private final @NonNull Hologram hologram;

    private int ticks;

    public AirdropUpdateTask(@NonNull Hologram hologram) {
        this.hologram = hologram;

        this.ticks = 6;
    }

    @Override
    public void onRun(int currentTick) {
        Location location = this.hologram.getLocation().clone();

        if (this.ticks-- <= 1) {
            FenixService.getHologramController().removeActiveHologram(this.hologram.getSavableId());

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
                            .putByte("Data", 0)
            );
            entityFallingBlock.spawnToAll();

            return;
        }

        location.getLevel().addSound(location, Sound.RANDOM_ORB);

        // TODO: Update hologram
    }
}