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
        @Override protected boolean canPlantOnTop(BlockState floor,BlockView world,BlockPos pos){return floor.isSideSolidFullSquare(world,pos,Direction.UP);}
        @Override protected VoxelShape getOutlineShape(BlockState state,BlockView world,BlockPos pos,ShapeContext context){return state.get(Properties.HORIZONTAL_FACING).getAxis()==Direction.Axis.Z?Block.createCuboidShape(2,0,3,14,16,13):Block.createCuboidShape(3,0,2,13,16,14);}
    }
}
