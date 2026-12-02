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
    private UUID cursed;
    public VecnaEntity(EntityType<? extends ZombieEntity> type, World world) { super(type,world); }
    public static DefaultAttributeContainer.Builder attributes() {
        return ZombieEntity.createZombieAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 180)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 9)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.23)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.65)
                .add(EntityAttributes.ZOMBIE_SPAWN_REINFORCEMENTS, 0);
    }
    @Override protected boolean burnsInDaylight() { return false; }
    @Override public void onStartedTrackingBy(ServerPlayerEntity player) { super.onStartedTrackingBy(player); if (!isApparition()) bar.addPlayer(player); }
    @Override public void onStoppedTrackingBy(ServerPlayerEntity player) { super.onStoppedTrackingBy(player); bar.removePlayer(player); }

    @Override public void tick() {
        super.tick();
        if (!(getWorld() instanceof ServerWorld world)) return;
        if (isApparition()) { if(age>=100) discard(); return; }
        if (!isAlive()) { getDataTracker().set(CASTING, false); return; }
        bar.setPercent(getHealth()/getMaxHealth());
        if (warning > 0) {
            if (--warning==0) {
                var target=world.getPlayerByUuid(cursed);
                if (target!=null && target.isAlive() && !target.isCreative() && !target.isSpectator()
                        && squaredDistanceTo(target)<24*24 && canSee(target)) {
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION,45,1));
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS,100,0));
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING,110,0));
                    target.damage(getDamageSources().mobAttack(this),getHealth()<getMaxHealth()/2 ? 10 : 6);
                    world.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,target.getX(),target.getY()+1,target.getZ(),35,0.6,1,0.6,0.04);
                }
                getDataTracker().set(CASTING, false);
                cursed=null;
                cooldown=getHealth()<getMaxHealth()/2 ? 85 : 150;
            }
            return;
        }
        if (cooldown>0) { cooldown--; return; }
        if (getTarget() instanceof PlayerEntity player && player.isAlive() && !player.isCreative()
                && !player.isSpectator() && squaredDistanceTo(player)<24*24 && canSee(player)) {
            cursed=player.getUuid();
            warning=40;
            getDataTracker().set(CASTING, true);
            world.playSound(null,player.getBlockPos(),SoundEvents.BLOCK_BELL_USE,SoundCategory.HOSTILE,1f,0.5f);
            player.sendMessage(Text.translatable("message.iznanka.curse"),true);
            world.spawnParticles(ParticleTypes.SMOKE,player.getX(),player.getY()+1,player.getZ(),20,0.4,0.8,0.4,0.02);
        }
    }
}
