package com.electrifiedded.antlers.block;

import com.electrifiedded.antlers.AntlersMod;
import com.electrifiedded.antlers.client.ClientProxy;
import com.electrifiedded.archaiclib.modern.block.BlockModernFacing;
import com.electrifiedded.archaiclib.modern.world.ModernWorld;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** Bloody Cow/Fox/Pig + Sheep Corpse: carcasses left by the Wendigo; fly buzz and fly particles, drop 3 rotten flesh. */
public class BlockCorpse extends BlockModernFacing {
    public BlockCorpse(String name) {
        super(Material.CLOTH, SoundType.SLIME); // 1.19 FROGSPAWN
        setRegistryName(AntlersMod.MODID, name);
        setTranslationKey(AntlersMod.MODID + "." + name);
        setHardness(0.1f);
        setCreativeTab(CreativeTabs.DECORATIONS);
        shape(EnumFacing.NORTH, 0, 0, 0, 12, 9, 15).shape(EnumFacing.EAST, 1, 0, 0, 16, 9, 12).shape(EnumFacing.WEST, 0, 0, 4, 15, 9, 16)
                .defaultShape(4, 0, 1, 16, 9, 16).drops(Items.ROTTEN_FLESH, 3).layer(BlockRenderLayer.TRANSLUCENT);
    }

    @Override public void onBlockAdded(World w, BlockPos pos, IBlockState s) { w.scheduleUpdate(pos, this, 5); }

    /** SheepCorpseUpdateTickProcedure: every 5 ticks, 0.2*0.4 chance of a faint buzz */
    @Override
    public void updateTick(World w, BlockPos pos, IBlockState s, Random r) {
        if (r.nextFloat() < 0.08f) ModernWorld.sound(w, pos.getX(), pos.getY(), pos.getZ(), "antlers:fly_buzzing", SoundCategory.AMBIENT, 0.05f, 1f);
        w.scheduleUpdate(pos, this, 5);
    }

    /** SheepCorpseClientDisplayRandomTickProcedure: 4 flies within 1.5 blocks, one block up */
    @SideOnly(Side.CLIENT)
    @Override
    public void randomDisplayTick(IBlockState s, World w, BlockPos pos, Random r) {
        for (int i = 0; i < 4; i++)
            ClientProxy.FLIES.spawn(w, pos.getX() + (r.nextDouble() * 2 - 1) * 1.5, pos.getY() + 1 + (r.nextDouble() * 2 - 1) * 1.5,
                    pos.getZ() + (r.nextDouble() * 2 - 1) * 1.5, (r.nextDouble() * 2 - 1) * 0.001, (r.nextDouble() * 2 - 1) * 0.001, (r.nextDouble() * 2 - 1) * 0.001);
    }
}
