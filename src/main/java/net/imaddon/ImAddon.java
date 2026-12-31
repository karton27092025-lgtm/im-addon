package net.imaddon;

import immersive_melodies.Items;
import immersive_melodies.client.animation.animators.*;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

@Mod(ImAddon.ID)
public final class ImAddon {
    public static final String ID = "im_addon";
    private static final Map<String, Supplier<Item>> INSTRUMENTS = new HashMap<>();

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);

    public static final DeferredBlock<Block> AMPLIFIER = BLOCKS.register("amplifier", () -> new AmplifierBlock(
            BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<Block> DRUM_KIT = BLOCKS.register("drum_kit", () -> new DrumKitBlock(
            BlockBehaviour.Properties.of().strength(1.5f).sound(SoundType.WOOD).noOcclusion()));
    public static final DeferredItem<BlockItem> AMPLIFIER_ITEM = ITEMS.registerSimpleBlockItem(AMPLIFIER);
    public static final DeferredItem<BlockItem> DRUM_KIT_ITEM = ITEMS.registerSimpleBlockItem(DRUM_KIT);

    public ImAddon(IEventBus bus) {
        add("acoustic_guitar", new LuteAnimator(), 300, 0f, 0f, 0.5f);
        add("electric_guitar", new ElectricGuitarAnimator(), 500, 0f, 0f, 0.6f);
        add("xylophone", new MalletAnimator(), 200, 0f, 0.25f, 0.6f);
        add("drums", new DrumAnimator(), 300, 0f, 0.25f, 0.6f);
        add("bass_guitar", new LuteAnimator(), 400, 0f, 0.1f, 0.6f);
        add("violin", new VielleAnimator(), 150, 0f, 0.1f, 0.6f);
        add("saxophone", new TrumpetAnimator(), 150, 0f, 0.1f, 0.6f);
        add("harp", new LuteAnimator(), 600, 0f, 0.1f, 0.6f);
        add("accordion", new AccordionAnimator(), 100, 0f, 0.1f, 0.6f);
        bus.addListener(AmplifierRangePayload::register);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        bus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey().location().toString().equals("immersive_melodies:immersive_melodies")) {
                event.accept(AMPLIFIER_ITEM.get());
                event.accept(DRUM_KIT_ITEM.get());
            }
        });
    }

    private static void add(String name, Animator animator, long sustain, float x, float y, float z) {
        INSTRUMENTS.put(name, Items.register(ID, name, animator, sustain, new Vector3f(x, y, z)));
    }

    public static String idOf(Object item) {
        for (Map.Entry<String, Supplier<Item>> entry : INSTRUMENTS.entrySet()) {
            if (entry.getValue().get() == item) return entry.getKey();
        }
        return null;
    }
}
