package io.github.horizongit228.iznanka;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.world.World;
public final class HiveCrawler extends SpiderEntity {
    public HiveCrawler(EntityType<? extends SpiderEntity> type,World world){super(type,world);}
    public static DefaultAttributeContainer.Builder attributes(){
        return SpiderEntity.createSpiderAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH,32).add(EntityAttributes.GENERIC_ATTACK_DAMAGE,5).add(EntityAttributes.GENERIC_MOVEMENT_SPEED,0.31).add(EntityAttributes.GENERIC_FOLLOW_RANGE,32);
    }
    @Override protected SoundEvent getAmbientSound(){return VecnaSounds.AMBIENT;}
    @Override protected SoundEvent getHurtSound(net.minecraft.entity.damage.DamageSource source){return VecnaSounds.HURT;}
    @Override protected SoundEvent getDeathSound(){return VecnaSounds.DEATH;}
}
