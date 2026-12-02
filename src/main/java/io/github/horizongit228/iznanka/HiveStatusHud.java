package io.github.horizongit228.iznanka;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
public final class HiveStatusHud {
    private static int pressure,zone;
    private static boolean seen;
    private HiveStatusHud(){}
    public static void register(){
        ClientPlayNetworking.registerGlobalReceiver(HiveSurvival.Status.ID,(payload,context)->{pressure=payload.pressure();zone=payload.zone();seen=true;});
        HudRenderCallback.EVENT.register((draw,counter)->{
            var mc=MinecraftClient.getInstance();
            if(mc.world==null||!mc.world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN)){seen=false;return;}
            if(!seen||mc.player==null||mc.player.isCreative()||mc.player.isSpectator())return;
            int x=9,y=9;
            draw.drawTextWithShadow(mc.textRenderer,Text.translatable("story.iznanka.zone."+zone),x,y,0xffd5a5ac);
            draw.fill(x,y+12,x+100,y+19,0xc025121a);
            draw.fill(x+1,y+13,x+1+(int)(98*pressure/100f),y+18,pressure>=80?0xffdc344a:0xff9a3246);
            draw.drawTextWithShadow(mc.textRenderer,Text.translatable("hud.iznanka.pressure",pressure),x,y+23,0xffd4bdc1);
        });
    }
}
