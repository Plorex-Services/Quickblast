package it.bitrule.quickblast.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.item.Item;
import cn.nukkit.level.Position;
import cn.nukkit.math.Vector3;
import cn.nukkit.utils.TextFormat;
import it.bitrule.plorex.crates.event.CrateOpenEvent;
import it.bitrule.plorex.crates.object.rewards.CrateReward;
import it.bitrule.quickblast.PluginMain;
import it.bitrule.quickblast.object.MysteryBox;
import it.bitrule.quickblast.task.AirdropUpdateTask;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class CrateOpenListener implements Listener {

    @EventHandler
    public void onCrateOpenEvent(@NonNull CrateOpenEvent ev) {
        if (ev.isWithCrate()) return;

        Player player = ev.getPlayer();
        if (!player.isOnline()) {
            throw new IllegalStateException("Player is offline!");
        }

        String crateName = ev.getCrate().getName();
        if (!crateName.equalsIgnoreCase(PluginMain.AIRDROPS_CRATE_NAME) && !crateName.equalsIgnoreCase(PluginMain.PP_CRATE_NAME) && !crateName.equalsIgnoreCase(PluginMain.MYSTERY_CRATE_NAME)) return;

        ev.setCancelled();

        if (ev.getPosition().equals(new Vector3())) {
            player.sendMessage("You can't open a crate in this position!");

            return;
        }

        if (PluginMain.getFactionHook().isSystemFaction(ev.getPosition()) && !crateName.equalsIgnoreCase(PluginMain.PP_CRATE_NAME)) {
            player.sendMessage(TextFormat.RED + "You can't open this type of crate here!");

            return;
        }

        Item item = player.getInventory().getItemInHand().clone();
        player.getInventory().setItemInHand(item.decrement(1));

        if (crateName.equalsIgnoreCase(PluginMain.AIRDROPS_CRATE_NAME)) {
            AirdropUpdateTask.openAirDrop(ev.getPosition(), player.getHorizontalFacing(), ev.getRewards());
        } else if (crateName.equalsIgnoreCase(PluginMain.PP_CRATE_NAME)){
            this.handlePartnerPackageAnimation(ev.getPosition(), ev.getRewards(), player);
        } else {
            MysteryBox.openMysteryBox(player, ev.getPosition(), ev.getRewards());
        }
    }

    private void handlePartnerPackageAnimation(@NonNull Position position, @NonNull CrateReward[] rewards, @NonNull Player player) {
        MysteryBox.spawnFirework(position);

        for (CrateReward crateReward : rewards) {
            crateReward.submit(player);
        }
    }
}