package dev.shorned.extras;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class ShornedsExtrasClient implements ClientModInitializer {
    private boolean openSettings;

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal("se")
                .executes(context -> {
                    openSettings = true;
                    return 1;
                }))
        );
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!openSettings) return;
            openSettings = false;
            if (client.player != null && client.level != null) {
                client.gui.setScreen(new ExtrasScreen());
            }
        });
    }
}
