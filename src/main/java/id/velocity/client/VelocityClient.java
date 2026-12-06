package id.velocity.client;

import id.velocity.client.gui.ClickGuiScreen;
import id.velocity.client.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.system.MemoryStack;

import java.nio.DoubleBuffer;

public final class VelocityClient implements ClientModInitializer {
    public static final ModuleManager MODULES = new ModuleManager();
    private static boolean rightShiftWasDown;
    private static boolean leftWasDown;
    private static boolean rightWasDown;
    private static boolean mouseWasDown;
    private static boolean touchButtonWasDown;

    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("velocityclient", "client_hud"), VelocityClient::renderHud);
        ClientTickEvents.END_CLIENT_TICK.register(VelocityClient::onClientTick);
        System.out.println("[Velocity] 1.1.2 loaded: Click GUI, FPS, CPS, Coordinates, Keystrokes.");
    }

    private static void onClientTick(Minecraft client) {
        if (client.getWindow() == null) return;
        long window = client.getWindow().getWindow();
        boolean rightShift = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        if (rightShift && !rightShiftWasDown && client.screen == null) client.setScreen(new ClickGuiScreen());
        rightShiftWasDown = rightShift;

        boolean left = client.options.keyAttack.isDown();
        boolean right = client.options.keyUse.isDown();
        if (left && !leftWasDown) ClickTracker.click(0);
        if (right && !rightWasDown) ClickTracker.click(1);
        leftWasDown = left;
        rightWasDown = right;

        boolean mouseDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean touchButtonDown = false;
        if (MODULES.enabled("touch_button") && client.screen == null && mouseDown) {
            try (MemoryStack stack = MemoryStack.stackPush()) {
                DoubleBuffer x = stack.mallocDouble(1);
                DoubleBuffer y = stack.mallocDouble(1);
                GLFW.glfwGetCursorPos(window, x, y);
                double scaledX = x.get(0) * client.getWindow().getGuiScaledWidth() / client.getWindow().getWidth();
                double scaledY = y.get(0) * client.getWindow().getGuiScaledHeight() / client.getWindow().getHeight();
                int guiW = client.getWindow().getGuiScaledWidth();
                int guiH = client.getWindow().getGuiScaledHeight();
                touchButtonDown = scaledX >= guiW - 44 && scaledX <= guiW - 8 && scaledY >= guiH - 44 && scaledY <= guiH - 8;
            } catch (Throwable ignored) {
                // Touch shortcut is optional; a polling failure must never interrupt the game loop.
            }
        }
        if (touchButtonDown && mouseDown && !touchButtonWasDown && client.screen == null) client.setScreen(new ClickGuiScreen());
        touchButtonWasDown = mouseDown;
        mouseWasDown = mouseDown;
    }

    private static void renderHud(GuiGraphics graphics, DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.options.hideGui) return;
        int x = 8;
        int y = 8;
        if (MODULES.enabled("fps")) {
            graphics.drawString(client.font, "FPS: " + client.getFps(), x, y, 0xFFFFFFFF, true);
            y += 12;
        }
        if (MODULES.enabled("cps")) {
            graphics.drawString(client.font, "CPS: " + ClickTracker.cps(0) + " | " + ClickTracker.cps(1), x, y, 0xFFFFFFFF, true);
            y += 12;
        }
        if (MODULES.enabled("coordinates")) {
            graphics.drawString(client.font, String.format(java.util.Locale.ROOT, "XYZ: %.1f %.1f %.1f", client.player.getX(), client.player.getY(), client.player.getZ()), x, y, 0xFFFFFFFF, true);
            y += 12;
        }
        if (MODULES.enabled("keystrokes")) {
            int boxY = client.getWindow().getGuiScaledHeight() - 52;
            drawKey(graphics, client, "W", client.options.keyUp.isDown(), x + 22, boxY);
            drawKey(graphics, client, "A", client.options.keyLeft.isDown(), x, boxY + 22);
            drawKey(graphics, client, "S", client.options.keyDown.isDown(), x + 22, boxY + 22);
            drawKey(graphics, client, "D", client.options.keyRight.isDown(), x + 44, boxY + 22);
            drawKey(graphics, client, "LMB", client.options.keyAttack.isDown(), x, boxY + 44);
            drawKey(graphics, client, "RMB", client.options.keyUse.isDown(), x + 34, boxY + 44);
        }
        if (MODULES.enabled("touch_button")) {
            int right = client.getWindow().getGuiScaledWidth() - 10;
            int bottom = client.getWindow().getGuiScaledHeight() - 10;
            graphics.fill(right - 30, bottom - 30, right, bottom, 0xCC211B31);
            graphics.renderOutline(right - 30, bottom - 30, 30, 30, 0xFF9B70FF);
            graphics.drawString(client.font, "V", right - 19, bottom - 21, 0xFFFFFFFF, false);
        }
    }

    private static void drawKey(GuiGraphics graphics, Minecraft client, String label, boolean pressed, int x, int y) {
        int color = pressed ? 0xFF7651C9 : 0xAA242433;
        graphics.fill(x, y, x + 20, y + 18, color);
        graphics.renderOutline(x, y, 20, 18, 0xFF9B70FF);
        graphics.drawCenteredString(client.font, label, x + 10, y + 5, 0xFFFFFFFF);
    }
}
