package dev.nora.item;

import dev.nora.NoraMod;
import net.minecraft.item.Item;
import net.minecraft.item.SpyglassItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class NoraItems {
    public static final Item FIELD_RADIO = register("field_radio", new FieldRadioItem(new Item.Settings().maxCount(1)));
    public static final Item FIELD_JOURNAL = register("field_journal", new FieldJournalItem(new Item.Settings().maxCount(1)));
    public static final Item BINOCULARS = register("binoculars", new SpyglassItem(new Item.Settings().maxCount(1)));
    public static final Item FIELD_CAMERA = register("field_camera", new FieldCameraItem(new Item.Settings().maxCount(1)));
    public static final Item CAMERA_FILM = register("camera_film", new FilmItem(new Item.Settings().maxCount(16)));
    public static final Item EMF_DETECTOR = register("emf_detector", new ParanormalDetectorItem(new Item.Settings().maxCount(1)));
    public static final Item SPIRIT_RECORDER = register("spirit_recorder", new SpiritRecorderItem(new Item.Settings().maxCount(1)));
    public static final Item FREQUENCY_RECEIVER = register("frequency_receiver", new FrequencyReceiverItem(new Item.Settings().maxCount(1)));

    private NoraItems() {}
    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, new Identifier(NoraMod.MOD_ID, name), item);
    }
    public static void register() { System.out.println("[N.O.R.A.] Equipment registered."); }
}
