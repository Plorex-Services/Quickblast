package it.bitrule.quickblast.listener;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.block.BlockEmerald;
import cn.nukkit.block.BlockIron;
import cn.nukkit.entity.item.EntityFirework;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.inventory.Inventory;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemFirework;
import cn.nukkit.item.ItemFirework.FireworkExplosion;
import cn.nukkit.level.Position;
import cn.nukkit.math.Vector3;
import cn.nukkit.nbt.NBTIO;
import cn.nukkit.nbt.tag.CompoundTag;
import cn.nukkit.nbt.tag.DoubleTag;
import cn.nukkit.nbt.tag.FloatTag;
import cn.nukkit.nbt.tag.ListTag;
import cn.nukkit.scheduler.TaskHandler;
import cn.nukkit.utils.TextFormat;
import com.nukkitx.fakeinventories.inventory.ChestFakeInventory;
import it.bitrule.plorex.crates.event.CrateOpenEvent;
import it.bitrule.plorex.crates.object.rewards.CrateReward;
import it.bitrule.quickblast.PluginMain;
import it.bitrule.quickblast.object.MysteryBox;
import it.bitrule.quickblast.task.AirdropUpdateTask;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

@RequiredArgsConstructor
public final class CrateOpenListener implements Listener {

    private final @NonNull List<String> vKits;

    @EventHandler
    public void onCrateOpenEvent(@NonNull CrateOpenEvent ev) {
        if (ev.isWithCrate()) return;

        Player player = ev.getPlayer();
        if (!player.isOnline()) {
            throw new IllegalStateException("Player is offline!");
        }

        String crateName = ev.getCrate().getName();
        if (this.vKits.contains(crateName.toLowerCase())) {
            this.showVKitAnimation(player, ev.getRewards(), crateName);

            return;
        }

        if (!crateName.equalsIgnoreCase(PluginMain.AIRDROPS_CRATE_NAME) && !crateName.equalsIgnoreCase(PluginMain.PP_CRATE_NAME) && !crateName.equalsIgnoreCase(PluginMain.MYSTERY_CRATE_NAME)) return;

        ev.setCancelled();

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
            AirdropUpdateTask.openAirDrop(ev.getPosition(), player.getHorizontalFacing(), ev.getRewards());
        } else if (crateName.equalsIgnoreCase(PluginMain.PP_CRATE_NAME)){
            this.handlePartnerPackageAnimation(ev.getPosition(), ev.getRewards(), player);
        } else {
            MysteryBox.openMysteryBox(player, ev.getPosition(), ev.getRewards());
        }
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

    private void showVKitAnimation(@NonNull Player player, @NonNull CrateReward[] rewards, @NonNull String displayName) {
        ChestFakeInventory chestFakeInventory = new ChestFakeInventory();
        chestFakeInventory.setName(TextFormat.colorize("&r&7Unlock &l" + displayName + "&r&7 vKit?"));

        for (int slot = 9; slot < 18; slot++) {
            chestFakeInventory.setItem(slot, (slot == 9 ? new BlockEmerald() : new BlockIron()).toItem());
        }

        AtomicInteger currentSlot = new AtomicInteger(9);
        AtomicInteger currentTick = new AtomicInteger(0);

        AtomicReference<TaskHandler> taskHandler = new AtomicReference<>(null);
        Server.getInstance()
                .getScheduler()
                .scheduleDelayedRepeatingTask(
                        PluginMain.getInstance(),
                        () -> {
                            // Cancel the task and submit the rewards if the animation is over or the player closes the inventory
                            if (currentTick.get() == 15 || chestFakeInventory.getViewers().isEmpty()) {
                                Optional.ofNullable(taskHandler.get())
                                        .ifPresentOrElse(
                                                TaskHandler::cancel,
                                                () -> {
                                                    throw new IllegalStateException("TaskHandler is null!");
                                                });

                                for (CrateReward crateReward : rewards) {
                                    crateReward.submit(player);
                                }

                                return;
                            }

                            updateSlot(chestFakeInventory, currentSlot.getAndIncrement(), currentSlot.get() == 18 ? 9 : currentSlot.get());
                            currentTick.incrementAndGet();
                        },
                        10,
                        10
                );
    }

    private void updateSlot(Inventory inventory, int oldSlot, int newSlot) {
        Item oldItem = inventory.getItem(newSlot);

        inventory.setItem(newSlot, inventory.getItem(oldSlot));
        inventory.setItem(oldSlot, oldItem);
    }
}