package it.bitrule.quickblast.mysterybox.task;

import cn.nukkit.scheduler.Task;
import it.bitrule.quickblast.mysterybox.object.MysteryBox;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class MysteryBoxTickTask extends Task {

    private final @NonNull MysteryBox mysteryBox;

    private final long timestamp = System.currentTimeMillis();

    private long nextEntitySpawn = 0L;

    @Override
    public void onRun(int i) {
        boolean spawnEntity = System.currentTimeMillis() >= this.nextEntitySpawn;
        if (spawnEntity) this.nextEntitySpawn = System.currentTimeMillis() + 3000L;

        if (this.mysteryBox.tick(System.currentTimeMillis() - this.timestamp, spawnEntity)) {
            this.cancel();
        }
    }
}