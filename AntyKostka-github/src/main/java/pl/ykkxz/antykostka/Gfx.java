package pl.ykkxz.antykostka;

import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else if >=1.20 {
import net.minecraft.client.gui.GuiGraphics;
//?} else if >=1.16 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
*///?} else {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
*///?}

/** Rysowanie w oknie, niezalezne od wersji gry. Kolory zawsze w formacie ARGB. */
public final class Gfx {
    //? if >=26.1 {
    /*private final GuiGraphicsExtractor g;

    public Gfx(GuiGraphicsExtractor g) {
        this.g = g;
    }
    *///?} else if >=1.20 {
    private final GuiGraphics g;

    public Gfx(GuiGraphics g) {
        this.g = g;
    }
    //?} else if >=1.16 {
    /*private final PoseStack pose;

    public Gfx(PoseStack pose) {
        this.pose = pose;
    }

    public PoseStack pose() {
        return pose;
    }
    *///?} else {
    /*private final GuiComponent owner;

    public Gfx(GuiComponent owner) {
        this.owner = owner;
    }
    *///?}

    public void fill(int x1, int y1, int x2, int y2, int color) {
        //? if >=1.20 {
        g.fill(x1, y1, x2, y2, color);
        //?} else if >=1.16 {
        /*GuiComponent.fill(pose, x1, y1, x2, y2, color);
        *///?} else {
        /*GuiComponent.fill(x1, y1, x2, y2, color);
        *///?}
    }

    public void centered(Font font, Component text, int centerX, int y, int color) {
        //? if >=26.1 {
        /*g.centeredText(font, text, centerX, y, color);
        *///?} else if >=1.20 {
        g.drawCenteredString(font, text, centerX, y, color);
        //?} else if >=1.16 {
        /*GuiComponent.drawCenteredString(pose, font, text, centerX, y, color);
        *///?} else {
        /*owner.drawCenteredString(font, text.getString(), centerX, y, color);
        *///?}
    }

    public void item(Font font, ItemStack stack, int x, int y) {
        //? if >=26.1 {
        /*g.item(stack, x, y);
        g.itemDecorations(font, stack, x, y);
        *///?} else if >=1.20 {
        g.renderItem(stack, x, y);
        g.renderItemDecorations(font, stack, x, y);
        //?} else if >=1.19.4 {
        /*Minecraft.getInstance().getItemRenderer().renderAndDecorateItem(pose, stack, x, y);
        Minecraft.getInstance().getItemRenderer().renderGuiItemDecorations(pose, font, stack, x, y);
        *///?} else {
        /*Minecraft.getInstance().getItemRenderer().renderAndDecorateItem(stack, x, y);
        Minecraft.getInstance().getItemRenderer().renderGuiItemDecorations(font, stack, x, y);
        *///?}
    }

    /** Dymek z opisem przedmiotu. Przed 1.20 rysuje go samo okno. */
    public void itemTooltip(Font font, ItemStack stack, int x, int y) {
        //? if >=1.21.6 {
        /*g.setTooltipForNextFrame(font, stack, x, y);
        *///?} else if >=1.20 {
        g.renderTooltip(font, stack, x, y);
        //?} else {
        /*throw new UnsupportedOperationException();
        *///?}
    }
}
