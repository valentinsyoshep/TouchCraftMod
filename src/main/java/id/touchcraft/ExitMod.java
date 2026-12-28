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
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;

public class ExitMod implements ClientModInitializer {
    private static final String SERVER = "play.touchcraft.my.id:25620";
    private boolean joined = false;

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof ConnectScreen || screen instanceof PauseScreen) joined = true;

            // setelah batal bergabung, tampilkan pilihan sambung ulang / keluar
            if (joined && (screen instanceof TitleScreen || screen instanceof JoinMultiplayerScreen)) {
                client.execute(() -> client.setScreen(new DisconnectedScreen(new TitleScreen(),
                        Component.literal("TouchCraft"), Component.literal("Kamu belum terhubung ke server."))));
                return;
            }

            List<AbstractWidget> widgets = Screens.getButtons(screen);
            List<Button> buttons = new ArrayList<>();
            for (AbstractWidget w : widgets) {
                if (w instanceof Button b) buttons.add(b);
            }
            if (buttons.isEmpty()) return;

            if (screen instanceof DisconnectedScreen) {
                for (Button b : buttons) b.visible = false;
                Button last = buttons.get(buttons.size() - 1);
                add(widgets, last, 0, "Sambung Ulang", () -> reconnect(client));
                add(widgets, last, last.getHeight() + 4, "Kembali ke Launcher", client::stop);
            } else if (screen instanceof PauseScreen) {
                String disconnect = Component.translatable("menu.disconnect").getString();
                for (Button b : buttons) {
                    if (b.getMessage().getString().equals(disconnect)) {
                        b.visible = false;
                        add(widgets, b, 0, "Keluar", client::stop);
                    }
                }
            }
        });
    }

    private static void reconnect(Minecraft client) {
        ServerData data = new ServerData("TouchCraft", SERVER, ServerData.Type.OTHER);
        ConnectScreen.startConnecting(new TitleScreen(), client, ServerAddress.parseString(SERVER), data, false, null);
    }

    private static void add(List<AbstractWidget> widgets, Button at, int dy, String label, Runnable action) {
        widgets.add(Button.builder(Component.literal(label), b -> action.run())
                .bounds(at.getX(), at.getY() + dy, at.getWidth(), at.getHeight())
                .build());
    }
}
