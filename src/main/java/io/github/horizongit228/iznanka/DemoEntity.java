package io.github.horizongit228.iznanka;

import net.minecraft.entity.*;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.data.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.effect.*;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundCategory;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import java.util.*;

/** Server-authoritative windup, strike and recovery. No block destruction or forced chunk loads. */
public final class DemoEntity extends HostileEntity {
    private static final TrackedData<Integer> ACTION=DataTracker.registerData(DemoEntity.class,TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> TIMER=DataTracker.registerData(DemoEntity.class,TrackedDataHandlerRegistry.INTEGER);
    private int cooldown=30;
    private int lost=0;
    private Vec3d launch=Vec3d.ZERO;
    public DemoEntity(EntityType<? extends HostileEntity> type,World world){super(type,world);setNoGravity(kind()==2);experiencePoints=kind()==0?30:kind()==1?10:5;}
    public int kind(){return getType()==DemoCreatures.DEMOGORGON?0:getType()==DemoCreatures.DEMODOG?1:2;}
    public int action(){return getDataTracker().get(ACTION);}
    public int timer(){return getDataTracker().get(TIMER);}
    private void state(int mode,int ticks){getDataTracker().set(ACTION,mode);getDataTracker().set(TIMER,ticks);}
    @Override protected void initDataTracker(DataTracker.Builder b){super.initDataTracker(b);b.add(ACTION,0);b.add(TIMER,0);}
    @Override protected void initGoals(){
        goalSelector.add(0,new SwimGoal(this));
        goalSelector.add(7,new LookAroundGoal(this));
    }
    public static DefaultAttributeContainer.Builder attributes(double hp,double damage,double speed,double resist){
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH,hp).add(EntityAttributes.GENERIC_ATTACK_DAMAGE,damage).add(EntityAttributes.GENERIC_MOVEMENT_SPEED,speed).add(EntityAttributes.GENERIC_FOLLOW_RANGE,40).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE,resist);
    }
    @Override protected SoundEvent getAmbientSound(){return DemoCreatures.sound(kind(),0);}
    @Override protected SoundEvent getHurtSound(DamageSource source){return DemoCreatures.sound(kind(),1);}
    @Override protected SoundEvent getDeathSound(){return DemoCreatures.sound(kind(),2);}
    @Override public boolean damage(DamageSource source,float amount){return super.damage(source,source.isIn(DamageTypeTags.IS_FIRE)?amount*1.65f:amount);}
    @Override public boolean handleFallDamage(float distance,float multiplier,DamageSource source){return kind()!=2&&super.handleFallDamage(distance,multiplier,source);}
    @Override public void onDeath(DamageSource source){
        if(getWorld() instanceof ServerWorld world&&source.getAttacker() instanceof ServerPlayerEntity player&&getCommandTags().contains("iznanka_campaign")&&!getCommandTags().contains("iznanka_counted")){
            addCommandTag("iznanka_counted");CreatureCampaign.defeated(world,player,kind());
        }
        super.onDeath(source);
    }
    private boolean valid(LivingEntity e){return e instanceof PlayerEntity p&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&squaredDistanceTo(p)<48*48;}
    private LivingEntity find(ServerWorld w){
        var collective=MindFlayer.target(this);if(collective!=null&&valid(collective))return collective;
        LivingEntity best=null;double score=40*40;
        for(var p:w.getPlayers()){
            if(!valid(p))continue;
            double d=squaredDistanceTo(p);
            if(kind()==0&&p.getHealth()<p.getMaxHealth()*0.55f)d*=0.5;
            if(d<score&&(canSee(p)||kind()==0&&p.getHealth()<p.getMaxHealth()*0.75f||d<64)){score=d;best=p;}
        }
        return best;
    }
    @Override public void tick(){
        super.tick();
        if(!(getWorld() instanceof ServerWorld world)||!isAlive())return;
        if(world.getDifficulty()==net.minecraft.world.Difficulty.PEACEFUL){discard();return;}
        if(cooldown>0)cooldown--;
        int k=kind();
        if(!valid(getTarget())||age%20==0&&action()==0){setTarget(find(world));}
        LivingEntity target=getTarget();
        if(target==null){
            if(action()!=0)state(0,0);
            getNavigation().stop();
            if(k==2)setVelocity(getVelocity().multiply(0.7));
            if(getCommandTags().contains("iznanka_campaign")&&++lost>1200)discard();
            return;
        }
        lost=0;
        double distance=squaredDistanceTo(target);
        Vec3d delta=target.getPos().add(0,target.getHeight()*0.5,0).subtract(getPos().add(0,getHeight()*0.5,0));
        getLookControl().lookAt(target,30,30);
        if(k==2){setNoGravity(true);float yaw=(float)(Math.toDegrees(Math.atan2(delta.z,delta.x))-90);setYaw(yaw);setBodyYaw(yaw);}
        if(action()==1){
            getNavigation().stop();
            if(k==2)fly(world,new Vec3d(-delta.x,0.4,-delta.z).normalize().multiply(0.10));
            else setVelocity(getVelocity().multiply(0.35,1,0.35));
            int t=timer()-1;
            if(t>0){state(1,t);return;}
            launch=delta.normalize();
            state(2,k==0?6:k==1?10:14);
            if(k==1&&isOnGround())setVelocity(launch.x*0.72,0.34,launch.z*0.72);
            if(k==0)setVelocity(launch.x*0.42,getVelocity().y,launch.z*0.42);
            return;
        }
        if(action()==2){
            getNavigation().stop();
            if(k==2)fly(world,launch.multiply(0.60));
            int t=timer()-1;
            double reach=k==0?3.0:k==1?2.1:1.55;
            if(distance<=reach*reach&&canSee(target)){
                if(tryAttack(target)){
                    if(k==0)target.takeKnockback(0.85,getX()-target.getX(),getZ()-target.getZ());
                    if(k==1)target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,55,0));
                    if(k==2)target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS,65,0));
                    world.spawnParticles(ParticleTypes.CRIMSON_SPORE,target.getX(),target.getY()+0.8,target.getZ(),15,0.35,0.45,0.35,0.02);
                }
                state(3,k==0?24:k==1?17:24);cooldown=MindFlayer.linked(this)?20:k==0?48:k==1?32:42;
            }else if(t<=0){state(3,18);cooldown=28;}else state(2,t);
            return;
        }
        if(action()==3){
            if(k==2)fly(world,new Vec3d(-delta.x,1.5,-delta.z).normalize().multiply(0.29));
            else getNavigation().stop();
            if(timer()<=1)state(0,0);else state(3,timer()-1);
            return;
        }
        // Fire repels the ground predators temporarily; the next attack remains telegraphed.
        if(isOnFire()){
            if(k==2)fly(world,delta.multiply(-1).add(0,1,0).normalize().multiply(0.28));
            else {Vec3d p=getPos().subtract(delta.normalize().multiply(5));getNavigation().startMovingTo(p.x,p.y,p.z,1.2);}
            cooldown=Math.max(20,cooldown);return;
        }
        double start=k==0?3.4:k==1?5.0:7.0;
        if(cooldown==0&&distance<start*start&&canSee(target)){
            state(1,k==0?22:k==1?12:14);
            world.playSound(null,getBlockPos(),DemoCreatures.sound(k,3),SoundCategory.HOSTILE,1f,1f);
            return;
        }
        if(k==2){
            double angle=age*0.04+getId()*1.7;
            Vec3d goal=target.getPos().add(Math.cos(angle)*4,2.8+Math.sin(angle*0.7),Math.sin(angle)*4);
            fly(world,goal.subtract(getPos()).normalize().multiply(0.31));
        }else if(age%6==0){
            if(k==1&&distance>16&&distance<100){
                double angle=getId()*2.399963;
                getNavigation().startMovingTo(target.getX()+Math.cos(angle)*2,target.getY(),target.getZ()+Math.sin(angle)*2,1.25);
            }else getNavigation().startMovingTo(target,k==0?1.12:1.3);
        }
    }
    private void fly(ServerWorld w,Vec3d desired){
        Vec3d v=getVelocity().multiply(0.65).add(desired.multiply(0.35));
        if(!w.isSpaceEmpty(this,getBoundingBox().offset(v))){
            Vec3d up=new Vec3d(0,0.24,0);
            v=w.isSpaceEmpty(this,getBoundingBox().offset(up))?up:new Vec3d(-v.z,0,-v.x).multiply(0.65);
        }
        setVelocity(v);
    }
}
