package it.bitrule.quickblast.task;

import cn.nukkit.Server;
import cn.nukkit.blockentity.BlockEntity;
import cn.nukkit.blockentity.BlockEntityChest;
import cn.nukkit.inventory.Inventory;
import cn.nukkit.scheduler.Task;
import cn.nukkit.utils.TextFormat;
import it.bitrule.chorpi.faction.Faction;
import it.bitrule.chorpi.registry.FactionRegistry;
import it.bitrule.chorpi.utils.cuboid.Cuboid;
import it.bitrule.plorex.crates.manager.CrateManager;
import it.bitrule.plorex.crates.object.Crate;
import it.bitrule.plorex.crates.object.rewards.CrateItem;
import it.bitrule.plorex.crates.object.rewards.CrateReward;
import it.bitrule.stray.common.utils.date.DateUtils;
import lombok.AllArgsConstructor;

import java.util.concurrent.ThreadLocalRandom;

@AllArgsConstructor
public final class TreasureIslandUpdateTask extends Task {

    private final int initialCountdown;
    private int countdown;

    /**
     * 这个任务被执行时，会调用的过程。<br>
     * What will be called when the task is executed.
     *
     * @param currentTick 服务器从开始运行到现在所经过的tick数，20ticks = 1秒，1tick = 0.05秒。<br>
     *                    The elapsed tick count from the server is started. 20ticks = 1second, 1tick = 0.05second.
     * @since Nukkit 1.0 | Nukkit API 1.0.0
     */
    @Override
    public void onRun(int currentTick) {
        if (--this.countdown > 0) {
            int divisors = -1;
            if (this.countdown > 600) {
                divisors = 600;
            } else if (this.countdown > 60) {
                divisors = 60;
            } else if (this.countdown > 10) {
                divisors = 10;
            } else if (this.countdown == 10 || this.countdown < 6) {
                divisors = 1;
            }

            if (divisors > 0 && this.countdown % divisors == 0) {
                Server.getInstance().broadcastMessage(TextFormat.colorize("&6&lTreasure Island&r&e will refill in &6" + DateUtils.parseMillis(this.countdown * 1000L)));
            }

            return;
        }

        this.countdown = this.initialCountdown;

        Faction faction = FactionRegistry.getInstance()
                .getFactionByName("Treasure Island")
                .orElse(null);
        if (faction == null) return;

        Crate crate = CrateManager.getInstance()
                .getObjectCache()
                .findById("Treasure Island".toLowerCase())
                .orElse(null);
        if (crate == null) return;

        Server.getInstance().broadcastMessage(TextFormat.colorize("&6&lTreasure Island&r&e has just refilled!"));

        for (Cuboid cuboid : faction.getFactionData().getCuboids().values()) {
            for (BlockEntity blockEntity : cuboid.getWorld().getBlockEntities().values()) {
                if (!cuboid.isInside(blockEntity) || !(blockEntity instanceof BlockEntityChest)) continue;

                Inventory inventory = ((BlockEntityChest) blockEntity).getInventory();
                inventory.clearAll();

                for (CrateReward crateReward : crate.rollRewards(5)) {
                    for (CrateItem crateItem : crateReward.getGivenItems()) {
                        int randomSlot = getRandomSlot(inventory.getSize());
                        while (inventory.getItem(randomSlot).getId() != 0) {
                            randomSlot = getRandomSlot(inventory.getSize());
                        }

                        inventory.setItem(randomSlot, crateItem.toItem());
                    }
                }
            }
        }
    }

    private int getRandomSlot(int bound) {
        return ThreadLocalRandom.current().nextInt(0, bound);
    }
}