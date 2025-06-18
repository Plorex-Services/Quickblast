package it.bitrule.quickblast.task;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.blockentity.BlockEntity;
import cn.nukkit.blockentity.BlockEntityChest;
import cn.nukkit.inventory.Inventory;
import cn.nukkit.item.Item;
import cn.nukkit.level.Location;
import cn.nukkit.network.protocol.BossEventPacket;
import cn.nukkit.scheduler.Task;
import cn.nukkit.utils.BossBarColor;
import cn.nukkit.utils.DummyBossBar;
import cn.nukkit.utils.TextFormat;
import it.bitrule.chorpi.faction.Faction;
import it.bitrule.chorpi.registry.FactionRegistry;
import it.bitrule.chorpi.utils.cuboid.Cuboid;
import it.bitrule.plorex.crates.manager.CrateManager;
import it.bitrule.plorex.crates.object.Crate;
import it.bitrule.plorex.crates.object.rewards.CrateItem;
import it.bitrule.plorex.crates.object.rewards.CrateReward;
import it.bitrule.stray.common.utils.date.DateUtils;
import it.bitrule.stray.server.ScoreboardManager;
import lombok.AllArgsConstructor;
import lombok.NonNull;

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
        Faction faction = FactionRegistry.getInstance()
                .getFactionByName("Treasure Island")
                .orElse(null);
        if (faction == null) return;

        if (this.countdown <= 500) {
            for (Player player : Server.getInstance().getOnlinePlayers().values()) {
                if (!player.isOnline()) continue;

                tryShowBossbar(player, faction);
            }
        }

        if (--this.countdown > 0) {
            if (this.countdown == 300) {
                Server.getInstance().executeCommand(
                        Server.getInstance().getConsoleSender(),
                        "countdown start 0 \"&6&lTreasure Island&r&8:&e\" 300"
                );
            }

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
                        while (inventory.getItem(randomSlot).equals(Item.AIR)) {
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

    public void tryShowBossbar(@NonNull Player player, @NonNull Faction faction) {
        DummyBossBar dummyBossBar = ScoreboardManager.getBossBar(player);

        if (player.getDummyBossBar(dummyBossBar.getBossBarId()) == null) {
            player.createBossBar(dummyBossBar);
        }

        if (this.countdown == 1) {
            player.removeBossBar(dummyBossBar.getBossBarId());
            return;
        }

        String text = "&6&lTreasure Island&r &7(&f" + DateUtils.parseMillis(this.countdown * 1000L) + "&7)";
        Location hq = faction.getFactionData().getHq();
        if (hq != null) {
            text += "\n&f\n    &uX: &f" + hq.getFloorX() + " &7- &uY: &f" + hq.getFloorY() + " &7- &uZ: &f" + hq.getFloorZ();
        }

        dummyBossBar.setText(TextFormat.colorize(text));
        dummyBossBar.setLength((float) (this.countdown * 100) / this.initialCountdown);
        dummyBossBar.setColor(BossBarColor.YELLOW);

        dummyBossBar.reshow();
        this.sendSetBossBarTexture(dummyBossBar.getBossBarId(), dummyBossBar.getColor(), player);
    }

    private void sendSetBossBarTexture(long bossBarId, @NonNull BossBarColor color, @NonNull Player player) {
        BossEventPacket pk = new BossEventPacket();
        pk.bossEid = bossBarId;
        pk.type = BossEventPacket.TYPE_TEXTURE;
        pk.color = color.ordinal();
        player.dataPacket(pk);
    }
}