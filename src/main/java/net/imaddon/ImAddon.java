package net.imaddon;

import immersive_melodies.Items;
import immersive_melodies.client.animation.animators.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.joml.Vector3f;

@Mod("im_addon")
public final class ImAddon {
    private static final String ID = "im_addon";
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    private static final DeferredRegister.Items BLOCK_ITEMS = DeferredRegister.createItems(ID);

    public static final DeferredBlock<AmplifierBlock> AMPLIFIER = BLOCKS.register("amplifier",
            () -> new AmplifierBlock(BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD)));
    public static final DeferredBlock<DrumKitBlock> DRUM_KIT = BLOCKS.register("drum_kit",
            () -> new DrumKitBlock(BlockBehaviour.Properties.of().strength(1.5f).sound(SoundType.WOOD).noOcclusion()));
    public static final DeferredItem<BlockItem> AMPLIFIER_ITEM = BLOCK_ITEMS.registerSimpleBlockItem(AMPLIFIER);
    public static final DeferredItem<BlockItem> DRUM_KIT_ITEM = BLOCK_ITEMS.registerSimpleBlockItem(DRUM_KIT);

    private static final java.util.Map<String, java.util.function.Supplier<net.minecraft.world.item.Item>> INSTRUMENTS = new java.util.HashMap<>();

    public static String idOf(Object item) {
        for (var entry : INSTRUMENTS.entrySet()) {
            if (entry.getValue().get() == item) return entry.getKey();
        }
        return null;
    }

    public ImAddon(IEventBus bus) {
        BLOCKS.register(bus);
        BLOCK_ITEMS.register(bus);
        bus.addListener(this::addToTab);

        INSTRUMENTS.put("acoustic_guitar", Items.register(ID, "acoustic_guitar", new LuteAnimator(), 300, new Vector3f(0.0f, 0.0f, 0.5f)));
        INSTRUMENTS.put("electric_guitar", Items.register(ID, "electric_guitar", new ElectricGuitarAnimator(), 500, new Vector3f(0.0f, 0.0f, 0.6f)));
        INSTRUMENTS.put("xylophone", Items.register(ID, "xylophone", new MalletAnimator(), 200, new Vector3f(0.0f, 0.25f, 0.6f)));
        INSTRUMENTS.put("drums", Items.register(ID, "drums", new DrumAnimator(), 300, new Vector3f(0.0f, 0.25f, 0.6f)));
        INSTRUMENTS.put("bass_guitar", Items.register(ID, "bass_guitar", new LuteAnimator(), 400, new Vector3f(0.0f, 0.1f, 0.6f)));
        INSTRUMENTS.put("violin", Items.register(ID, "violin", new VielleAnimator(), 150, new Vector3f(0.0f, 0.1f, 0.6f)));
        INSTRUMENTS.put("saxophone", Items.register(ID, "saxophone", new TrumpetAnimator(), 150, new Vector3f(0.0f, 0.1f, 0.6f)));
        INSTRUMENTS.put("harp", Items.register(ID, "harp", new LuteAnimator(), 600, new Vector3f(0.0f, 0.1f, 0.6f)));
        INSTRUMENTS.put("accordion", Items.register(ID, "accordion", new AccordionAnimator(), 100, new Vector3f(0.0f, 0.1f, 0.6f)));
    }

    private void addToTab(BuildCreativeModeTabContentsEvent event) {
        var tab = ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                ResourceLocation.fromNamespaceAndPath("immersive_melodies", "immersive_melodies"));
        if (event.getTabKey().equals(tab)) {
            event.accept(AMPLIFIER_ITEM.get());
            event.accept(DRUM_KIT_ITEM.get());
        }
    }
}
