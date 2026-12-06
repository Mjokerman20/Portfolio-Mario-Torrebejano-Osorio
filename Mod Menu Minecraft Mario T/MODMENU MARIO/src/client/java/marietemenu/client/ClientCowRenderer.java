package marietemenu.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ClientCowRenderer {
    private static final Set<UUID> CLIENT_COW_PLAYERS = new HashSet<>();
    private static final Map<UUID, Cow> DUMMY_COWS = new HashMap<>();
    private static final Map<UUID, Vec3> SMOOTH_POS = new HashMap<>();

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(ClientCowRenderer::onClientTick);
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null) {
                return;
            }

            Vec3 camPos = context.camera().getPosition();
            PoseStack poseStack = context.matrixStack();
            MultiBufferSource bufferSource = context.consumers();
            if (poseStack == null || bufferSource == null) {
                return;
            }

            EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
            float partialTick = context.tickDelta();

            for (Player player : mc.level.players()) {
                UUID uuid = player.getUUID();
                if (!CLIENT_COW_PLAYERS.contains(uuid)) {
                    continue;
                }

                if (player == mc.player && mc.options.getCameraType().isFirstPerson()) {
                    continue;
                }

                Cow cow = getOrCreateCow(uuid, mc.level);

                double interpX = player.xOld + (player.getX() - player.xOld) * partialTick;
                double interpY = player.yOld + (player.getY() - player.yOld) * partialTick;
                double interpZ = player.zOld + (player.getZ() - player.zOld) * partialTick;

                Vec3 targetPos = new Vec3(interpX, interpY, interpZ);
                Vec3 currentCowPos = SMOOTH_POS.getOrDefault(uuid, targetPos);

                // Seguimiento suave con un pequeño delay sin romper el renderizado
                double followFactor = 0.22D;
                double nextX = currentCowPos.x + (targetPos.x - currentCowPos.x) * followFactor;
                double nextY = currentCowPos.y + (targetPos.y - currentCowPos.y) * followFactor;
                double nextZ = currentCowPos.z + (targetPos.z - currentCowPos.z) * followFactor;
                Vec3 nextCowPos = new Vec3(nextX, nextY, nextZ);
                SMOOTH_POS.put(uuid, nextCowPos);

                cow.setPos(nextCowPos.x, nextCowPos.y, nextCowPos.z);
                cow.xo = currentCowPos.x;
                cow.yo = currentCowPos.y;
                cow.zo = currentCowPos.z;
                cow.setYRot(player.getYRot());
                cow.yRotO = player.yRotO;
                cow.yHeadRot = player.getYRot();
                cow.yHeadRotO = player.yRotO;
                cow.yBodyRot = player.yBodyRot;
                cow.yBodyRotO = player.yBodyRotO;
                cow.setXRot(player.getXRot());
                cow.xRotO = player.xRotO;
                cow.setOnGround(player.onGround());

                poseStack.pushPose();
                dispatcher.render(
                        cow,
                        nextCowPos.x - camPos.x,
                        nextCowPos.y - camPos.y,
                        nextCowPos.z - camPos.z,
                        player.getYRot(),
                        partialTick,
                        poseStack,
                        bufferSource,
                        dispatcher.getPackedLightCoords(cow, partialTick)
                );
                poseStack.popPose();
            }
        });
    }

    public static void toggleClientCow(UUID uuid) {
        if (CLIENT_COW_PLAYERS.contains(uuid)) {
            CLIENT_COW_PLAYERS.remove(uuid);
            DUMMY_COWS.remove(uuid);
            SMOOTH_POS.remove(uuid);
        } else {
            CLIENT_COW_PLAYERS.add(uuid);
        }
    }

    public static boolean isClientCow(UUID uuid) {
        return CLIENT_COW_PLAYERS.contains(uuid);
    }

    private static Cow getOrCreateCow(UUID uuid, Level level) {
        return DUMMY_COWS.computeIfAbsent(uuid, id -> {
            Cow cow = new Cow(EntityType.COW, level);
            cow.setNoAi(true);
            return cow;
        });
    }

    private static void onClientTick(Minecraft mc) {
        if (mc.level == null) {
            DUMMY_COWS.clear();
            SMOOTH_POS.clear();
            return;
        }

        // Avanza la animación de caminar una vez por tick (20 veces/seg) a ritmo de vaca normal
        for (UUID uuid : CLIENT_COW_PLAYERS) {
            Player player = mc.level.getPlayerByUUID(uuid);
            Cow cow = DUMMY_COWS.get(uuid);
            if (player == null || cow == null) {
                continue;
            }

            double dx = player.getX() - player.xo;
            double dz = player.getZ() - player.zo;
            boolean moving = (dx * dx + dz * dz) > 0.0004D;

            float stepSpeed = moving ? 0.35F : 0.0F;
            cow.walkAnimation.update(stepSpeed, 0.4F);
        }
    }
}