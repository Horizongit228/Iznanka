package io.github.horizongit228.iznanka;
import net.minecraft.block.*;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.*;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Properties;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import java.util.*;

public final class CurseContent {
    public static Block CLOCK;
    public static Item CLOCK_ITEM,PLAYER;
    public static SoundEvent CHIME,WHISPER,HEARTBEAT,MELODY;
    private static SoundEvent sound(String name){var id=Iznanka.id("curse."+name);return Registry.register(Registries.SOUND_EVENT,id,SoundEvent.of(id));}
    public static void register(){
        CHIME=sound("chime");WHISPER=sound("whisper");HEARTBEAT=sound("heartbeat");MELODY=sound("melody");
        CLOCK=Registry.register(Registries.BLOCK,Iznanka.id("grandfather_clock"),new ClockBlock(AbstractBlock.Settings.create().strength(2).nonOpaque().sounds(BlockSoundGroup.WOOD)));
        CLOCK_ITEM=Registry.register(Registries.ITEM,Iznanka.id("grandfather_clock"),new TallBlockItem(CLOCK,new Item.Settings()));
        PLAYER=Registry.register(Registries.ITEM,Iznanka.id("memory_player"),new Item(new Item.Settings().maxCount(1)){
            @Override public TypedActionResult<ItemStack> use(World world,PlayerEntity user,Hand hand){
                ItemStack stack=user.getStackInHand(hand);
                if(user instanceof ServerPlayerEntity p&&!VecnaCurse.playMusic(p))return TypedActionResult.fail(stack);
                return TypedActionResult.success(stack,world.isClient);
            }
        });
        UseBlockCallback.EVENT.register((player,world,hand,hit)->{
            if(hand!=Hand.MAIN_HAND||player.isSpectator()||!world.getBlockState(hit.getBlockPos()).isOf(CLOCK))return ActionResult.PASS;
            if(player instanceof ServerPlayerEntity p)VecnaCurse.clock(p);
            return ActionResult.SUCCESS;
        });
        // Repair saved clocks when their chunks load. Lower half is the authoritative facing.
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents.CHUNK_LOAD.register((world,chunk)->{
            var sections=chunk.getSectionArray();
            for(int i=0;i<sections.length;i++){
                var section=sections[i];
                if(section.isEmpty()||!section.hasAny(st->st.isOf(CLOCK)))continue;
                for(int y=0;y<16;y++)for(int z=0;z<16;z++)for(int x=0;x<16;x++){
                    BlockState st=section.getBlockState(x,y,z);
                    if(st.isOf(CLOCK)&&st.get(Properties.DOUBLE_BLOCK_HALF)==DoubleBlockHalf.UPPER)
                        world.scheduleBlockTick(new BlockPos(chunk.getPos().getStartX()+x,world.getBottomY()+i*16+y,chunk.getPos().getStartZ()+z),CLOCK,1);
                }
            }
        });
        VecnaCurse.register();
    }
    static void placeNear(ServerWorld world,BlockPos barrel){
        if(!world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN))return;
        for(Direction d:Direction.Type.HORIZONTAL){
            BlockPos p=barrel.offset(d);
            if(!new ChunkPos(p).equals(new ChunkPos(barrel)))continue;
            if(!world.getBlockState(p).isAir()||!world.getBlockState(p.up()).isAir()||!world.getFluidState(p).isEmpty()||!world.getFluidState(p.up()).isEmpty()||!world.getOtherEntities(null,new Box(p).expand(0,0.5,0)).isEmpty())continue;
            BlockState lower=CLOCK.getDefaultState().with(Properties.HORIZONTAL_FACING,d.getOpposite()).with(Properties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.LOWER);
            if(!lower.canPlaceAt(world,p))continue;
            world.setBlockState(p,lower,Block.NOTIFY_LISTENERS);
            world.setBlockState(p.up(),lower.with(Properties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER),Block.NOTIFY_ALL);
            return;
        }
    }
    private static final class ClockBlock extends TallPlantBlock {
        ClockBlock(Settings settings){super(settings);setDefaultState(getDefaultState().with(Properties.HORIZONTAL_FACING,Direction.NORTH));}
        @Override protected void appendProperties(StateManager.Builder<Block,BlockState> builder){super.appendProperties(builder);builder.add(Properties.HORIZONTAL_FACING);}
        @Override public BlockState getPlacementState(ItemPlacementContext ctx){BlockState st=super.getPlacementState(ctx);return st==null?null:st.with(Properties.HORIZONTAL_FACING,ctx.getHorizontalPlayerFacing().getOpposite());}
        @Override public void onPlaced(World world,BlockPos pos,BlockState state,net.minecraft.entity.LivingEntity placer,ItemStack stack){
            // Do not construct the upper half from the default north-facing state.
            world.setBlockState(pos.up(),state.with(Properties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER),Block.NOTIFY_ALL);
        }
        @Override protected BlockState getStateForNeighborUpdate(BlockState state,Direction direction,BlockState neighbor,WorldAccess world,BlockPos pos,BlockPos neighborPos){
            BlockState updated=super.getStateForNeighborUpdate(state,direction,neighbor,world,pos,neighborPos);
            if(updated.isOf(this)&&state.get(Properties.DOUBLE_BLOCK_HALF)==DoubleBlockHalf.UPPER&&direction==Direction.DOWN&&neighbor.isOf(this)&&neighbor.get(Properties.DOUBLE_BLOCK_HALF)==DoubleBlockHalf.LOWER)
                return updated.with(Properties.HORIZONTAL_FACING,neighbor.get(Properties.HORIZONTAL_FACING));
            return updated;
        }
        @Override protected void scheduledTick(BlockState state,ServerWorld world,BlockPos pos,net.minecraft.util.math.random.Random random){
            if(state.get(Properties.DOUBLE_BLOCK_HALF)!=DoubleBlockHalf.UPPER)return;
            BlockState lower=world.getBlockState(pos.down());
            if(lower.isOf(this)&&lower.get(Properties.DOUBLE_BLOCK_HALF)==DoubleBlockHalf.LOWER&&state.get(Properties.HORIZONTAL_FACING)!=lower.get(Properties.HORIZONTAL_FACING))
                world.setBlockState(pos,state.with(Properties.HORIZONTAL_FACING,lower.get(Properties.HORIZONTAL_FACING)),Block.NOTIFY_ALL);
        }
        @Override public BlockState rotate(BlockState state,BlockRotation rotation){return state.with(Properties.HORIZONTAL_FACING,rotation.rotate(state.get(Properties.HORIZONTAL_FACING)));}
        @Override public BlockState mirror(BlockState state,BlockMirror mirror){return rotate(state,mirror.getRotation(state.get(Properties.HORIZONTAL_FACING)));}
        @Override protected boolean canPlantOnTop(BlockState floor,BlockView world,BlockPos pos){return floor.isSideSolidFullSquare(world,pos,Direction.UP);}
        @Override protected VoxelShape getOutlineShape(BlockState state,BlockView world,BlockPos pos,ShapeContext context){return state.get(Properties.HORIZONTAL_FACING).getAxis()==Direction.Axis.Z?Block.createCuboidShape(2,0,3,14,16,13):Block.createCuboidShape(3,0,2,13,16,14);}
    }
}
