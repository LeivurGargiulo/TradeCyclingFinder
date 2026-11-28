package dev.leivur.traderollfinder.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.Comparator;

/**
 * Plain scrollable list of every enchantment in the registry, click a row
 * to select it as the reroll target (actual level/price are chosen with
 * the fields underneath the list in {@link EnchantRerollScreen}).
 */
public class EnchantmentSelectList extends AbstractSelectionList<EnchantmentSelectList.Entry> {

    public EnchantmentSelectList(Minecraft client, Registry<Enchantment> registry, int x, int y, int width, int height, int itemHeight, Holder<Enchantment> preSelected) {
        super(client, width, height, y, itemHeight);
        setX(x);

        Entry toSelect = null;
        var sorted = registry.stream()
                .sorted(Comparator.comparing(e -> e.description().getString(), String.CASE_INSENSITIVE_ORDER))
                .toList();
        for (Enchantment enchantment : sorted) {
            Holder<Enchantment> holder = registry.wrapAsHolder(enchantment);
            Entry entry = new Entry(holder);
            addEntry(entry);
            if (preSelected != null && holder.value() == preSelected.value()) {
                toSelect = entry;
            }
        }
        if (toSelect != null) {
            setSelected(toSelect);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput builder) {
    }

    public class Entry extends AbstractSelectionList.Entry<Entry> {

        public final Holder<Enchantment> enchantment;

        public Entry(Holder<Enchantment> enchantment) {
            this.enchantment = enchantment;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor context, int mouseX, int mouseY, boolean hovered, float deltaTicks) {
            boolean selected = EnchantmentSelectList.this.getSelected() == this;
            int x = this.getX();
            int y = this.getY();
            int width = this.getWidth();
            int height = this.getHeight();

            if (selected) {
                context.fill(x, y, x + width, y + height, 0x803377FF);
            } else if (hovered) {
                context.fill(x, y, x + width, y + height, 0x40FFFFFF);
            }

            context.text(Minecraft.getInstance().font, enchantment.value().description(), x + 4, y + (height - 8) / 2,
                    selected ? 0xFFFFFF55 : 0xFFFFFFFF);
        }

        @Override
        public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent click, boolean doubled) {
            EnchantmentSelectList.this.setSelected(this);
            return true;
        }
    }
}
