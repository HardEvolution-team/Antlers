package com.electrifiedded.antlers;

import com.electrifiedded.antlers.block.BlockCorpse;
import com.electrifiedded.antlers.item.ItemJerky;
import com.electrifiedded.antlers.item.ItemTomahawk;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** AntlersModBlocks / Items / MobEffects */
public final class AntlersContent {
    public static final Block BLOODY_COW = new BlockCorpse("bloody_cow");
    public static final Block BLOODY_FOX = new BlockCorpse("bloody_fox");
    public static final Block BLOODY_PIG = new BlockCorpse("bloody_pig");
    public static final Block SHEEP_CORPSE = new BlockCorpse("sheep_corpse");
    public static final Item JERKY = new ItemJerky();
    public static final Item TOMAHAWK = new ItemTomahawk();
    /** ScarredMobEffect: harmful, hidden in inventory and HUD; drives the blood overlay */
    public static final Potion SCARRED = new Scarred();

    private AntlersContent() {}

    public static Block[] blocks() { return new Block[]{BLOODY_COW, BLOODY_FOX, BLOODY_PIG, SHEEP_CORPSE}; }

    @SubscribeEvent
    public static void blocks(RegistryEvent.Register<Block> e) { e.getRegistry().registerAll(blocks()); }

    @SubscribeEvent
    public static void items(RegistryEvent.Register<Item> e) {
        for (Block b : blocks()) e.getRegistry().register(new ItemBlock(b).setRegistryName(b.getRegistryName()));
        e.getRegistry().registerAll(JERKY, TOMAHAWK);
    }

    @SubscribeEvent
    public static void potions(RegistryEvent.Register<Potion> e) { e.getRegistry().register(SCARRED); }

    static final class Scarred extends Potion {
        Scarred() {
            super(true, -10092544);
            setRegistryName(AntlersMod.MODID, "scarred");
            setPotionName("effect.antlers.scarred");
        }

        @Override public boolean shouldRender(PotionEffect effect) { return false; }
        @Override public boolean shouldRenderHUD(PotionEffect effect) { return false; }
        @Override public boolean shouldRenderInvText(PotionEffect effect) { return false; }
        @Override public boolean hasStatusIcon() { return false; }
    }
}
