package marietemenu.client;

import marietemenu.ClientModBridge;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;

public class MODMENUMARIETEClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientCowRenderer.init();

        ClientModBridge.setOpenScreenAction(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null) {
                mc.setScreen(new PlayerSelectScreen());
            }
        });
    }
}