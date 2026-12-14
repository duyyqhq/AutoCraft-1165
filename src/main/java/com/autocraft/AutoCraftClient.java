
package com.autocraft;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.SlotActionType;

import java.util.Random;

public class AutoCraftClient implements ClientModInitializer {

    private static final double TARGET_X = 121.940;
    private static final double TARGET_Y = 32.000;
    private static final double TARGET_Z = -316.820;

    private static final int TARGET_SLOT = 19;

    private static final long CRAFT_TIME = 15000;

    private static final Random RANDOM = new Random();

    private static Screen lastClickedScreen = null;
    private static long nextAllowedTime = 0;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> tick(client));
    }

    private void tick(MinecraftClient client) {

        if (client.player == null || client.world == null) {
            return;
        }

        double x = client.player.getX();
        double y = client.player.getY();
        double z = client.player.getZ();

        boolean correctPosition =
                Math.abs(x - TARGET_X) <= 1.0 &&
                Math.abs(y - TARGET_Y) <= 1.0 &&
                Math.abs(z - TARGET_Z) <= 1.0;

        if (!correctPosition) {
            return;
        }

        Screen screen = client.currentScreen;

        if (!(screen instanceof HandledScreen)) {
            return;
        }

        String title = screen.getTitle().getString();

        if (!title.contains("CHẾ TẠO VẬT PHẨM")) {
            return;
        }

        long now = System.currentTimeMillis();

        if (screen == lastClickedScreen || now < nextAllowedTime) {
            return;
        }

        if (client.player.currentScreenHandler.slots.size()
                <= TARGET_SLOT) {
            return;
        }

        client.interactionManager.clickSlot(
                client.player.currentScreenHandler.syncId,
                TARGET_SLOT,
                0,
                SlotActionType.PICKUP,
                client.player
        );

        lastClickedScreen = screen;

        long delay = 3000 + RANDOM.nextInt(1001);

        nextAllowedTime = now + CRAFT_TIME + delay;
    }
}
