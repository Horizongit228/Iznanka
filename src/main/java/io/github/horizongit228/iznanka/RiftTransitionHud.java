package io.github.horizongit228.iznanka;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public final class RiftTransitionHud {
    private static int phase=-1;
    private static long start;
    private static boolean entering;
    private RiftTransitionHud(){}
    public static boolean hideCrosshair(){
        if(phase<0)return false;
        var client=MinecraftClient.getInstance();
        if(client.player==null&&client.world==null)return false;
        double elapsed=(System.nanoTime()-start)/1_000_000_000.0;
        if(elapsed>15||(phase>=2&&elapsed>=1.3)){phase=-1;return false;}
        return true;
    }
    public static void register(){
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->phase=-1);
        ClientPlayNetworking.registerGlobalReceiver(RiftTransition.Visual.ID,(payload,context)->{
            phase=payload.phase();start=System.nanoTime();
            if(phase<=1)entering=phase==0;
        });
        HudRenderCallback.EVENT.register((draw,counter)->{
            var client=MinecraftClient.getInstance();
            if(client.world==null||!hideCrosshair())return;
            double elapsed=(System.nanoTime()-start)/1_000_000_000.0;
            if(elapsed>15||(phase>=2&&elapsed>1.3)){phase=-1;return;}
            double t=phase<=1?Math.min(1,elapsed/1.35):Math.max(0,1-elapsed/1.3);
            double smooth=t*t*(3-2*t);
            int w=draw.getScaledWindowWidth(),h=draw.getScaledWindowHeight();
            int alpha=(int)(245*smooth);
            draw.fill(0,0,w,h,(alpha<<24)|0x16060d);
            int red=(int)(135*smooth);
            for(int i=0;i<13;i++){
                double wave=Math.sin(elapsed*3+i*1.7);
                int y=(int)((i+0.5)*h/13.0+wave*5);
                int reach=(int)(w*0.49*smooth*(0.62+0.28*Math.sin(i*2.7+elapsed)));
                draw.fill(0,y,reach,y+2,(red<<24)|0x971c36);
                draw.fill(w-reach,h-y,w,h-y+2,(red<<24)|0x971c36);
            }
            if(phase!=3&&smooth>0.45){
                int textAlpha=Math.max(4,(int)(255*Math.min(1,(smooth-0.45)*2)));
                draw.drawCenteredTextWithShadow(client.textRenderer,Text.translatable(entering?"transition.iznanka.enter":"transition.iznanka.exit"),w/2,h/2-4,(textAlpha<<24)|0xdac0c3);
            }
        });
    }
}
