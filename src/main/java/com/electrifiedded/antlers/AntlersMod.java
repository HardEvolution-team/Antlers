package com.electrifiedded.antlers;

import com.electrifiedded.antlers.entity.EntityTomahawk;
import com.electrifiedded.antlers.entity.EntityWendigo;
import com.electrifiedded.antlers.entity.EntityWendigoFlute;
import com.electrifiedded.antlers.entity.EntityWendigoMad;
import com.electrifiedded.archaiclib.legacy.sound.LegacyModSounds;
import com.electrifiedded.archaiclib.legacy.world.LegacySpawns;
import com.electrifiedded.archaiclib.modern.world.ModernFeatures;
import com.electrifiedded.archaiclib.modern.world.ModernGameRules;
import com.electrifiedded.archaiclib.modern.world.ModernStructures;
import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Antlers 1.0.0 (1.19.2 MCreator, by HP, AFL-3.0) for 1.12.2. The original's 45 classes of procedures are folded into
 * three entity classes, {@link AntlersEvents} and a few ArchaicLib helpers; assets and the cabin template are the
 * original's files (the licence allows shipping them).
 */
@Mod(modid = Reference.MOD_ID, name = Reference.MOD_NAME, version = Reference.VERSION, acceptedMinecraftVersions = "[1.12.2]",
        dependencies = "required-after:archaiclib@[2.17.64,)")
public class AntlersMod {
    public static final String MODID = Reference.MOD_ID;
    public static final Logger LOG = LogManager.getLogger(MODID);
    /** AntlersModGameRules: true = the flute Wendigo may turn hostile from the first night (else from day 2) */
    public static final ModernGameRules.Bool WENDIGO_SPAWNS = ModernGameRules.bool("wendigoSpawns", false);
    public static ModernStructures.Single CABIN;

    @Mod.Instance(MODID)
    public static AntlersMod instance;

    @SidedProxy(clientSide = "com.electrifiedded.antlers.client.ClientProxy", serverSide = "com.electrifiedded.antlers.CommonProxy")
    public static CommonProxy proxy;

    static boolean coniferous(Biome b) { return BiomeDictionary.hasType(b, BiomeDictionary.Type.CONIFEROUS); }

    @EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        LegacyModSounds.autoRegister(MODID);
        MinecraftForge.EVENT_BUS.register(AntlersContent.class);
        int id = 0;
        EntityRegistry.registerModEntity(new ResourceLocation(MODID, "wendigo"), EntityWendigo.class, MODID + ".wendigo", id++, this, 128, 3, true, 0x333333, 0x660000);
        EntityRegistry.registerModEntity(new ResourceLocation(MODID, "tomahawk"), EntityTomahawk.class, MODID + ".tomahawk", id++, this, 64, 1, true);
        EntityRegistry.registerModEntity(new ResourceLocation(MODID, "wendigo_flute"), EntityWendigoFlute.class, MODID + ".wendigo_flute", id++, this, 128, 3, true);
        EntityRegistry.registerModEntity(new ResourceLocation(MODID, "wendigomad"), EntityWendigoMad.class, MODID + ".wendigomad", id++, this, 128, 3, true);

        // forge/biome_modifier dead*: placed_feature rarity 1/17, in_square, OCEAN_FLOOR, simple_block facing north, #is_coniferous
        for (Block corpse : new Block[]{AntlersContent.BLOODY_COW, AntlersContent.BLOODY_FOX, AntlersContent.BLOODY_PIG, AntlersContent.SHEEP_CORPSE})
            ModernFeatures.simpleBlock((w, r) -> corpse.getDefaultState().withProperty(BlockHorizontal.FACING, EnumFacing.NORTH))
                    .rarity(17).oceanFloor().biomes(AntlersMod::coniferous).register();
        // worldgen/structure cabin: jigsaw single piece cabinfirst, random_spread 9/6, beard_thin, #is_coniferous,
        // block_ignore structure_block / powder_snow / snow_block
        CABIN = ModernStructures.single(MODID, MODID, "cabinfirst").spread(9, 6, 257191272).biomes(AntlersMod::coniferous)
                .ignore("structure_block", "powder_snow", "snow_block").beardBox().register();

        MinecraftForge.EVENT_BUS.register(new AntlersEvents());
        proxy.preInit();
    }

    @EventHandler
    public void init(FMLInitializationEvent e) {
        // wendigo_biome_modifier: forge:any biome, weight 20, 1-1 (the spawn rule itself is in AntlersEvents.checkSpawn)
        // WendigoNaturalEntitySpawningConditionProcedure replaces the monster light rule: one Wendigo per 500 blocks
        // (neither form around), overworld, not on stone. Day spawns turn into the fleeing form at once.
        com.electrifiedded.archaiclib.modern.entity.ModernSpawns.rule(EntityWendigo.class, (w, p, en) -> w.provider.getDimension() == 0
                && com.electrifiedded.archaiclib.modern.entity.ModernSpawns.unique(w, p, 1000, EntityWendigo.class, EntityWendigoMad.class)
                && !com.electrifiedded.archaiclib.modern.tags.ModernBlockTags.is(w.getBlockState(p.down()), "forge:stone"));
        LegacySpawns.add(EntityWendigo.class, 20, 1, 1, EnumCreatureType.MONSTER, LegacySpawns.biomes(LegacySpawns::isOverworld));
        // jerkeyrecipefurnace / smooker / fire: rotten flesh -> jerky (1 xp)
        GameRegistry.addSmelting(Items.ROTTEN_FLESH, new ItemStack(AntlersContent.JERKY), 1f);
        proxy.init();
    }

    @EventHandler
    public void serverStarting(FMLServerStartingEvent e) {
        e.registerServerCommand(new CommandAntlers());
    }
}
