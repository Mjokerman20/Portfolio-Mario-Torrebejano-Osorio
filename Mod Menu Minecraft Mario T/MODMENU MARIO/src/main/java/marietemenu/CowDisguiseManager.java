package marietemenu;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

public class CowDisguiseManager {
    private static final Set<UUID> COW_PLAYERS = new HashSet<>();
    private static int tickCounter = 0;

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(CowDisguiseManager::onServerTick);
    }

    public static boolean toggleCow(ServerPlayer player) {
        UUID uuid = player.getUUID();
        if (COW_PLAYERS.contains(uuid)) {
            COW_PLAYERS.remove(uuid);
            return false; // vuelve a ser persona
        } else {
            COW_PLAYERS.add(uuid);
            player.serverLevel().playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.COW_AMBIENT,
                    SoundSource.PLAYERS,
                    1.0F,
                    1.0F
            );
            return true; // ahora es vaca
        }
    }

    public static boolean isCow(UUID uuid) {
        return COW_PLAYERS.contains(uuid);
    }

    public static Set<UUID> getCowPlayers() {
        return COW_PLAYERS;
    }

    private static void onServerTick(MinecraftServer server) {
        tickCounter++;
        boolean playMooThisTick = (tickCounter % 120 == 0); // "muu" cada ~6 segundos

        for (UUID uuid : new HashSet<>(COW_PLAYERS)) {
            ServerPlayer target = server.getPlayerList().getPlayer(uuid);
            if (target == null || !target.isAlive()) {
                continue;
            }

            if (playMooThisTick) {
                target.serverLevel().playSound(
                        null,
                        target.getX(),
                        target.getY(),
                        target.getZ(),
                        SoundEvents.COW_AMBIENT,
                        SoundSource.PLAYERS,
                        1.0F,
                        0.95F + target.getRandom().nextFloat() * 0.1F
                );
            }

            Vec3 delta = target.getDeltaMovement();
            boolean movingHorizontally = (delta.x * delta.x + delta.z * delta.z) > 0.001D;
            if (movingHorizontally && tickCounter % 7 == 0 && target.onGround()) {
                target.serverLevel().playSound(
                        null,
                        target.getX(),
                        target.getY(),
                        target.getZ(),
                        SoundEvents.COW_STEP,
                        SoundSource.PLAYERS,
                        0.45F,
                        1.0F
                );
            }
        }
    }
}