package io.github.horizongit228.iznanka;

import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class InfectedMobVisuals {
    private static final Map<Identifier,Identifier> SKINS=load();
    private InfectedMobVisuals(){}
    private static Map<Identifier,Identifier> load(){
        var map=new HashMap<Identifier,Identifier>();
        try(var stream=InfectedMobVisuals.class.getResourceAsStream("/assets/iznanka/infected_mobs.json")){
            if(stream==null)throw new IllegalStateException("Missing infected mob texture manifest");
            for(var item:JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonArray()){
                String path=item.getAsString();
                if(!path.startsWith("textures/entity/"))continue;
                map.put(Identifier.ofVanilla(path),Iznanka.id("textures/infected_entity/"+path.substring("textures/entity/".length())));
            }
        }catch(java.io.IOException e){throw new IllegalStateException("Cannot load infected mob textures",e);}
        return Map.copyOf(map);
    }
    public static Identifier choose(Identifier original){
        if(!IznankaSettings.VISUAL.on("infected_mobs"))return original;
        if(!original.getNamespace().equals("minecraft")||!original.getPath().startsWith("textures/entity/"))return original;
        var client=MinecraftClient.getInstance();
        if(client==null||client.world==null||!client.world.getRegistryKey().equals(Iznanka.UPSIDE_DOWN))return original;
        return SKINS.getOrDefault(original,original);
    }
}
