package io.github.horizongit228.iznanka;
import net.minecraft.block.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
public final class WitheredPlantBlock extends ShortPlantBlock {
    public WitheredPlantBlock(Settings settings) { super(settings); }
    @Override protected boolean canPlantOnTop(BlockState floor, BlockView world, BlockPos pos) {
        return floor.isOf(Iznanka.DEAD_GRASS) || floor.isOf(Iznanka.INFECTED_DIRT)
            || floor.isOf(Iznanka.WITHERED_PODZOL) || floor.isOf(Iznanka.ROOTED_FLESH_SOIL)
            || floor.isOf(Iznanka.ROTTED_COARSE_DIRT) || super.canPlantOnTop(floor,world,pos);
    }
    @Override public boolean isFertilizable(net.minecraft.world.WorldView world, BlockPos pos, BlockState state) { return false; }
}
