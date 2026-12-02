package io.github.horizongit228.iznanka;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Adds an independent entry without replacing or disabling vanilla menu controls. */
public final class PauseMenuSettings {
    private PauseMenuSettings(){}
    public static void register(){
        ScreenEvents.AFTER_INIT.register((client,screen,width,height)->{
            if(!(screen instanceof GameMenuScreen))return;
            var buttons=Screens.getButtons(screen);
            // The reduced pause screen has no controls; leave it unchanged.
            if(buttons.isEmpty())return;
            int bottom=0;
            for(var button:buttons){
                if(button.visible)bottom=Math.max(bottom,button.getY()+button.getHeight());
            }
            int buttonWidth=Math.min(204,Math.max(1,width-8));
            int x=(width-buttonWidth)/2,y=bottom+4;
            if(y+20>height-4){
                // Small GUI heights: place the entry above the normal menu rather than overlap its buttons.
                buttonWidth=Math.min(142,Math.max(1,width-8));
                x=width-buttonWidth-4;
                y=4;
            }
            buttons.add(ButtonWidget.builder(Text.translatable("config.iznanka.title"),
                button->client.setScreen(new IznankaOptionsScreen(screen)))
                .dimensions(x,y,buttonWidth,20).build());
        });
    }
}
