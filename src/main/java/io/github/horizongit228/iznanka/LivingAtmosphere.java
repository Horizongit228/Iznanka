package io.github.horizongit228.iznanka;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;
public final class LivingAtmosphere {
    private LivingAtmosphere(){}
    public static double pulse(){
        var world=MinecraftClient.getInstance().world;
        if(world==null)return 0;
        long phase=Math.floorMod(world.getTime(),100);
        return phase<7?(1-phase/7.0)*0.15:0;
    }
    public static Vec3d fogColor(){
        var world=MinecraftClient.getInstance().world;
        double t=world==null?0:world.getTime()*0.012;
        return new Vec3d(0.19+0.035*Math.sin(t)+pulse(),0.009,0.022+0.004*Math.sin(t));
    }
    public static float fogDistance(){
        var world=MinecraftClient.getInstance().world;
        double t=world==null?0:world.getTime()*0.009;
        return (float)(46+16*Math.sin(t));
    }
}
