package it.bitrule.quickblast.object;

import it.bitrule.plorex.crates.object.rewards.CrateReward;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor @Data
public final class AirdropLoot {

    private final long entityId;
    private final @NonNull CrateReward[] crateRewards;
}