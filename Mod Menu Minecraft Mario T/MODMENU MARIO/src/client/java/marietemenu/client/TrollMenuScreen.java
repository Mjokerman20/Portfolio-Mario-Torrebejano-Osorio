package marietemenu.client;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class TrollMenuScreen extends Screen {
    private static final ResourceLocation DOUBLE_CHEST_TEXTURE =
            new ResourceLocation("minecraft", "textures/gui/container/generic_54.png");

    private static final int SLOT_FREEZE = 0;
    private static final int SLOT_COW = 1;

    private final String targetPlayerName;
    private final UUID targetPlayerId;

    private int leftPos;
    private int topPos;
    private final int imageWidth = 176;
    private final int imageHeight = 133;

    public TrollMenuScreen(String targetPlayerName, UUID targetPlayerId) {
        super(Component.literal("Troleo: " + targetPlayerName));
        this.targetPlayerName = targetPlayerName;
        this.targetPlayerId = targetPlayerId;
    }

    @Override
    protected void init() {
        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        guiGraphics.blit(DOUBLE_CHEST_TEXTURE, leftPos, topPos, 0, 0, imageWidth, 125);
        guiGraphics.blit(DOUBLE_CHEST_TEXTURE, leftPos, topPos + 125, 0, 214, imageWidth, 8);

        guiGraphics.drawString(this.font, this.title, leftPos + 8, topPos + 6, 4210752, false);

        // Opción 1: Congelar jugador (casilla 0, bloque de hielo)
        drawOption(
                guiGraphics,
                SLOT_FREEZE,
                new ItemStack(Items.ICE),
                "🧊 Congelar jugador",
                "Impide que se mueva (pulsa otra vez para soltar)",
                mouseX,
                mouseY
        );

        // Opción 2: Transformar en vaca (casilla 1, carne de vaca)
        drawOption(
                guiGraphics,
                SLOT_COW,
                new ItemStack(Items.BEEF),
                "🐄 Transformar en vaca",
                "Aspecto y sonidos de vaca (pulsa otra vez para revertir)",
                mouseX,
                mouseY
        );

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            Minecraft mc = Minecraft.getInstance();
            if (isSlotClicked(SLOT_FREEZE, mouseX, mouseY)) {
                if (mc.player != null && mc.player.connection != null) {
                    mc.player.connection.sendCommand("mm_freeze " + this.targetPlayerName);
                }
                this.onClose();
                return true;
            }

            if (isSlotClicked(SLOT_COW, mouseX, mouseY)) {
                ClientCowRenderer.toggleClientCow(this.targetPlayerId);
                if (mc.player != null && mc.player.connection != null) {
                    mc.player.connection.sendCommand("mm_cow " + this.targetPlayerName);
                }
                this.onClose();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    protected void drawOption(
            GuiGraphics guiGraphics,
            int slotIndex,
            ItemStack icon,
            String titleText,
            String descriptionText,
            int mouseX,
            int mouseY
    ) {
        int col = slotIndex % 9;
        int row = slotIndex / 9;
        int slotX = leftPos + 8 + col * 18;
        int slotY = topPos + 17 + row * 18;

        guiGraphics.renderItem(icon, slotX + 1, slotY + 1);

        if (mouseX >= slotX && mouseX < slotX + 18 && mouseY >= slotY && mouseY < slotY + 18) {
            guiGraphics.fill(slotX + 1, slotY + 1, slotX + 17, slotY + 17, 0x60FFFFFF);
            guiGraphics.renderTooltip(
                    this.font,
                    Component.literal(titleText + (descriptionText.isEmpty() ? "" : " - " + descriptionText)),
                    mouseX,
                    mouseY
            );
        }
    }

    protected boolean isSlotClicked(int slotIndex, double mouseX, double mouseY) {
        int col = slotIndex % 9;
        int row = slotIndex / 9;
        int slotX = leftPos + 8 + col * 18;
        int slotY = topPos + 17 + row * 18;
        return mouseX >= slotX && mouseX < slotX + 18 && mouseY >= slotY && mouseY < slotY + 18;
    }

    public String getTargetPlayerName() {
        return targetPlayerName;
    }

    public UUID getTargetPlayerId() {
        return targetPlayerId;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}