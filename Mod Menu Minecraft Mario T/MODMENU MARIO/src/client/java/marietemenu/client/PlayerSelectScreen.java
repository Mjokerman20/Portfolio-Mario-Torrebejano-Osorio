package marietemenu.client;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class PlayerSelectScreen extends Screen {
    private static final ResourceLocation CHEST_GUI_TEXTURE =
            new ResourceLocation("minecraft", "textures/gui/container/generic_54.png");

    private final List<PlayerInfo> onlinePlayers = new ArrayList<>();
    private int leftPos;
    private int topPos;
    private final int imageWidth = 176;
    private final int imageHeight = 166;

    public PlayerSelectScreen() {
        super(Component.literal("Elegir jugador"));
    }

    @Override
    protected void init() {
        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;
        this.onlinePlayers.clear();

        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection != null) {
            Collection<PlayerInfo> players = connection.getOnlinePlayers();
            this.onlinePlayers.addAll(players);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        guiGraphics.blit(CHEST_GUI_TEXTURE, leftPos, topPos, 0, 0, imageWidth, 71);
        guiGraphics.blit(CHEST_GUI_TEXTURE, leftPos, topPos + 71, 0, 126, imageWidth, 96);

        guiGraphics.drawString(this.font, this.title, leftPos + 8, topPos + 6, 4210752, false);

        int maxSlots = Math.min(this.onlinePlayers.size(), 27);
        PlayerInfo hoveredPlayer = null;

        for (int i = 0; i < maxSlots; i++) {
            int col = i % 9;
            int row = i / 9;
            int slotX = leftPos + 8 + col * 18;
            int slotY = topPos + 17 + row * 18;

            PlayerInfo info = this.onlinePlayers.get(i);
            ResourceLocation skin = info.getSkinLocation();

            PlayerFaceRenderer.draw(guiGraphics, skin, slotX + 1, slotY + 1, 16);

            if (mouseX >= slotX && mouseX < slotX + 18 && mouseY >= slotY && mouseY < slotY + 18) {
                guiGraphics.fill(slotX + 1, slotY + 1, slotX + 17, slotY + 17, 0x60FFFFFF);
                hoveredPlayer = info;
            }
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);

        if (hoveredPlayer != null) {
            guiGraphics.renderTooltip(
                    this.font,
                    Component.literal(hoveredPlayer.getProfile().getName()),
                    mouseX,
                    mouseY
            );
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int maxSlots = Math.min(this.onlinePlayers.size(), 27);
            for (int i = 0; i < maxSlots; i++) {
                int col = i % 9;
                int row = i / 9;
                int slotX = leftPos + 8 + col * 18;
                int slotY = topPos + 17 + row * 18;

                if (mouseX >= slotX && mouseX < slotX + 18 && mouseY >= slotY && mouseY < slotY + 18) {
                    PlayerInfo selected = this.onlinePlayers.get(i);
                    String name = selected.getProfile().getName();
                    UUID uuid = selected.getProfile().getId();
                    Minecraft.getInstance().setScreen(new TrollMenuScreen(name, uuid));
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}