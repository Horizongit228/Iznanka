package io.github.horizongit228.iznanka;
import net.minecraft.block.*;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
public final class FrozenDecoration extends Block {
    private static final ThreadLocal<Block> SOURCE=new ThreadLocal<>();
    private final Block original;
    public static FrozenDecoration create(Block source,Settings settings) {
        SOURCE.set(source);
        try { return new FrozenDecoration(source,settings); }
        finally { SOURCE.remove(); }
    }
    private FrozenDecoration(Block source,Settings settings) {
        super(settings.dynamicBounds());
        original=source;
        BlockState state=getDefaultState();
        for(Property<?> property:source.getDefaultState().getProperties())state=copy(source.getDefaultState(),state,property);
        setDefaultState(state);
    }
    @Override protected void appendProperties(StateManager.Builder<Block,BlockState> builder) {
        Block source=SOURCE.get();
        if(source!=null)for(Property<?> property:source.getStateManager().getProperties())builder.add(property);
    }
    private static <T extends Comparable<T>> BlockState copy(BlockState from,BlockState to,Property<T> p){
        return to.contains(p)&&from.contains(p)?to.with(p,from.get(p)):to;
    }
    private BlockState vanilla(BlockState state){
        BlockState result=original.getDefaultState();
        for(Property<?> property:state.getProperties())result=copy(state,result,property);
        return result;
    }
    @Override protected VoxelShape getOutlineShape(BlockState state,BlockView world,BlockPos pos,ShapeContext context){
        return original==null?super.getOutlineShape(state,world,pos,context):vanilla(state).getOutlineShape(world,pos,context);
    }
    @Override protected VoxelShape getCollisionShape(BlockState state,BlockView world,BlockPos pos,ShapeContext context){
        return original==null?super.getCollisionShape(state,world,pos,context):vanilla(state).getCollisionShape(world,pos,context);
    }
}
