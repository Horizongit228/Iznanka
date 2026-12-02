package io.github.horizongit228.iznanka;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
public final class VecnaSounds {
    public static final SoundEvent AMBIENT=add("ambient");
    public static final SoundEvent HURT=add("hurt");
    public static final SoundEvent DEATH=add("death");
    public static final SoundEvent STEP=add("step");
    public static final SoundEvent CURSE=add("curse");
    public static final SoundEvent PHASE=add("phase");
    public static final SoundEvent APPARITION=add("apparition");
    public static final SoundEvent IMPACT=add("impact");
    private VecnaSounds(){}
    private static SoundEvent add(String name){var id=Iznanka.id("vecna."+name);return Registry.register(Registries.SOUND_EVENT,id,SoundEvent.of(id));}
    public static void register(){}
}
