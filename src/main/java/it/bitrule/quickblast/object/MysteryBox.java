package it.bitrule.quickblast.object;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.entity.Entity;
import cn.nukkit.entity.data.Skin;
import cn.nukkit.entity.item.EntityFirework;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemFirework;
import cn.nukkit.level.Location;
import cn.nukkit.level.Position;
import cn.nukkit.level.particle.CriticalParticle;
import cn.nukkit.math.Vector3;
import cn.nukkit.nbt.NBTIO;
import cn.nukkit.nbt.tag.CompoundTag;
import cn.nukkit.nbt.tag.DoubleTag;
import cn.nukkit.nbt.tag.FloatTag;
import cn.nukkit.nbt.tag.ListTag;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cronclux.entities.impl.Hologram;
import it.bitrule.cronclux.entities.impl.HumanEntity;
import it.bitrule.cronclux.entities.impl.LivingEntity;
import it.bitrule.cronclux.entities.impl.line.HologramTextLine;
import it.bitrule.cronclux.entities.impl.line.provider.StaticTextProvider;
import it.bitrule.cronclux.registry.EntityRegistry;
import it.bitrule.cronclux.registry.HologramRegistry;
import it.bitrule.plorex.crates.object.rewards.CrateReward;
import it.bitrule.quickblast.PluginMain;
import it.bitrule.quickblast.task.MysteryBoxTickTask;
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

            humanEntity.getLocation()
                    .getLevel()
                    .addParticle(new CriticalParticle(humanEntity.getLocation()
                            .add(getRandomVector().multiply(4))
                    ));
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
        hologram.insertLine(HologramTextLine.staticLine(new StaticTextProvider(handItem.getCustomName()), 3, Hologram.LINE_SPACING));
        hologram.setRenderDistance(20);
        ((HumanEntity) entity).setHologram(hologram);

        ((HumanEntity) entity).setInvisible(true);
        entity.syncProperties();
        entity.setRenderDistance(20);

        this.entitiesTicks.put(entity.getEntityId(), 1);
        this.entities.add((HumanEntity) entity);

        EntityRegistry.getInstance().addLivingEntity(entity);
    }

    public void load() {
        this.hologram.insertLine(HologramTextLine.staticLine(
                new StaticTextProvider(TextFormat.colorize("&3&lInfinityHCF")),
                2,
                Hologram.LINE_SPACING
        ));
        this.hologram.insertLine(HologramTextLine.staticLine(
                new StaticTextProvider(TextFormat.colorize("&eAvailable at &3infinitynetwork.tebex.io")),
                0,
                Hologram.LINE_SPACING
        ));

        this.hologram.setRenderDistance(20);

        HologramRegistry.getInstance().addActiveHologram(this.hologram);
    }

    private void finish() {
        for (HumanEntity entity : this.entities) {
            EntityRegistry.getInstance().removeLivingEntity(entity.getSavableId());

            this.location.getLevel().dropItem(this.location, entity.getHandItem());
            entity.unload();
        }

        this.hologram.unload();

        HologramRegistry.getInstance().removeActiveHologram(this.hologram.getSavableId());
    }

    private @NonNull Item getRandomItem() {
        if (this.rewards.length < 9) {
            throw new RuntimeException("Rewards length is less than 16");
        }

        return this.rewards[ThreadLocalRandom.current().nextInt(this.rewards.length)].getRepresentativeItem().toItem();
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

    public static @NonNull Vector3 getRandomVector() {
        ThreadLocalRandom current = ThreadLocalRandom.current();
        return new Vector3(
                (double) current.nextInt() / current.nextInt() * 2 - 1,
                (double) current.nextInt() / current.nextInt() * 2 - 1,
                (double) current.nextInt() / current.nextInt() * 2 - 1
        ).normalize();
    }

    public static void openMysteryBox(@NonNull Player source, @NonNull Position position, @NonNull CrateReward[] rewards) {
        ItemFirework item = new ItemFirework();
        item.addExplosion(new ItemFirework.FireworkExplosion()
                .setTrail(true)
                .type(ItemFirework.FireworkExplosion.ExplosionType.STAR_SHAPED)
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

        source.getInventory().setItemInHand(source.getInventory().getItemInHand().decrement(1));

        Location location = Location.fromObject(position.add(0.5, 3, 0.5), position.getLevel());
        MysteryBox mysteryBox = new MysteryBox(
                location,
                rewards,
                Hologram.create(location),
                source.getSkin()
        );
        mysteryBox.load();

        Server.getInstance().getScheduler().scheduleRepeatingTask(
                PluginMain.getInstance(),
                new MysteryBoxTickTask(mysteryBox),
                3
        );
    }
}