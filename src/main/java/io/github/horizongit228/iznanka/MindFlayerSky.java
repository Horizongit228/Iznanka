package io.github.horizongit228.iznanka;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.networking.v1.*;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

/** Distant animated silhouette in world-space, drawn behind opaque nearby terrain. */
public final class MindFlayerSky {
    private static int phase,seconds,nodes,total,angle;
    private static long received;
    private static final Identifier[] FRAMES=new Identifier[8];
    static{for(int i=0;i<FRAMES.length;i++)FRAMES[i]=Iznanka.id("textures/environment/mind_flayer_"+i+".png");}
    private MindFlayerSky(){}
    private static boolean visible(){
        var mc=MinecraftClient.getInstance();
        return phase>0&&mc.world!=null&&mc.world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN)&&System.nanoTime()-received<3500000000L;
    }
    public static void register(){
        ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->phase=0);
        ClientPlayNetworking.registerGlobalReceiver(MindFlayer.Signal.ID,(p,context)->{
            phase=p.phase();seconds=p.seconds();nodes=p.nodes();total=p.total();angle=p.angle();received=System.nanoTime();
        });
        WorldRenderEvents.AFTER_ENTITIES.register(context->{
            if(!visible()||!IznankaSettings.VISUAL.on("mind_sky")||context.matrixStack()==null)return;
            var mc=MinecraftClient.getInstance();
            if(mc.world==null)return;
            double a=angle*Math.PI/180.0;
            float dx=(float)Math.cos(a),dz=(float)Math.sin(a);
            float rx=-dz,rz=dx;
            float distance=64f,width=74f,height=61f,bottom=3f;
            float cx=dx*distance,cz=dz*distance;
            int frame=(int)((mc.world.getTime()/5)%8);
            float oldStart=RenderSystem.getShaderFogStart(),oldEnd=RenderSystem.getShaderFogEnd();
            var oldShader=RenderSystem.getShader();int oldTexture=RenderSystem.getShaderTexture(0);
            float[] color=RenderSystem.getShaderColor().clone();
            RenderSystem.enableDepthTest();RenderSystem.depthMask(false);RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.disableCull();
            try{
                RenderSystem.setShaderFogStart(1000f);RenderSystem.setShaderFogEnd(1100f);
                RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
                RenderSystem.setShaderTexture(0,FRAMES[frame]);RenderSystem.setShaderColor(1f,1f,1f,1f);
                Matrix4f m=context.matrixStack().peek().getPositionMatrix();
                var b=Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,VertexFormats.POSITION_TEXTURE_COLOR);
                int alpha=phase==1?180:phase==2?220:255;
                b.vertex(m,cx-rx*width/2,bottom,cz-rz*width/2).texture(0,1).color(255,255,255,alpha);
                b.vertex(m,cx+rx*width/2,bottom,cz+rz*width/2).texture(1,1).color(255,255,255,alpha);
                b.vertex(m,cx+rx*width/2,bottom+height,cz+rz*width/2).texture(1,0).color(255,255,255,alpha);
                b.vertex(m,cx-rx*width/2,bottom+height,cz-rz*width/2).texture(0,0).color(255,255,255,alpha);
                BufferRenderer.drawWithGlobalProgram(b.end());
            }finally{
                RenderSystem.setShaderFogStart(oldStart);RenderSystem.setShaderFogEnd(oldEnd);
                RenderSystem.setShader(()->oldShader);RenderSystem.setShaderTexture(0,oldTexture);
                RenderSystem.setShaderColor(color[0],color[1],color[2],color[3]);
                RenderSystem.depthMask(true);RenderSystem.enableCull();RenderSystem.disableBlend();
            }
        });
        HudRenderCallback.EVENT.register((draw,counter)->{
            if(!visible())return;
            var mc=MinecraftClient.getInstance();int x=draw.getScaledWindowWidth()/2,y=12;
            draw.drawCenteredTextWithShadow(mc.textRenderer,Text.translatable("mind.iznanka.hud",nodes,total,seconds),x,y,0xffdca3ac);
            int half=70;draw.fill(x-half,y+12,x+half,y+17,0xbe24141b);
            draw.fill(x-half+1,y+13,x-half+1+Math.min(138,138*nodes/Math.max(1,total)),y+16,0xffa52a3e);
        });
    }
}
