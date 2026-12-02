package io.github.horizongit228.iznanka;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.*;
import net.minecraft.entity.attribute.*;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.sound.SoundEvent;
import java.util.*;

public final class DemoCreatures {
    public static final List<Item> EGGS=new ArrayList<>();
    public static final EntityType<DemoEntity> DEMOGORGON=Registry.register(Registries.ENTITY_TYPE,Iznanka.id("demogorgon"),EntityType.Builder.<DemoEntity>create(DemoEntity::new,SpawnGroup.MONSTER).dimensions(0.9f,2.65f).maxTrackingRange(10).build("iznanka:demogorgon"));
    public static final EntityType<DemoEntity> DEMODOG=Registry.register(Registries.ENTITY_TYPE,Iznanka.id("demodog"),EntityType.Builder.<DemoEntity>create(DemoEntity::new,SpawnGroup.MONSTER).dimensions(1.25f,1.05f).maxTrackingRange(10).build("iznanka:demodog"));
    public static final EntityType<DemoEntity> DEMOBAT=Registry.register(Registries.ENTITY_TYPE,Iznanka.id("demobat"),EntityType.Builder.<DemoEntity>create(DemoEntity::new,SpawnGroup.MONSTER).dimensions(0.95f,0.6f).maxTrackingRange(10).build("iznanka:demobat"));
    private static final SoundEvent[][] SOUNDS=new SoundEvent[3][4];
    private static final String[] IDS={"demogorgon","demodog","demobat"};
    private DemoCreatures(){}
    public static String id(int kind){return IDS[kind];}
    public static EntityType<DemoEntity> type(int kind){return switch(kind){case 0->DEMOGORGON;case 1->DEMODOG;default->DEMOBAT;};}
    public static SoundEvent sound(int kind,int action){return SOUNDS[kind][action];}
    public static void register(){
        FabricDefaultAttributeRegistry.register(DEMOGORGON,DemoEntity.attributes(100,11,0.28,0.65));
        FabricDefaultAttributeRegistry.register(DEMODOG,DemoEntity.attributes(38,6,0.35,0.25));
        FabricDefaultAttributeRegistry.register(DEMOBAT,DemoEntity.attributes(18,4,0.3,0.05));
        String[] actions={"ambient","hurt","death","attack"};
        for(int i=0;i<3;i++){
            int kind=i;
            EGGS.add(Registry.register(Registries.ITEM,Iznanka.id(IDS[i]+"_spawn_egg"),new SpawnEggItem(type(i),0x24171d, i==0?0xad5655:i==1?0x8d3949:0x704050,new Item.Settings())));
            for(int k=0;k<actions.length;k++){
                var id=Iznanka.id(IDS[i]+"."+actions[k]);SOUNDS[i][k]=Registry.register(Registries.SOUND_EVENT,id,SoundEvent.of(id));
            }
        }
        CreatureCampaign.register();
    }
}
