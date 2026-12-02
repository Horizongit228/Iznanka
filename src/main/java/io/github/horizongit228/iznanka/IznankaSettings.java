package io.github.horizongit228.iznanka;

import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import org.slf4j.LoggerFactory;

public final class IznankaSettings {
    private static final org.slf4j.Logger LOG=LoggerFactory.getLogger("Iznanka");
    public record Option(String name,int value,int min,int max){}
    public static final List<Option> SERVER=List.of(new Option("mirror_builds",1,0,1),new Option("mirror_budget",128,16,512),new Option("overworld_infection",1,0,1),new Option("infection_radius",16,4,48),new Option("infection_interval",100,20,1200),new Option("infection_attempts",4,1,16),new Option("natural_rifts",1,0,1),new Option("organic_density",100,0,200),new Option("lightning_ticks",40,0,1200),new Option("ambient_sounds",1,0,1),new Option("structure_damage",1,0,1),new Option("hive_pressure",1,0,1),new Option("hive_hunts",1,0,1),new Option("creature_campaign",1,0,1),new Option("creature_interval",600,200,2400),new Option("vecna_curse",1,0,1),new Option("curse_seconds",180,90,600),new Option("curse_pressure",75,0,100),new Option("curse_music_radius",16,4,32),new Option("curse_music_seconds",6,2,10),new Option("mind_flayer",1,0,1),new Option("mind_seconds",120,45,300),new Option("mind_pressure",65,0,100),new Option("mind_cooldown",300,60,1800));
    public static final List<Option> CLIENT=List.of(new Option("fog_percent",100,0,200),new Option("flashes",1,0,1),new Option("infected_mobs",1,0,1),new Option("curse_visions",1,0,1),new Option("mind_sky",1,0,1));
    public static final Values GAME=new Values("iznanka-server.properties",SERVER);
    public static final Values VISUAL=new Values("iznanka-client.properties",CLIENT);
    private IznankaSettings(){}
    public static final class Values {
        private final Path path;
        private final List<Option> options;
        private final Map<String,Integer> values=new java.util.concurrent.ConcurrentHashMap<>();
        Values(String name,List<Option> options){
            this.path=FabricLoader.getInstance().getConfigDir().resolve(name);this.options=options;
            options.forEach(o->values.put(o.name(),o.value()));
        }
        public int get(String name){return values.getOrDefault(name,0);}
        public boolean on(String name){return get(name)!=0;}
        public boolean set(String name,int value){
            for(var o:options)if(o.name().equals(name)){
                if(value<o.min()||value>o.max())return false;
                values.put(name,value);save();return true;
            }
            return false;
        }
        public void load(){
            Properties p=new Properties();
            if(Files.exists(path)){
                try(var in=Files.newInputStream(path)){p.load(in);}
                catch(IOException e){LOG.warn("Cannot read {}",path,e);return;}
            }
            for(var o:options){
                int value=o.value();
                try{value=Integer.parseInt(p.getProperty(o.name(),Integer.toString(value)));}catch(NumberFormatException ignored){}
                values.put(o.name(),Math.max(o.min(),Math.min(o.max(),value)));
            }
            save();
        }
        public void save(){
            Properties p=new Properties();
            for(var o:options)p.setProperty(o.name(),Integer.toString(get(o.name())));
            try{
                Files.createDirectories(path.getParent());
                Path temp=path.resolveSibling(path.getFileName()+".tmp");
                try(var out=Files.newOutputStream(temp)){p.store(out,"Iznanka: 0/1 toggles, ticks at 20 TPS, percentages where named");}
                Files.move(temp,path,StandardCopyOption.REPLACE_EXISTING);
            }catch(IOException e){LOG.warn("Cannot save {}",path,e);}
        }
    }
}
