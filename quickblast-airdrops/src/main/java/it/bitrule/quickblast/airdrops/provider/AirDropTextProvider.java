package it.bitrule.quickblast.airdrops.provider;

import cn.nukkit.utils.TextFormat;
import it.bitrule.plorex.fenix.hologram.provider.TextProvider;
import it.bitrule.plorex.fenix.player.LocalPlayer;
import it.bitrule.quickblast.airdrops.PluginMain;
import lombok.NonNull;

public final class AirDropTextProvider implements TextProvider {

    @Override
    public @NonNull String provide(@NonNull LocalPlayer localPlayer, long entityId) {
        Integer cooldown = PluginMain.HOLOGRAM_COOLDOWN.get(entityId);
        if (cooldown == null) return TextFormat.colorize("&sAirdrop&7 is coming!");

        return TextFormat.colorize("&sAirdrop&7 is coming in &b" + cooldown + "&7 seconds!");
    }
}