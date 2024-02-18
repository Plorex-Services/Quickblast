package it.bitrule.quickblast.airdrops.provider;

import cn.nukkit.utils.TextFormat;
import it.bitrule.cronclux.entities.impl.line.provider.TextProvider;
import it.bitrule.cronclux.player.LocalPlayer;
import it.bitrule.quickblast.airdrops.PluginMain;
import lombok.Data;
import lombok.NonNull;

@Data
public final class AirDropTextProvider implements TextProvider {

    private final @NonNull String mainText = TextFormat.colorize("&sAirdrop&7 is coming in &b<cooldown>&7 seconds!");

    @Override
    public @NonNull String provide(@NonNull LocalPlayer localPlayer, long entityId) {
        Integer cooldown = PluginMain.HOLOGRAM_COOLDOWN.get(entityId);
        if (cooldown == null) return TextFormat.colorize("&sAirdrop&7 is coming!");

        return this.mainText.replace("<cooldown>", String.valueOf(cooldown));
    }

    @Override
    public @NonNull String getOriginalName() {
        return "airdrops";
    }
}