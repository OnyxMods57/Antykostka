package pl.ykkxz.antykostka;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
//? if >=1.17 {
import com.mojang.blaze3d.platform.InputConstants;
//?} else {
/*import org.lwjgl.glfw.GLFW;
*///?}

public final class AntyKostkaClient implements ClientModInitializer {
    public static KeyMapping openKey;
    public static KeyMapping arrangeKey;

    @Override
    public void onInitializeClient() {
        // Kody klawiszy biore z gry, bo od 26.3 maja inne wartosci.
        //? if >=1.17 {
        openKey = Compat.registerKey("key.antykostka.open", InputConstants.KEY_K);
        arrangeKey = Compat.registerKey("key.antykostka.arrange", InputConstants.KEY_R);
        //?} else {
        /*openKey = Compat.registerKey("key.antykostka.open", GLFW.GLFW_KEY_K);
        arrangeKey = Compat.registerKey("key.antykostka.arrange", GLFW.GLFW_KEY_R);
        *///?}

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openKey.consumeClick()) {
                Compat.openScreen(mc, new AntyKostkaScreen());
            }
            while (arrangeKey.consumeClick()) {
                Arranger.start(mc);
            }
            Arranger.tick(mc);
        });
    }
}
