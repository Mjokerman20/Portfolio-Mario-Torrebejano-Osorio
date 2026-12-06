package marietemenu;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;

public class MODMENUMARIETE implements ModInitializer {
    public static final String MOD_ID = "modmenumariete";
    public static final Item SELECTOR_WAND = new SelectorWandItem(new Item.Properties().stacksTo(1));

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, "selector_wand"), SELECTOR_WAND);
        FreezeManager.init();
        CowDisguiseManager.init();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(
                    Commands.literal("mm_freeze")
                            .requires(source -> source.hasPermission(2))
                            .then(Commands.argument("target", StringArgumentType.word())
                                    .executes(context -> {
                                        String targetName = StringArgumentType.getString(context, "target");
                                        ServerPlayer target = context.getSource().getServer()
                                                .getPlayerList().getPlayerByName(targetName);

                                        if (target == null) {
                                            context.getSource().sendFailure(
                                                    Component.literal("No se encontró al jugador " + targetName)
                                            );
                                            return 0;
                                        }

                                        boolean frozen = FreezeManager.toggleFreeze(target);
                                        String msg = frozen
                                                ? "🧊 Has congelado a " + target.getName().getString()
                                                : "🔥 Has descongelado a " + target.getName().getString();
                                        context.getSource().sendSuccess(() -> Component.literal(msg), false);
                                        target.sendSystemMessage(
                                                Component.literal(frozen
                                                        ? "🧊 ¡Te han congelado! No puedes moverte."
                                                        : "🔥 ¡Ya puedes moverte de nuevo!")
                                        );
                                        return 1;
                                    }))
            );

            dispatcher.register(
                    Commands.literal("mm_cow")
                            .requires(source -> source.hasPermission(2))
                            .then(Commands.argument("target", StringArgumentType.word())
                                    .executes(context -> {
                                        String targetName = StringArgumentType.getString(context, "target");
                                        ServerPlayer target = context.getSource().getServer()
                                                .getPlayerList().getPlayerByName(targetName);

                                        if (target == null) {
                                            context.getSource().sendFailure(
                                                    Component.literal("No se encontró al jugador " + targetName)
                                            );
                                            return 0;
                                        }

                                        boolean isCowNow = CowDisguiseManager.toggleCow(target);
                                        String msg = isCowNow
                                                ? "🐄 ¡" + target.getName().getString() + " ahora es una vaca!"
                                                : "🧑 " + target.getName().getString() + " ha vuelto a ser jugador.";
                                        context.getSource().sendSuccess(() -> Component.literal(msg), false);
                                        target.sendSystemMessage(
                                                Component.literal(isCowNow
                                                        ? "🐄 ¡Muuu! Ahora eres una vaca."
                                                        : "🧑 Has vuelto a tu forma normal.")
                                        );
                                        return 1;
                                    }))
            );
        });
    }
}