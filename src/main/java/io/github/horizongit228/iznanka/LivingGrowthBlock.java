package io.github.horizongit228.iznanka;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.WorldAccess;
import net.minecraft.block.Blocks;

public final class LivingGrowthBlock extends Block {
    public static final DirectionProperty FACING = Properties.FACING;
    private final int depth;
    private final boolean spores;
    public LivingGrowthBlock(Settings settings,int depth,boolean spores) {
        super(settings);
        this.depth=depth; this.spores=spores;
        setDefaultState(getDefaultState().with(FACING,Direction.UP));
    }
    @Override protected void appendProperties(StateManager.Builder<Block,BlockState> builder) { builder.add(FACING); }
    @Override public BlockState getPlacementState(ItemPlacementContext ctx) {
        BlockState state=getDefaultState().with(FACING,ctx.getSide());
        return state.canPlaceAt(ctx.getWorld(),ctx.getBlockPos())?state:null;
    }
    @Override protected boolean canPlaceAt(BlockState state,WorldView world,BlockPos pos) {
        Direction out=state.get(FACING);
        BlockPos support=pos.offset(out.getOpposite());
        return world.getBlockState(support).isSideSolidFullSquare(world,support,out);
    }
    @Override protected BlockState getStateForNeighborUpdate(BlockState state,Direction direction,BlockState neighbor,WorldAccess world,BlockPos pos,BlockPos neighborPos) {
        if(direction==state.get(FACING).getOpposite() && !state.canPlaceAt(world,pos)) return Blocks.AIR.getDefaultState();
        return super.getStateForNeighborUpdate(state,direction,neighbor,world,pos,neighborPos);
    }
    @Override protected VoxelShape getOutlineShape(BlockState state,BlockView world,BlockPos pos,ShapeContext context) {
        int d=Math.max(2,depth);
        return switch(state.get(FACING)) {
            case UP -> createCuboidShape(0,0,0,16,d,16);
            case DOWN -> createCuboidShape(0,16-d,0,16,16,16);
            case NORTH -> createCuboidShape(0,0,16-d,16,16,16);
            case SOUTH -> createCuboidShape(0,0,0,16,16,d);
            case WEST -> createCuboidShape(16-d,0,0,16,16,16);
            case EAST -> createCuboidShape(0,0,0,d,16,16);
        };
    }
    @Override public void randomDisplayTick(BlockState state,World world,BlockPos pos,Random random) {
        if(spores&&random.nextInt(5)==0) {
            world.addParticle(ParticleTypes.CRIMSON_SPORE,pos.getX()+random.nextDouble(),pos.getY()+random.nextDouble(),pos.getZ()+random.nextDouble(),0,0.015,0);
        }
    }
}
