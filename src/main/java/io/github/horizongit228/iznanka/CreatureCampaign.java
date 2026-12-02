package io.github.horizongit228.iznanka;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.*;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.text.Text;
import net.minecraft.sound.SoundCategory;
import java.util.*;

public final class CreatureCampaign extends PersistentState {
    private static final Type<CreatureCampaign> TYPE=new Type<>(CreatureCampaign::new,CreatureCampaign::read,null);
    private int stage=0,dogs=0;
    private long next=0;
    private static CreatureCampaign data(ServerWorld w){return w.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE,"iznanka_creatures_v1");}
    private static CreatureCampaign read(NbtCompound n,RegistryWrapper.WrapperLookup lookup){
        var s=new CreatureCampaign();s.stage=Math.max(0,Math.min(2,n.getInt("stage")));s.dogs=Math.max(0,Math.min(3,n.getInt("dogs")));return s;
    }
    @Override public NbtCompound writeNbt(NbtCompound n,RegistryWrapper.WrapperLookup lookup){n.putInt("stage",stage);n.putInt("dogs",dogs);return n;}
    public static void register(){ServerTickEvents.END_WORLD_TICK.register(CreatureCampaign::tick);}
    static int stage(ServerWorld w){return data(w).stage;}
    static void defeated(ServerWorld w,ServerPlayerEntity player,int kind){
        var c=data(w);
        if(kind!=c.stage)return;
        if(kind==0){c.stage=1;c.dogs=0;DimensionSeal.grant(player,"first_predator");}
        else if(kind==1){c.dogs++;if(c.dogs>=3){c.stage=2;DimensionSeal.grant(player,"pack_broken");}}
        else {DimensionSeal.grant(player,"swarm_survivor");return;}
        c.markDirty();
        if(kind==0||c.stage==2){c.next=w.getServer().getOverworld().getTime()+600;for(var p:w.getServer().getPlayerManager().getPlayerList())p.sendMessage(Text.translatable("story.iznanka.creatures_stage_"+c.stage),false);}
    }
    private static void tick(ServerWorld w){
        if(!w.getRegistryKey().equals(Iznanka.UPSIDE_DOWN)||w.getDifficulty()==Difficulty.PEACEFUL||!IznankaSettings.GAME.on("creature_campaign")||w.getTime()%100!=0)return;
        var c=data(w);long now=w.getServer().getOverworld().getTime();
        if(c.next==0){c.next=now+300;return;}
        if(now<c.next)return;
        var players=w.getPlayers().stream().filter(p->p.isAlive()&&!p.isCreative()&&!p.isSpectator()).toList();
        if(players.isEmpty())return;
        var target=players.get(w.getRandom().nextInt(players.size()));
        int stage=c.stage;
        var local=w.getEntitiesByClass(DemoEntity.class,target.getBoundingBox().expand(56),e->e.isAlive()&&e.kind()==stage);
        int cap=stage==0?1:stage==1?4:6;
        c.next=now+IznankaSettings.GAME.get("creature_interval");
        if(local.size()>=cap)return;
        int count=stage==0?1:stage==1?Math.min(3,cap-local.size()):Math.min(5,cap-local.size());
        int made=0;
        for(int i=0;i<count;i++)if(spawn(w,target,stage))made++;
        if(made>0){
            target.sendMessage(Text.translatable("story.iznanka.creatures_encounter_"+stage),true);
            w.playSound(null,target.getBlockPos(),DemoCreatures.sound(stage,0),SoundCategory.HOSTILE,0.65f,0.8f);
        }
    }
    private static boolean spawn(ServerWorld w,ServerPlayerEntity target,int kind){
        var rng=w.getRandom();
        for(int i=0;i<32;i++){
            int dx=rng.nextInt(45)-22,dz=rng.nextInt(45)-22;
            if(dx*dx+dz*dz<100||dx*dx+dz*dz>484)continue;
            BlockPos p=target.getBlockPos().add(dx,0,dz);
            if(w.getChunkManager().getWorldChunk(p.getX()>>4,p.getZ()>>4)==null)continue;
            for(int dy:kind==2?new int[]{4,3,2,5,1,0}:new int[]{0,1,-1,2,-2,3,-3,4,-4}){
                BlockPos at=p.up(dy);
                if(!w.getWorldBorder().contains(at)||!w.getBlockState(at).isAir()||!w.getFluidState(at).isEmpty())continue;
                if(kind!=2&&!w.getBlockState(at.down()).isFullCube(w,at.down()))continue;
                DemoEntity mob=DemoCreatures.type(kind).create(w);
                if(mob==null)return false;
                mob.refreshPositionAndAngles(at.getX()+0.5,at.getY(),at.getZ()+0.5,rng.nextFloat()*360,0);
                if(!w.isSpaceEmpty(mob)||!w.getOtherEntities(null,mob.getBoundingBox()).isEmpty())continue;
                mob.addCommandTag("iznanka_campaign");mob.setHealth(mob.getMaxHealth());mob.setTarget(target);
                if(w.spawnEntity(mob))return true;
            }
        }
        return false;
    }
}
