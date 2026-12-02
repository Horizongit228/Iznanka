package io.github.horizongit228.iznanka;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;
public final class LivingAtmosphere {
    private LivingAtmosphere(){}
    public static double pulse(){
        var world=MinecraftClient.getInstance().world;
        if(world==null||!IznankaSettings.VISUAL.on("flashes"))return 0;
        long phase=Math.floorMod(world.getTime(),40);
        return phase<5?(1-phase/5.0)*0.09:0;
    }
    public static Vec3d fogColor(){
        var world=MinecraftClient.getInstance().world;
        double t=world==null?0:world.getTime()*0.012;
        var player=MinecraftClient.getInstance().player;
        int zone=player==null?0:HiveZones.region(player.getBlockPos());
        double red=zone==2?0.25:zone==1?0.17:0.11;
        return new Vec3d(red+0.025*Math.sin(t)+pulse(),zone==1?0.018:0.008,zone==1?0.04:0.022);
    }
    public static float fogDistance(){
        var world=MinecraftClient.getInstance().world;
        double t=world==null?0:world.getTime()*0.009;
        var player=MinecraftClient.getInstance().player;
        int zone=player==null?0:HiveZones.region(player.getBlockPos());
        return (float)(((zone==2?32:zone==1?48:64)+10*Math.sin(t))*100/Math.max(1,IznankaSettings.VISUAL.get("fog_percent")));
    }
}
