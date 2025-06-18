package it.bitrule.quickblast.object;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.entity.Entity;
import cn.nukkit.entity.EntityHuman;
import cn.nukkit.entity.data.Skin;
import cn.nukkit.entity.effect.Effect;
import cn.nukkit.entity.effect.EffectType;
import cn.nukkit.entity.item.EntityFireworksRocket;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemFireworkRocket;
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
import it.bitrule.cronclux.entities.impl.line.HologramTextLine;
import it.bitrule.cronclux.entities.impl.line.provider.StaticTextProvider;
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

    public final static @NonNull Map<Long, MysteryBox> boxes = new HashMap<>();

    private final @NonNull Location location;
    private final @NonNull CrateReward[] rewards;
    private final @NonNull Hologram hologram;
    private final @NonNull Skin skin;

//    private final @NonNull List<EntityHuman> entities = new ArrayList<>();
    private final @NonNull List<EntityHuman> entities = new ArrayList<>();
    private final @NonNull Map<Long, Hologram> holograms = new HashMap<>();

    private final @NonNull Map<Long, Integer> entitiesTicks = new HashMap<>();

    private boolean nextTick = false;

    public boolean tick(long timelapse, boolean spawnEntity) {
        if (timelapse > 30000L) {
            this.finish(true);

            return true;
        }

        if (spawnEntity) this.spawn();

        for (EntityHuman humanEntity : this.entities) {
            if (!humanEntity.isAlive() || humanEntity.isClosed()) continue;

            Hologram hologram = this.holograms.get(humanEntity.getId());
            if (hologram == null) {
                throw new RuntimeException("Hologram not found for entity " + humanEntity.getId());
            }

            Integer entityTick = this.entitiesTicks.get(humanEntity.getId());
            if (entityTick == null) {
                throw new RuntimeException("Tick not found for entity " + humanEntity.getId());
            }

            Location location = this.getLocation(this.location, entityTick);
            location.setYaw(humanEntity.getLocation().getYaw());
            location.setPitch(humanEntity.getLocation().getPitch());

            if (location.yaw > 375) {
                location.yaw = 0;
            } else {
                location.yaw += 15;
            }

            humanEntity.teleport(location);
            hologram.move(location);

            this.entitiesTicks.put(humanEntity.getId(), entityTick + 1);

            humanEntity.getLocation()
                    .getLevel()
                    .addParticle(new CriticalParticle(humanEntity.getLocation()
                            .add(getRandomVector().multiply(4))
                    ));
        }

        return false;
    }

    private void spawn() {
        if (this.entities.size() == 9) return;

        EntityHuman entity = new EntityHuman(this.location.getChunk(), Entity.getDefaultNBT(this.getLocation(this.location, 1)));
        entity.namedTag.putBoolean("quickblast:mysterybox", true);
        entity.setSkin(this.skin);

        Item handItem = this.getRandomItem();
        entity.getInventory().setItemInHand(handItem);

        entity.spawnToAll();
        entity.addEffect(Effect.get(EffectType.INVISIBILITY).setVisible(false));

        Hologram hologram = Hologram.create(entity.getLocation());
        hologram.insertLine(HologramTextLine.staticLine(new StaticTextProvider(handItem.getCustomName()), 3, Hologram.LINE_SPACING));
        hologram.setRenderDistance(20);

        HologramRegistry.getInstance().addActiveHologram(hologram);
        this.holograms.put(entity.getId(), hologram);

        this.entitiesTicks.put(entity.getId(), 1);
        this.entities.add(entity);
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

    public void finish(boolean remove) {
        if (remove) boxes.remove(this.hologram.getEntityId());

        for (EntityHuman entity : this.entities) {
            this.location.getLevel().dropItem(this.location, entity.getInventory().getItemInHand());

            entity.close();
        }

        for (Hologram hologram : new HashMap<>(this.holograms).values()) {
            HologramRegistry.getInstance().removeActiveHologram(hologram.getSavableId());
        }

        this.holograms.clear();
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
        spawnFirework(position);

        Location location = Location.fromObject(position.add(0.5, 3, 0.5), position.getLevel());
        MysteryBox mysteryBox = new MysteryBox(
                location,
                rewards,
                Hologram.create(location),
                source.getSkin()
        );
        mysteryBox.load();

        boxes.put(mysteryBox.getHologram().getEntityId(), mysteryBox);

        Server.getInstance().getScheduler().scheduleRepeatingTask(
                PluginMain.getInstance(),
                new MysteryBoxTickTask(mysteryBox),
                3
        );
    }

    public static void spawnFirework(@NonNull Position position) {
        ItemFireworkRocket item = new ItemFireworkRocket();
        item.addExplosion(new ItemFireworkRocket.FireworkExplosion()
                .setTrail(true)
                .type(ItemFireworkRocket.FireworkExplosion.ExplosionType.STAR_SHAPED)
        );

        CompoundTag nbt = new CompoundTag()
                .putList("Pos", new ListTag<DoubleTag>()
                        .add(new DoubleTag(position.x + 0.5))
                        .add(new DoubleTag(position.y + 0.5))
                        .add(new DoubleTag(position.z + 0.5)))
                .putList("Motion", new ListTag<DoubleTag>()
                        .add(new DoubleTag(0))
                        .add(new DoubleTag(0))
                        .add(new DoubleTag(0)))
                .putList("Rotation", new ListTag<FloatTag>()
                        .add(new FloatTag(0))
                        .add(new FloatTag(0)))
                .putCompound("FireworkItem", NBTIO.putItemHelper(item));

        EntityFireworksRocket entity = new EntityFireworksRocket(position.getLevel().getChunk(position.getFloorX() >> 4, position.getFloorZ() >> 4), nbt);
        entity.spawnToAll();
    }
}