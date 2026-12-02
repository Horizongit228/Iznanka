package io.github.horizongit228.iznanka;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.text.Text;
import java.util.*;
public final class IznankaTabs {
    private static final Set<String> UTILITY=Set.of("mirror_crafting_table","mirror_furnace","mirror_blast_furnace","mirror_smoker","mirror_fletching_table","mirror_cartography_table","mirror_smithing_table","mirror_stonecutter","mirror_loom","mirror_jukebox");
    private static final Set<String> NATURAL=Set.of("mirror_dirt_path","mirror_farmland","mirror_mycelium","mirror_snow","mirror_brown_mushroom_block","mirror_red_mushroom_block","mirror_mushroom_stem","mirror_melon","mirror_pumpkin","mirror_carved_pumpkin","mirror_jack_o_lantern","mirror_moss_carpet","mirror_azalea_leaves","mirror_flowering_azalea_leaves");
    private static final Set<String> ORGANIC=Set.of("flesh_block","vein_block","pulsing_membrane","spore_sac","hive_core","rift_mass","blood_crystal","living_tendril_block","red_ichor_block","hive_shell","hive_nodule","ember_veins","living_heartstone","spore_carpet_block","hive_resin","black_mycelium","fossilized_tendrils","hive_bone");
    private static String category(String id){
        if(UTILITY.contains(id))return "utility";
        if(ORGANIC.contains(id)||LivingEnvironment.GROWTHS.contains(net.minecraft.registry.Registries.BLOCK.get(Iznanka.id(id))))return "organic";
        if(NATURAL.contains(id))return "main";
        if(id.startsWith("mirror_")||id.contains("planks")||id.contains("brick")||id.contains("door")||id.contains("wool")||id.contains("concrete")||id.contains("slab")||id.contains("terracotta"))return "building";
        return "main";
    }
    private static void group(String id,Item icon,java.util.List<Item> contents){
        Registry.register(Registries.ITEM_GROUP,Iznanka.id(id),FabricItemGroup.builder()
            .icon(()->new ItemStack(icon)).displayName(Text.translatable("itemGroup.iznanka."+id))
            .entries((context,entries)->contents.forEach(item->entries.add(item))).build());
    }
    public static void register(){
        Map<String,List<Item>> items=new LinkedHashMap<>();
        for(String id:List.of("main","building","organic","utility"))items.put(id,new ArrayList<>());
        Iznanka.ITEMS.forEach((name,item)->items.get(category(name)).add(item));
        group("main",Iznanka.DEAD_GRASS.asItem(),items.get("main"));
        group("building",Iznanka.RUINED_STONE_BRICKS.asItem(),items.get("building"));
        group("organic",Iznanka.HIVE_CORE.asItem(),items.get("organic"));
        group("utility",Iznanka.ITEMS.get("mirror_furnace"),items.get("utility"));
        group("tools",InfectedTools.ITEMS.get(1),InfectedTools.ITEMS);
        group("story",Iznanka.RIFT_KEY,List.of(Iznanka.RIFT_KEY,Iznanka.ECHO_FRAGMENT,Iznanka.HIVE_SIGNAL,Iznanka.FRACTURED_SEAL,Iznanka.MEMORY_ANCHOR,Iznanka.VECNA_EGG));
    }
}
