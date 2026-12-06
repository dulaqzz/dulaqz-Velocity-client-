package id.velocity.client.gui;

import id.velocity.client.VelocityClient;
import id.velocity.client.module.Module;
import id.velocity.client.module.ModuleCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public final class ClickGuiScreen extends Screen {
    private static final int PURPLE = 0xFF9B70FF;
    private static final int PANEL = 0xF0181822;
    private static final int PANEL_LIGHT = 0xFF242433;
    private static final int TEXT = 0xFFF2F0FA;
    private static final int MUTED = 0xFFAAA6B8;

    private ModuleCategory selected = ModuleCategory.HUD;
    private int scroll;
    private int panelX, panelY, panelW, panelH, sideW;
    private int listTop, listBottom;

    public ClickGuiScreen() {
        super(Component.literal("Velocity Client"));
    }

    @Override
    protected void init() {
        panelW = Math.min(520, Math.max(280, width - 24));
        panelH = Math.min(340, Math.max(220, height - 24));
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
        sideW = Math.min(112, panelW / 3);
        listTop = panelY + 64;
        listBottom = panelY + panelH - 16;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0x9907070D);
        graphics.fill(panelX, panelY, panelX + panelW, panelY + panelH, PANEL);
        graphics.renderOutline(panelX, panelY, panelW, panelH, 0xFF393448);
        graphics.fill(panelX, panelY, panelX + 3, panelY + panelH, PURPLE);

        graphics.drawString(font, "VELOCITY", panelX + 16, panelY + 14, TEXT, false);
        graphics.drawString(font, "CLIENT  1.1.2", panelX + 16, panelY + 29, MUTED, false);
        graphics.drawString(font, "Right Shift  •  ESC to close",
                panelX + panelW - 164, panelY + 18, MUTED, false);

        graphics.fill(panelX + sideW, panelY + 50,
                panelX + sideW + 1, panelY + panelH - 12, 0x553D394B);

        int categoryY = panelY + 68;
        for (ModuleCategory category : ModuleCategory.values()) {
            boolean active = selected == category;
            int y = categoryY + category.ordinal() * 34;

            if (active) {
                graphics.fill(panelX + 10, y - 7,
                        panelX + sideW - 10, y + 20, 0x553F2C63);
            }

            graphics.drawString(font, category.displayName(),
                    panelX + 18, y, active ? PURPLE : MUTED, false);
        }

        List<Module> modules = VelocityClient.MODULES.byCategory(selected);

        graphics.drawString(font, selected.displayName() + " Modules",
                panelX + sideW + 16, panelY + 54, TEXT, false);

        graphics.enableScissor(panelX + sideW + 8, listTop,
                panelX + panelW - 10, listBottom);

        int rowY = listTop + 8 - scroll;

        for (Module module : modules) {
            int rowX = panelX + sideW + 12;
            int rowW = panelW - sideW - 28;

            graphics.fill(rowX, rowY, rowX + rowW, rowY + 38, PANEL_LIGHT);
            graphics.drawString(font, module.name(), rowX + 10, rowY + 7, TEXT, false);
            graphics.drawString(font, module.description(), rowX + 10, rowY + 21, MUTED, false);

            int toggleX = rowX + rowW - 43;
            int toggleColor = module.isEnabled() ? 0xFF7651C9 : 0xFF55515F;

            graphics.fill(toggleX, rowY + 12, toggleX + 32, rowY + 26, toggleColor);

            int knobX = module.isEnabled() ? toggleX + 19 : toggleX + 3;
            graphics.fill(knobX, rowY + 14, knobX + 10, rowY + 24, 0xFFFFFFFF);

            rowY += 46;
        }

        graphics.disableScissor();

        if (modules.isEmpty()) {
            graphics.drawString(font, "No modules in this category yet.",
                    panelX + sideW + 16, listTop + 12, MUTED, false);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        double mouseX = event.x();
        double mouseY = event.y();

        if (event.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return super.mouseClicked(event, doubled);
        }

        int categoryY = panelY + 68;

        for (ModuleCategory category : ModuleCategory.values()) {
            int y = categoryY + category.ordinal() * 34;

            if (mouseX >= panelX + 8 && mouseX <= panelX + sideW - 8
                    && mouseY >= y - 9 && mouseY <= y + 22) {
                selected = category;
                scroll = 0;
                return true;
            }
        }

        List<Module> modules = VelocityClient.MODULES.byCategory(selected);
        int rowY = listTop + 8 - scroll;

        for (Module module : modules) {
            if (mouseX >= panelX + sideW + 10
                    && mouseX <= panelX + panelW - 10
                    && mouseY >= rowY && mouseY <= rowY + 38) {
                module.toggle();
                VelocityClient.MODULES.save();
                return true;
            }

            rowY += 46;
        }

        if (mouseX < panelX || mouseX > panelX + panelW
                || mouseY < panelY || mouseY > panelY + panelH) {
            onClose();
        }

        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY,
                                 double horizontalAmount, double verticalAmount) {
        int count = VelocityClient.MODULES.byCategory(selected).size();
        int maxScroll = Math.max(0,
                count * 46 - (listBottom - listTop - 8));

        scroll = Math.max(0,
                Math.min(maxScroll, scroll - (int) (verticalAmount * 28)));

        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ESCAPE
                || event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            onClose();
            return true;
        }

        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        if (minecraft != null) {
            minecraft.setScreen(null);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
