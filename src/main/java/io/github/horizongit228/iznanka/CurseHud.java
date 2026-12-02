package io.github.horizongit228.iznanka;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public final class CurseHud {
    private static int phase,seconds,music,needed;private static long received,visionStart;
    private CurseHud(){}
    public static void register(){
        ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->phase=0);
        ClientPlayNetworking.registerGlobalReceiver(VecnaCurse.Vision.ID,(p,context)->{
            if(phase!=p.phase()||seconds!=p.seconds()&&p.seconds()%13==0)visionStart=System.nanoTime();
            phase=p.phase();seconds=p.seconds();music=p.music();needed=p.needed();received=System.nanoTime();
        });
        HudRenderCallback.EVENT.register((draw,counter)->{
            var mc=MinecraftClient.getInstance();
            if(mc.world==null||mc.player==null||phase==0||!mc.player.isAlive()||System.nanoTime()-received>3500000000L)return;
            int w=draw.getScaledWindowWidth(),h=draw.getScaledWindowHeight();
            double elapsed=(System.nanoTime()-visionStart)/1e9;
            if(IznankaSettings.VISUAL.on("curse_visions")){
                int strength=phase>=4?90:phase>=2?48:24;
                for(int i=0;i<12;i++){
                    int alpha=strength*(12-i)/12;
                    int x=i*w/96,y=i*h/72;
                    int nx=(i+1)*w/96,ny=(i+1)*h/72;
                    draw.fill(x,y,nx,h-y,(alpha<<24)|0x280710);draw.fill(w-nx,y,w-x,h-y,(alpha<<24)|0x280710);
                    draw.fill(nx,y,w-nx,ny,(alpha<<24)|0x280710);draw.fill(nx,h-ny,w-nx,h-y,(alpha<<24)|0x280710);
                }
                if(phase==5||elapsed<3.3&&phase>=2){
                    int size=Math.min(128,h*3/4),cx=(phase==5?w/2:w*3/4)-size/4,cy=(h-size)/2;
                    if(phase==5)draw.fill(0,0,w,h,0xc0250610);
                    draw.drawTexture(Iznanka.id("textures/gui/clock_vision.png"),cx,cy,size/2,size,0f,0f,64,128,64,128);
                }
            }
            int x=w-124,y=12;
            draw.drawTextWithShadow(mc.textRenderer,Text.translatable("curse.iznanka.hud",seconds),x,y,0xffdba6ac);
            if(music>0){
                draw.fill(x,y+13,x+112,y+20,0xc025121a);
                draw.fill(x+1,y+14,x+1+Math.min(110,110*music/Math.max(1,needed)),y+19,0xffd8bd82);
                draw.drawTextWithShadow(mc.textRenderer,Text.translatable("curse.iznanka.rescue",music,needed),x,y+24,0xffffd6a0);
            }
        });
    }
}
