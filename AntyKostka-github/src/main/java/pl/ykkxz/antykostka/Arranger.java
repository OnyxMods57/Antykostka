package pl.ykkxz.antykostka;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import pl.ykkxz.antykostka.core.ClickPlan;
import pl.ykkxz.antykostka.core.LayoutPlanner;

import java.util.List;

/**
 * Uklada pasek wedlug zapisu, przestawiajac przedmioty tylko miedzy slotami paska.
 * Po kazdej zamianie plan jest liczony od nowa z prawdziwego ekwipunku.
 */
public final class Arranger {
    private static final int MAX_SWAPS = 100;

    private static boolean running;
    private static int cooldown;
    private static int swaps;

    private Arranger() {
    }

    public static void start(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.gameMode == null || running) return;
        ModConfig config = ModConfig.get();
        if (!config.hasLayout()) {
            Compat.message(player, Compat.tr("antykostka.msg.no_layout",
                    Compat.keyName(AntyKostkaClient.openKey)), true);
            return;
        }
        if (!canClick(mc, true)) return;

        running = true;
        cooldown = 0;
        swaps = 0;
        if (config.delayTicks == 0) {
            while (running) step(mc);
        }
    }

    public static void tick(Minecraft mc) {
        if (!running) return;
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        step(mc);
    }

    private static void step(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.gameMode == null || !canClick(mc, false)) {
            running = false;
            return;
        }
        ModConfig config = ModConfig.get();
        List<LayoutPlanner.Swap> plan = LayoutPlanner.plan(ItemKeys.currentHotbar(player), config.targets());
        if (plan.isEmpty() || swaps >= MAX_SWAPS) {
            finish(player, config);
            return;
        }
        LayoutPlanner.Swap swap = plan.get(0);
        int containerId = player.inventoryMenu.containerId;
        for (ClickPlan.Click click : ClickPlan.forSwap(swap.a(), swap.b())) {
            Compat.swapClick(mc, containerId, click.menuSlot(), click.button());
        }
        swaps++;
        cooldown = config.delayTicks;
    }

    /** Klikac mozna tylko w zwyklym ekwipunku i z pustym kursorem. */
    private static boolean canClick(Minecraft mc, boolean tell) {
        LocalPlayer player = mc.player;
        if (player.containerMenu != player.inventoryMenu) {
            if (tell) Compat.message(player, Compat.tr("antykostka.msg.container_open"), true);
            return false;
        }
        if (!Compat.carried(player).isEmpty()) {
            if (tell) Compat.message(player, Compat.tr("antykostka.msg.cursor"), true);
            return false;
        }
        return true;
    }

    private static void finish(LocalPlayer player, ModConfig config) {
        running = false;
        if (!config.chatMessage) return;
        if (swaps == 0) {
            Compat.message(player, Compat.tr("antykostka.msg.already"), false);
        } else {
            Compat.message(player, Compat.tr("antykostka.msg.done", swaps), false);
        }
    }
}
