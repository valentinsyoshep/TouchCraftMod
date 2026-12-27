package id.touchcraft;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;

public class ExitMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            List<AbstractWidget> widgets = Screens.getButtons(screen);
            List<Button> buttons = new ArrayList<>();
            for (AbstractWidget w : widgets) {
                if (w instanceof Button b) buttons.add(b);
            }
            if (buttons.isEmpty()) return;

            if (screen instanceof DisconnectedScreen) {
                // pesan kick/ban tetap tampil, tombol lain disembunyikan
                for (Button b : buttons) b.visible = false;
                replace(client, widgets, buttons.get(buttons.size() - 1), "Kembali ke Launcher");
            } else if (screen instanceof ConnectScreen) {
                replace(client, widgets, buttons.get(0), "Batal");
            } else if (screen instanceof PauseScreen) {
                String disconnect = Component.translatable("menu.disconnect").getString();
                for (Button b : buttons) {
                    if (b.getMessage().getString().equals(disconnect)) {
                        replace(client, widgets, b, "Keluar");
                    }
                }
            }
        });
    }

    private static void replace(Minecraft client, List<AbstractWidget> widgets, Button old, String label) {
        old.visible = false;
        widgets.add(Button.builder(Component.literal(label), b -> client.stop())
                .bounds(old.getX(), old.getY(), old.getWidth(), old.getHeight())
                .build());
    }
}
