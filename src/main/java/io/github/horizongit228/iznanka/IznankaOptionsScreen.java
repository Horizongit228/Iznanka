package io.github.horizongit228.iznanka;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class IznankaOptionsScreen extends Screen {
    private final Screen parent;
    public IznankaOptionsScreen(Screen parent){super(Text.translatable("config.iznanka.title"));this.parent=parent;}
    private Text label(String id){
        int value=IznankaSettings.VISUAL.get(id);
        return Text.translatable("config.iznanka."+id).append(": ").append(id.equals("fog_percent")?Text.literal(value+"%"):Text.translatable(value==0?"options.off":"options.on"));
    }
    @Override protected void init(){
        int y=height/2-82;
        for(String id:new String[]{"fog_percent","flashes","infected_mobs","curse_visions","mind_sky"}){
            addDrawableChild(ButtonWidget.builder(label(id),button->{
                int old=IznankaSettings.VISUAL.get(id);
                IznankaSettings.VISUAL.set(id,id.equals("fog_percent")?(old+25)%225:1-old);
                button.setMessage(label(id));
            }).dimensions(width/2-115,y,230,20).build());y+=25;
        }
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"),button->close()).dimensions(width/2-75,y+13,150,20).build());
    }
    @Override public void render(DrawContext ctx,int mouseX,int mouseY,float delta){
        super.render(ctx,mouseX,mouseY,delta);
        ctx.drawCenteredTextWithShadow(textRenderer,title,width/2,height/2-104,0xffdcb3bc);
        ctx.drawCenteredTextWithShadow(textRenderer,Text.translatable("config.iznanka.server_hint"),width/2,height/2+85,0xffc7a6ad);
    }
    @Override public void close(){if(client!=null)client.setScreen(parent);}
    @Override public boolean shouldPause(){return parent!=null&&parent.shouldPause();}
}
