package it.bitrule.quickblast.mysterybox.object;

import cn.nukkit.entity.Entity;
import cn.nukkit.entity.data.Skin;
import cn.nukkit.item.Item;
import cn.nukkit.level.Location;
import it.bitrule.plorex.crates.object.rewards.CrateReward;
import it.bitrule.plorex.fenix.FenixService;
import it.bitrule.plorex.fenix.entities.impl.HumanEntity;
import it.bitrule.plorex.fenix.entities.impl.LivingEntity;
import it.bitrule.plorex.fenix.hologram.Hologram;
import it.bitrule.plorex.fenix.hologram.line.AbstractTextLine;
import it.bitrule.plorex.fenix.hologram.provider.StaticTextProvider;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@RequiredArgsConstructor @Data
public final class MysteryBox {

    private final @NonNull Location location;
    private final @NonNull CrateReward[] rewards;
    private final @NonNull Hologram hologram;
    private final @NonNull Skin skin;

//    private final @NonNull List<EntityHuman> entities = new ArrayList<>();
    private final @NonNull List<HumanEntity> entities = new ArrayList<>();
    private final @NonNull Map<Long, Integer> entitiesTicks = new HashMap<>();

    private boolean nextTick = false;

    public boolean tick(long timelapse, boolean spawnEntity) {
        if (timelapse > 30000L) {
            this.finish();

            System.out.println("Finished!");

            return true;
        }

        if (spawnEntity) this.spawn();

        for (HumanEntity humanEntity : this.entities) {
            Integer entityTick = this.entitiesTicks.get(humanEntity.getEntityId());
            if (entityTick == null) {
                throw new RuntimeException("Tick not found for entity " + humanEntity.getEntityId());
            }

            Location location = this.getLocation(this.location, entityTick);
            location.setYaw(humanEntity.getLocation().getYaw());
            location.setPitch(humanEntity.getLocation().getPitch());

            if (location.yaw > 375) {
                location.yaw = 0;
            } else {
                location.yaw += 15;
            }

            humanEntity.move(location);
            this.entitiesTicks.put(humanEntity.getEntityId(), entityTick + 1);
        }

        return false;
    }

    private void spawn() {
        if (this.entities.size() == this.rewards.length) return;

        LivingEntity entity = LivingEntity.of("human", this.getLocation(this.location, 1));
        if (!(entity instanceof HumanEntity)) {
            throw new RuntimeException("Entity is not a human");
        }

        entity.setSkin(this.skin);

        Item handItem = this.getRandomItem();
        entity.setHandItem(handItem);

        Hologram hologram = new Hologram(
                UUID.randomUUID(),
                Entity.entityCount++,
                entity.getLocation()
        );
        hologram.addLine(AbstractTextLine.staticLine(new StaticTextProvider(handItem.getCustomName()), 3));
        hologram.setRenderDistance(20);
        ((HumanEntity) entity).setHologram(hologram);

        entity.setInvisible(true);
        entity.syncProperties();
        entity.setRenderDistance(20);

        this.entitiesTicks.put(entity.getEntityId(), 1);
        this.entities.add((HumanEntity) entity);

        FenixService.getEntityController().addActiveEntity(entity);
    }

    public void load() {
        this.hologram.addLines(
                AbstractTextLine.staticLine(
                        new StaticTextProvider("&3&lInfinityHCF"),
                        2
                ),
                AbstractTextLine.staticLine(
                        new StaticTextProvider("&eAvailable at &3infinitynetwork.tebex.io"),
                        0
                )
        );
        this.hologram.setRenderDistance(20);
        FenixService.getHologramController().addActiveHologram(this.hologram);
    }

    private void finish() {
        for (HumanEntity entity : this.entities) {
            FenixService.getEntityController().removeActiveEntity(entity);

            this.location.getLevel().dropItem(this.location, entity.getHandItem());
            entity.reset();
        }

        this.hologram.reset();

        FenixService.getHologramController().removeActiveHologram(this.hologram.getSavableId());
    }

    private @NonNull Item getRandomItem() {
        if (this.rewards.length < 16) {
            throw new RuntimeException("Rewards length is less than 16");
        }

        Item item = null;
        while (item == null) {
            CrateReward reward = this.rewards[ThreadLocalRandom.current().nextInt(this.rewards.length)];
            Item representativeItem = reward.getRepresentativeItem().toItem();
            if (this.entities.stream().anyMatch(entity -> Objects.equals(entity.getHandItem(), representativeItem))) continue;

            item = representativeItem.clone();
        }

        return item;
    }

    private @NonNull Location getLocation(@NonNull Location location, int ticks) {
        double angle = (2 * 3.141 / 2) * ticks;

        return new Location(
                location.getFloorX() + (4.0 * Math.cos(angle / 90)),
                location.getFloorY() + 1.621,
                location.getFloorZ() + (4.0 * Math.sin(angle / 90)),
                0,
                0,
                location.getLevel()
        );
    }
}