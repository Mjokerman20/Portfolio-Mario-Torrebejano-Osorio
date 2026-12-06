package marietemenu;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public class FreezeManager {
    private static final Set<UUID> FROZEN_PLAYERS = new HashSet<>();
    private static final Map<UUID, Vec3> FROZEN_POSITIONS = new HashMap<>();

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(FreezeManager::onServerTick);
    }

    public static boolean toggleFreeze(ServerPlayer player) {
        UUID uuid = player.getUUID();
        if (FROZEN_PLAYERS.contains(uuid)) {
            FROZEN_PLAYERS.remove(uuid);
            FROZEN_POSITIONS.remove(uuid);
            return false; // ahora descongelado
        } else {
            FROZEN_PLAYERS.add(uuid);
            FROZEN_POSITIONS.put(uuid, player.position());
            return true; // ahora congelado
        }
    }

    public static boolean isFrozen(UUID uuid) {
        return FROZEN_PLAYERS.contains(uuid);
    }

    private static void onServerTick(MinecraftServer server) {
        for (UUID uuid : new HashSet<>(FROZEN_PLAYERS)) {
            ServerPlayer target = server.getPlayerList().getPlayer(uuid);
            if (target == null) {
                continue;
            }

            Vec3 lockedPos = FROZEN_POSITIONS.get(uuid);
            if (lockedPos == null) {
                lockedPos = target.position();
                FROZEN_POSITIONS.put(uuid, lockedPos);
            }

            target.setDeltaMovement(0.0D, 0.0D, 0.0D);
            target.hurtMarked = true;
            if (target.distanceToSqr(lockedPos) > 0.0001D) {
                target.teleportTo(
                        target.serverLevel(),
                        lockedPos.x,
                        lockedPos.y,
                        lockedPos.z,
                        target.getYRot(),
                        target.getXRot()
                );
            }
        }
    }
}