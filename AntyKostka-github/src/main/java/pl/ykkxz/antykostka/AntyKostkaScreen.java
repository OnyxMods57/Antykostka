package pl.ykkxz.antykostka;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else if >=1.20 {
import net.minecraft.client.gui.GuiGraphics;
//?} else if >=1.16 {
/*import com.mojang.blaze3d.vertex.PoseStack;
*///?}

/** Okno AntyKostki: podglad zapisanego paska, zapis i ustawienia. */
public class AntyKostkaScreen extends Screen {
    private static final int SLOT = 18;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GRAY = 0xFFA0A0A0;
    private static final int YELLOW = 0xFFFFFF55;

    private final ItemStack[] preview = new ItemStack[ModConfig.HOTBAR];
    private int top;
    private int gridX;
    private int gridY;
    private int buttonsY;

    public AntyKostkaScreen() {
        super(Compat.tr("antykostka.title"));
    }

    @Override
    protected void init() {
        refreshPreview();
        top = Math.max(4, (height - 150) / 2);
        gridX = width / 2 - ModConfig.HOTBAR * SLOT / 2;
        gridY = top + 30;
        buttonsY = gridY + SLOT + 16;

        int left = width / 2 - 154;
        int right = width / 2 + 4;
        int w = 150;
        ModConfig config = ModConfig.get();

        addButtonCompat(button(left, buttonsY, w, Compat.tr("antykostka.gui.save"), b -> saveLayout()));
        addButtonCompat(button(right, buttonsY, w, Compat.tr("antykostka.gui.clear"), b -> clearLayout()));
        addButtonCompat(button(left, buttonsY + 24, w, delayLabel(), b -> {
            config.delayTicks = config.nextDelay();
            config.save();
            setLabel(b, delayLabel());
        }));
        addButtonCompat(button(right, buttonsY + 24, w, chatLabel(), b -> {
            config.chatMessage = !config.chatMessage;
            config.save();
            setLabel(b, chatLabel());
        }));
        addButtonCompat(button(width / 2 - w / 2, buttonsY + 48, w, Compat.tr("antykostka.gui.done"), b -> onClose()));
    }

    private static Button button(int x, int y, int w, Component text, Button.OnPress onPress) {
        //? if >=1.19.3 {
        return Button.builder(text, onPress).bounds(x, y, w, 20).build();
        //?} else if >=1.16 {
        /*return new Button(x, y, w, 20, text, onPress);
        *///?} else {
        /*return new Button(x, y, w, 20, text.getString(), onPress);
        *///?}
    }

    private void addButtonCompat(Button button) {
        //? if >=1.17 {
        addRenderableWidget(button);
        //?} else {
        /*addButton(button);
        *///?}
    }

    private static void setLabel(Button button, Component text) {
        //? if >=1.16 {
        button.setMessage(text);
        //?} else {
        /*button.setMessage(text.getString());
        *///?}
    }

    private static Component delayLabel() {
        int ticks = ModConfig.get().delayTicks;
        if (ticks == 0) return Compat.tr("antykostka.gui.delay.none");
        return Compat.tr("antykostka.gui.delay", ticks * 50);
    }

    private static Component chatLabel() {
        return Compat.tr(ModConfig.get().chatMessage ? "antykostka.gui.chat.on" : "antykostka.gui.chat.off");
    }

    private void saveLayout() {
        if (minecraft == null || minecraft.player == null) return;
        ModConfig.get().saveLayoutFrom(minecraft.player);
        refreshPreview();
        Compat.message(minecraft.player, Compat.tr("antykostka.msg.saved"), true);
    }

    private void clearLayout() {
        ModConfig.get().clearLayout();
        refreshPreview();
        if (minecraft != null && minecraft.player != null) {
            Compat.message(minecraft.player, Compat.tr("antykostka.msg.cleared"), true);
        }
    }

    private void refreshPreview() {
        ModConfig.SavedSlot[] slots = ModConfig.get().slots;
        for (int i = 0; i < ModConfig.HOTBAR; i++) {
            ModConfig.SavedSlot slot = slots[i];
            if (slot == null) {
                preview[i] = ItemStack.EMPTY;
                continue;
            }
            ItemStack stack = ItemKeys.decode(slot.stack);
            if (stack.isEmpty()) stack = new ItemStack(Compat.itemById(slot.id), Math.max(1, slot.count));
            preview[i] = stack;
        }
    }

    //? if >=26.4 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        draw(new Gfx(graphics), graphics.mouseX(), graphics.mouseY());
    }
    *///?} else if >=26.1 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        draw(new Gfx(graphics), mouseX, mouseY);
    }
    *///?} else if >=1.20 {
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        //? if <1.20.2 {
        /*renderBackground(graphics);
        *///?}
        super.render(graphics, mouseX, mouseY, partialTick);
        draw(new Gfx(graphics), mouseX, mouseY);
    }
    //?} else if >=1.16 {
    /*@Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        super.render(pose, mouseX, mouseY, partialTick);
        draw(new Gfx(pose), mouseX, mouseY);
    }
    *///?} else {
    /*@Override
    public void render(int mouseX, int mouseY, float partialTick) {
        renderBackground();
        super.render(mouseX, mouseY, partialTick);
        draw(new Gfx(this), mouseX, mouseY);
    }
    *///?}

    private void draw(Gfx g, int mouseX, int mouseY) {
        g.centered(font, title, width / 2, top + 2, WHITE);
        g.centered(font, Compat.tr("antykostka.gui.layout"), width / 2, top + 13, GRAY);

        g.fill(gridX - 6, gridY - 6, gridX + ModConfig.HOTBAR * SLOT + 6, gridY + SLOT + 6, 0xB0000000);

        int hovered = -1;
        for (int i = 0; i < ModConfig.HOTBAR; i++) {
            int x = gridX + i * SLOT;
            drawSlot(g, x, gridY, preview[i]);
            if (mouseX >= x && mouseX < x + SLOT && mouseY >= gridY && mouseY < gridY + SLOT) hovered = i;
        }

        if (!ModConfig.get().hasLayout()) {
            g.centered(font, Compat.tr("antykostka.gui.empty"), width / 2, gridY + 5, YELLOW);
        }

        Component hint = Compat.tr("antykostka.gui.hint",
                Compat.keyName(AntyKostkaClient.arrangeKey),
                Compat.keyName(AntyKostkaClient.openKey));
        g.centered(font, hint, width / 2, buttonsY + 76, GRAY);

        if (hovered >= 0 && !preview[hovered].isEmpty()) {
            tooltip(g, preview[hovered], mouseX, mouseY);
        }
    }

    private void tooltip(Gfx g, ItemStack stack, int x, int y) {
        //? if >=1.20 {
        g.itemTooltip(font, stack, x, y);
        //?} else if >=1.16 {
        /*renderTooltip(g.pose(), stack, x, y);
        *///?} else {
        /*renderTooltip(stack, x, y);
        *///?}
    }

    private void drawSlot(Gfx g, int x, int y, ItemStack stack) {
        g.fill(x, y, x + SLOT, y + SLOT, 0xFF373737);
        g.fill(x + 1, y + 1, x + SLOT, y + SLOT, 0xFFFFFFFF);
        g.fill(x + 1, y + 1, x + SLOT - 1, y + SLOT - 1, 0xFF8B8B8B);
        if (!stack.isEmpty()) g.item(font, stack, x + 1, y + 1);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
