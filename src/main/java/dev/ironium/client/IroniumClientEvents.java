package dev.ironium.client;

import dev.ironium.Ironium;
import dev.ironium.client.gui.IroniumScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Adds an entry point to Ironium from Minecraft's Options screen. */
@Mod.EventBusSubscriber(modid = Ironium.MOD_ID, value = Dist.CLIENT)
public final class IroniumClientEvents {
    private IroniumClientEvents() {}

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof OptionsScreen optionsScreen)) {
            return;
        }

        int x = optionsScreen.width - 104;
        int y = 8;
        Button ironiumButton = Button.builder(Component.literal("Ironium"), button ->
                Minecraft.getInstance().gui.setScreen(new IroniumScreen(optionsScreen)))
            .bounds(x, y, 96, 20)
            .build();

        event.addListener(ironiumButton);
    }
}
