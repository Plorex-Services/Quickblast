package it.bitrule.quickblast.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.entity.EntityDamageByEntityEvent;
import lombok.NonNull;

public final class EntityDeathListener implements Listener {

    @EventHandler
    public void onEntityDeathEvent(@NonNull EntityDamageByEntityEvent ev) {
        if (!(ev.getEntity() instanceof cn.nukkit.entity.EntityHuman entityHuman)) return;
        if (!entityHuman.namedTag.contains("quickblast:mysterybox")) return;

        ev.setCancelled();
    }
}