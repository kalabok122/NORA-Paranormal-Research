package dev.nora.item;

import dev.nora.NoraMod;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class NoraItems {
    public static final Item FIELD_RADIO = register(
        "field_radio",
        new FieldRadioItem(new Item.Settings().maxCount(1))
    );

    private NoraItems() {}

    private static Item register(String name, Item item) {
        return Registry.register(
            Registries.ITEM,
            new Identifier(NoraMod.MOD_ID, name),
            item
        );
    }

    public static void register() {
        NoraMod.LOGGER.info("Registering N.O.R.A. equipment.");
    }
}
