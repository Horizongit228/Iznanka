package io.github.horizongit228.iznanka;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.dimension.NetherPortal;
import java.util.WeakHashMap;

public final class NetherIgnitionScene {
    private static final WeakHashMap<ServerPlayerEntity,Long> LAST=new WeakHashMap<>();
    private NetherIgnitionScene(){}
    public static void register(){
        UseBlockCallback.EVENT.register((player,world,hand,hit)->{
            if(!world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN)||player.isSpectator())return ActionResult.PASS;
            var item=player.getStackInHand(hand);
            if(!item.isOf(Items.FLINT_AND_STEEL)&&!item.isOf(Items.FIRE_CHARGE))return ActionResult.PASS;
            BlockPos p=hit.getBlockPos().offset(hit.getSide());
            if(!world.getBlockState(p).isAir())return ActionResult.PASS;
            if(!frame(world,p))return ActionResult.PASS;
            if(player instanceof ServerPlayerEntity sp) scene(sp,p);
            // Do not consume the igniter or place fire; normal fires outside a portal are untouched.
            return ActionResult.SUCCESS;
        });
    }
    private static boolean obsidian(BlockState s){
        return s.isOf(Blocks.OBSIDIAN)||s.isOf(Iznanka.INFECTED_OBSIDIAN);
    }
    private static boolean frame(World w,BlockPos start){
        if(NetherPortal.getNewPortal(w,start,Direction.Axis.X).isPresent())return true;
        // The corrupted obsidian variant is also recognized, without allowing travel through it.
        for(Direction right:new Direction[]{Direction.EAST,Direction.SOUTH}){
            BlockPos bottom=start;
            for(int i=0;i<21&&w.getBlockState(bottom.down()).isAir();i++)bottom=bottom.down();
            if(!obsidian(w.getBlockState(bottom.down())))continue;
            BlockPos left=bottom;
            for(int i=0;i<21&&w.getBlockState(left.offset(right.getOpposite())).isAir();i++)left=left.offset(right.getOpposite());
            if(!obsidian(w.getBlockState(left.offset(right.getOpposite()))))continue;
            int width=0;
            while(width<22&&w.getBlockState(left.offset(right,width)).isAir())width++;
            if(width<2||width>21||!obsidian(w.getBlockState(left.offset(right,width))))continue;
            boolean floor=true;
            for(int x=0;x<width;x++)if(!obsidian(w.getBlockState(left.offset(right,x).down())))floor=false;
            if(!floor)continue;
            for(int y=0;y<=21;y++){
                boolean roof=true;
                for(int x=0;x<width;x++)if(!obsidian(w.getBlockState(left.offset(right,x).up(y))))roof=false;
                if(roof){if(y>=3)return true;break;}
                if(!obsidian(w.getBlockState(left.offset(right.getOpposite()).up(y)))||!obsidian(w.getBlockState(left.offset(right,width).up(y))))break;
                boolean empty=true;
                for(int x=0;x<width;x++)if(!w.getBlockState(left.offset(right,x).up(y)).isAir())empty=false;
                if(!empty)break;
            }
        }
        return false;
    }
    private static void scene(ServerPlayerEntity player,BlockPos portal){
        ServerWorld world=player.getServerWorld();
        long now=world.getTime();
        Long last=LAST.get(player);
        if(last!=null&&now>=last&&now-last<120)return;
        LAST.put(player,now);
        world.playSound(null,portal,SoundEvents.BLOCK_BELL_USE,SoundCategory.HOSTILE,1f,0.5f);
        world.playSound(null,portal,VecnaSounds.APPARITION,SoundCategory.HOSTILE,1f,1f);
        world.spawnParticles(ParticleTypes.CRIMSON_SPORE,portal.getX()+0.5,portal.getY()+1,portal.getZ()+0.5,65,0.8,1,0.8,0.03);
        player.sendMessage(Text.translatable("story.iznanka.no_no_no").formatted(Formatting.DARK_RED),false);
        VecnaEntity apparition=Iznanka.VECNA.create(world);
        if(apparition!=null){
            apparition.prepareApparition();
            // Try the doorway first, then free space near the player. Never overwrite blocks.
            BlockPos origin=player.getBlockPos();
            boolean spawned=false;
            for(int radius=0;radius<=3&&!spawned;radius++)for(int dx=-radius;dx<=radius&&!spawned;dx++)for(int dz=-radius;dz<=radius&&!spawned;dz++){
                if(Math.max(Math.abs(dx),Math.abs(dz))!=radius)continue;
                BlockPos p=portal.add(dx,0,dz);
                if(p.getSquaredDistance(origin)<2.25)continue;
                double x=p.getX()+0.5,z=p.getZ()+0.5;
                float yaw=(float)(Math.toDegrees(Math.atan2(player.getZ()-z,player.getX()-x))-90);
                apparition.refreshPositionAndAngles(x,p.getY(),z,yaw,0);
                if(world.isSpaceEmpty(apparition)&&world.spawnEntity(apparition)){
                    spawned=true;
                    world.spawnParticles(ParticleTypes.SMOKE,x,p.getY()+1,z,35,0.35,0.8,0.35,0.02);
                }
            }
        }
        DimensionSeal.grant(player,"sealed");
    }
}
