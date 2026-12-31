package dev.uncandango.alltheleaks.screen;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

final class Checkboxes {
    private Checkboxes() {
    }

    static Checkbox create(int x, int y, Component text, Component tooltip, boolean selected, BooleanConsumer onChange, Font font) {
        //? if <=1.20.1 {
        /*var checkbox = new Checkbox(x, y, 24 + font.width(text), 20, text, selected) {
            @Override
            public void onPress() {
                super.onPress();
                onChange.accept(selected());
            }
        };
        *///?} else {
        var checkbox = Checkbox.builder(text, font).pos(x, y).selected(selected)
                .onValueChange((box, value) -> onChange.accept(value)).build();
        //?}
        checkbox.setTooltip(Tooltip.create(tooltip));
        return checkbox;
    }
}
