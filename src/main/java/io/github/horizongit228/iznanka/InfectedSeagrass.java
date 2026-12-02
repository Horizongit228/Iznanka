package io.github.horizongit228.iznanka;

import net.minecraft.block.*;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;

public final class InfectedSeagrass {
    public static Block SHORT,TALL;
    private InfectedSeagrass(){}
    public static void register(){
        SHORT=Registry.register(Registries.BLOCK,Iznanka.id("infected_seagrass"),new ShortGrass(AbstractBlock.Settings.copy(Blocks.SEAGRASS)));
        TALL=Registry.register(Registries.BLOCK,Iznanka.id("infected_tall_seagrass"),new TallGrass(AbstractBlock.Settings.copy(Blocks.TALL_SEAGRASS)));
        Iznanka.ITEMS.put("infected_seagrass",Registry.register(Registries.ITEM,Iznanka.id("infected_seagrass"),new BlockItem(SHORT,new Item.Settings())));
        Iznanka.CORRUPTION.put(Blocks.SEAGRASS,SHORT);
        Iznanka.CORRUPTION.put(Blocks.TALL_SEAGRASS,TALL);
    }
    private static final class ShortGrass extends SeagrassBlock {
        ShortGrass(Settings settings){super(settings);}
        @Override public void grow(ServerWorld world,Random random,BlockPos pos,BlockState state){
            if(!world.getBlockState(pos.up()).isOf(Blocks.WATER)||world.getFluidState(pos.up()).getLevel()!=8)return;
            world.setBlockState(pos,TALL.getDefaultState().with(Properties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.LOWER),Block.NOTIFY_LISTENERS);
            world.setBlockState(pos.up(),TALL.getDefaultState().with(Properties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER),Block.NOTIFY_ALL);
            world.updateNeighbors(pos,TALL);
        }
    }
    private static final class TallGrass extends TallSeagrassBlock {
        TallGrass(Settings settings){super(settings);}
    }
}
