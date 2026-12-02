package io.github.horizongit228.iznanka;

import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import java.util.WeakHashMap;

public final class DimensionSeal {
    private static final WeakHashMap<ServerPlayerEntity, Long> LAST = new WeakHashMap<>();
    private DimensionSeal() {}
    public static boolean blocksPortal(ServerWorld world, Entity entity) {
        if (!world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN)) return false;
        if (entity instanceof ServerPlayerEntity player) deny(player);
        // No vanilla Nether/End portal can originate here, even if a mod changes its destination.
        return true;
    }
    public static boolean blocksTravel(ServerPlayerEntity player, ServerWorld target) {
        if (!player.getServerWorld().getRegistryKey().equals(Iznanka.UPSIDE_DOWN)) return false;
        if (target.getRegistryKey().equals(World.OVERWORLD) || target.getRegistryKey().equals(Iznanka.UPSIDE_DOWN)) return false;
        deny(player);
        return true;
    }
    private static void deny(ServerPlayerEntity player) {
        ServerWorld world=player.getServerWorld();
        long now=world.getTime();
        Long last=LAST.get(player);
        if (last!=null && now>=last && now-last<100) return;
        LAST.put(player,now);
        player.sendMessage(Text.translatable("story.iznanka.seal_denied"),true);
        world.playSound(null,player.getBlockPos(),SoundEvents.BLOCK_BELL_USE,SoundCategory.HOSTILE,1f,0.5f);
        world.spawnParticles(player,ParticleTypes.CRIMSON_SPORE,false,player.getX(),player.getY()+1,player.getZ(),30,0.8,1,0.8,0.03);
        if (!player.isCreative() && !player.isSpectator())
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS,60,0));
        grant(player,"sealed");
    }
    public static boolean completed(ServerPlayerEntity player,String stage) {
        var entry=player.getServerWorld().getServer().getAdvancementLoader().get(Iznanka.id("story/"+stage));
        return entry!=null && player.getAdvancementTracker().getProgress(entry).isDone();
    }
    public static boolean grant(ServerPlayerEntity player,String stage) {
        var entry=player.getServerWorld().getServer().getAdvancementLoader().get(Iznanka.id("story/"+stage));
        return entry!=null && player.getAdvancementTracker().grantCriterion(entry,"progress");
    }
}
