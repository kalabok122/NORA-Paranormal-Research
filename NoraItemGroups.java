package dev.nora.item;

import dev.nora.NoraMod;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class NoraItemGroups {
    public static final ItemGroup NORA_GROUP = Registry.register(
        Registries.ITEM_GROUP,
        new Identifier(NoraMod.MOD_ID, "equipment"),
        FabricItemGroup.builder()
            .displayName(Text.literal("N.O.R.A. — Снаряжение"))
            .icon(() -> new ItemStack(NoraItems.FIELD_RADIO))
            .entries((context, entries) -> {
                entries.add(NoraItems.FIELD_RADIO);
                entries.add(NoraItems.FIELD_JOURNAL);
                entries.add(NoraItems.BINOCULARS);
                entries.add(NoraItems.FIELD_CAMERA);
                entries.add(NoraItems.EMF_DETECTOR);
                entries.add(NoraItems.SPIRIT_RECORDER);
                entries.add(NoraItems.FREQUENCY_RECEIVER);
            }).build()
    );

    private NoraItemGroups() {}
    public static void register() {
        System.out.println("[N.O.R.A.] Вкладка снаряжения создана.");
    }
}
