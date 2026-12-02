package io.github.horizongit228.iznanka;

import net.minecraft.entity.*;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.boss.*;
import net.minecraft.entity.effect.*;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.world.World;

import java.util.UUID;

public final class VecnaEntity extends ZombieEntity {
    private static final TrackedData<Boolean> CASTING = DataTracker.registerData(VecnaEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    @Override protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(CASTING, false);
    }
    public boolean isCasting() { return getDataTracker().get(CASTING); }
    private final ServerBossBar bar = new ServerBossBar(Text.translatable("entity.iznanka.vecna"), BossBar.Color.RED, BossBar.Style.NOTCHED_10);
    private static final String APPARITION = "iznanka_portal_apparition";
    public boolean isApparition() { return getCommandTags().contains(APPARITION); }
    public void prepareApparition() {
        addCommandTag(APPARITION);
        setAiDisabled(true);
        setInvulnerable(true);
        setSilent(true);
        setNoGravity(true);
    }
    private int cooldown = 100;
    private int warning = 0;
    private int combatPhase = 1;
    private UUID cursed;
    public VecnaEntity(EntityType<? extends ZombieEntity> type, World world) { super(type,world); }
    // Zombie inheritance must never create a child-sized boss, even via spawn eggs or IsBaby NBT.
    @Override public boolean isBaby(){return false;}
    @Override public void setBaby(boolean baby){super.setBaby(false);}
    public static DefaultAttributeContainer.Builder attributes() {
        return ZombieEntity.createZombieAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 220)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 9)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.23)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.65)
                .add(EntityAttributes.ZOMBIE_SPAWN_REINFORCEMENTS, 0);
    }
    @Override protected net.minecraft.sound.SoundEvent getAmbientSound(){return VecnaSounds.AMBIENT;}
    @Override protected net.minecraft.sound.SoundEvent getHurtSound(net.minecraft.entity.damage.DamageSource source){return VecnaSounds.HURT;}
    @Override protected net.minecraft.sound.SoundEvent getDeathSound(){return VecnaSounds.DEATH;}
    @Override protected net.minecraft.sound.SoundEvent getStepSound(){return VecnaSounds.STEP;}
    @Override protected boolean burnsInDaylight() { return false; }
    @Override public void onStartedTrackingBy(ServerPlayerEntity player) { super.onStartedTrackingBy(player); if (!isApparition()) bar.addPlayer(player); }
    @Override public void onStoppedTrackingBy(ServerPlayerEntity player) { super.onStoppedTrackingBy(player); bar.removePlayer(player); }

    @Override public void tick() {
        if(!getWorld().isClient&&super.isBaby())setBaby(false);
        super.tick();
        if (!(getWorld() instanceof ServerWorld world)) return;
        if (isApparition()) { if(age>=100) discard(); return; }
        if (!isAlive()) { getDataTracker().set(CASTING, false); return; }
        bar.setPercent(getHealth()/getMaxHealth());
        int current=getHealth()<getMaxHealth()*0.30f?3:getHealth()<getMaxHealth()*0.65f?2:1;
        if(current>combatPhase){
            combatPhase=current;cooldown=Math.min(cooldown,35);
            world.playSound(null,getBlockPos(),VecnaSounds.PHASE,SoundCategory.HOSTILE,1.3f,1f);
            world.spawnParticles(ParticleTypes.CRIMSON_SPORE,getX(),getY()+1,getZ(),80,1.2,1.4,1.2,0.04);
            for(var player:world.getPlayers())if(squaredDistanceTo(player)<32*32)player.sendMessage(Text.translatable("story.iznanka.vecna_phase_"+current),true);
        }
        if(combatPhase>=2&&age%100==0&&!isCasting()&&getTarget() instanceof ServerPlayerEntity target&&squaredDistanceTo(target)<24*24){
            world.playSound(null,getBlockPos(),VecnaSounds.IMPACT,SoundCategory.HOSTILE,0.55f,0.7f);
            world.spawnParticles(ParticleTypes.CRIMSON_SPORE,getX(),getY()+0.4,getZ(),65,2.4,0.2,2.4,0.03);
            for(var p:world.getPlayers())if(!p.isCreative()&&!p.isSpectator()&&squaredDistanceTo(p)<16&&canSee(p)){
                var push=p.getPos().subtract(getPos()).normalize().multiply(0.5);p.addVelocity(push.x,0.19,push.z);p.velocityModified=true;
            }
        }
        if(age%10==0)world.spawnParticles(ParticleTypes.CRIMSON_SPORE,getX(),getY()+1.4,getZ(),6,0.45,0.75,0.45,0.012);
        if (warning > 0) {
            var victim=world.getPlayerByUuid(cursed);
            if(victim!=null&&victim.isAlive()&&!victim.isCreative()&&!victim.isSpectator()&&squaredDistanceTo(victim)<24*24&&canSee(victim)){
                if(warning%10==0){
                    world.spawnParticles(ParticleTypes.CRIMSON_SPORE,victim.getX(),victim.getY()+1,victim.getZ(),24,0.55,0.9,0.55,0.03);
                    if(combatPhase>=2){
                        var pull=getPos().subtract(victim.getPos()).normalize().multiply(combatPhase==3?0.35:0.19);
                        victim.addVelocity(pull.x,0.08,pull.z);
                        victim.velocityModified=true;
                    }
                }
            }
            if (--warning==0) {
                var target=world.getPlayerByUuid(cursed);
                if (target!=null && target.isAlive() && !target.isCreative() && !target.isSpectator()
                        && squaredDistanceTo(target)<24*24 && canSee(target)) {
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION,45,1));
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS,100,0));
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING,110,0));
                    target.damage(getDamageSources().mobAttack(this),combatPhase==3?12:combatPhase==2?9:6);
                    world.playSound(null,target.getBlockPos(),VecnaSounds.IMPACT,SoundCategory.HOSTILE,1f,1f);
                    world.spawnParticles(ParticleTypes.CRIMSON_SPORE,target.getX(),target.getY()+1,target.getZ(),35,0.6,1,0.6,0.04);
                }
                getDataTracker().set(CASTING, false);
                cursed=null;
                cooldown=combatPhase==3?65:combatPhase==2?105:150;
            }
            return;
        }
        if (cooldown>0) { cooldown--; return; }
        if (getTarget() instanceof PlayerEntity player && player.isAlive() && !player.isCreative()
                && !player.isSpectator() && squaredDistanceTo(player)<24*24 && canSee(player)) {
            if(player instanceof ServerPlayerEntity sp)VecnaCurse.begin(sp,false);
            cursed=player.getUuid();
            warning=combatPhase==3?34:44;
            getDataTracker().set(CASTING, true);
            world.playSound(null,getBlockPos(),VecnaSounds.CURSE,SoundCategory.HOSTILE,1.2f,1f);
            world.playSound(null,player.getBlockPos(),SoundEvents.BLOCK_BELL_USE,SoundCategory.HOSTILE,0.65f,0.5f);
            player.sendMessage(Text.translatable("message.iznanka.curse"),true);
            world.spawnParticles(ParticleTypes.SMOKE,player.getX(),player.getY()+1,player.getZ(),20,0.4,0.8,0.4,0.02);
        }
    }
}
