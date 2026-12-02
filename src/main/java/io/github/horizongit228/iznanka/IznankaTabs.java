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
    private static final Set<String> FINAL_DECOR=Set.of("mirror_ladder","mirror_lantern","mirror_soul_lantern","mirror_torch","mirror_soul_torch","mirror_chain","mirror_flower_pot","mirror_cobweb","mirror_scaffolding","mirror_candle","mirror_white_candle","mirror_orange_candle","mirror_magenta_candle","mirror_light_blue_candle","mirror_yellow_candle","mirror_lime_candle","mirror_pink_candle","mirror_gray_candle","mirror_light_gray_candle","mirror_cyan_candle","mirror_purple_candle","mirror_blue_candle","mirror_brown_candle","mirror_green_candle","mirror_red_candle","mirror_black_candle");
    private static final Set<String> FINAL_NATURE=Set.of("mirror_dandelion","mirror_poppy","mirror_blue_orchid","mirror_allium","mirror_azure_bluet","mirror_red_tulip","mirror_orange_tulip","mirror_white_tulip","mirror_pink_tulip","mirror_oxeye_daisy","mirror_cornflower","mirror_lily_of_the_valley","mirror_wither_rose","mirror_torchflower","mirror_brown_mushroom","mirror_red_mushroom","mirror_crimson_fungus","mirror_warped_fungus","mirror_crimson_roots","mirror_warped_roots","mirror_nether_sprouts","mirror_hanging_roots","mirror_azalea","mirror_flowering_azalea","mirror_sunflower","mirror_lilac","mirror_rose_bush","mirror_peony","mirror_pitcher_plant","mirror_oak_sapling","mirror_spruce_sapling","mirror_birch_sapling","mirror_jungle_sapling","mirror_acacia_sapling","mirror_dark_oak_sapling","mirror_cherry_sapling","mirror_mangrove_propagule","mirror_tube_coral_block","mirror_tube_coral","mirror_tube_coral_fan","mirror_dead_tube_coral_block","mirror_dead_tube_coral","mirror_dead_tube_coral_fan","mirror_brain_coral_block","mirror_brain_coral","mirror_brain_coral_fan","mirror_dead_brain_coral_block","mirror_dead_brain_coral","mirror_dead_brain_coral_fan","mirror_bubble_coral_block","mirror_bubble_coral","mirror_bubble_coral_fan","mirror_dead_bubble_coral_block","mirror_dead_bubble_coral","mirror_dead_bubble_coral_fan","mirror_fire_coral_block","mirror_fire_coral","mirror_fire_coral_fan","mirror_dead_fire_coral_block","mirror_dead_fire_coral","mirror_dead_fire_coral_fan","mirror_horn_coral_block","mirror_horn_coral","mirror_horn_coral_fan","mirror_dead_horn_coral_block","mirror_dead_horn_coral","mirror_dead_horn_coral_fan","mirror_lily_pad","mirror_cactus","mirror_sugar_cane","mirror_bamboo","mirror_vine","mirror_glow_lichen","mirror_big_dripleaf","mirror_pointed_dripstone","mirror_mangrove_roots","mirror_muddy_mangrove_roots","mirror_turtle_egg","mirror_sniffer_egg","mirror_pink_petals","mirror_sea_pickle");
    private static final Set<String> FINAL_REDSTONE=Set.of("mirror_oak_button","mirror_oak_pressure_plate","mirror_spruce_button","mirror_spruce_pressure_plate","mirror_birch_button","mirror_birch_pressure_plate","mirror_jungle_button","mirror_jungle_pressure_plate","mirror_acacia_button","mirror_acacia_pressure_plate","mirror_dark_oak_button","mirror_dark_oak_pressure_plate","mirror_mangrove_button","mirror_mangrove_pressure_plate","mirror_cherry_button","mirror_cherry_pressure_plate","mirror_bamboo_button","mirror_bamboo_pressure_plate","mirror_crimson_button","mirror_crimson_pressure_plate","mirror_warped_button","mirror_warped_pressure_plate","mirror_stone_button","mirror_stone_pressure_plate","mirror_polished_blackstone_button","mirror_polished_blackstone_pressure_plate","mirror_light_weighted_pressure_plate","mirror_heavy_weighted_pressure_plate","mirror_lever","mirror_redstone_lamp","mirror_note_block","mirror_target","mirror_tripwire_hook","mirror_rail","mirror_powered_rail","mirror_detector_rail","mirror_activator_rail");
    private static final Set<String> FINAL_UTILITY=Set.of("mirror_anvil","mirror_chipped_anvil","mirror_damaged_anvil","mirror_grindstone","mirror_composter","mirror_cauldron");
    private static String category(String id){
        if(FINAL_DECOR.contains(id))return "decor";
        if(FINAL_NATURE.contains(id))return "main";
        if(FINAL_REDSTONE.contains(id))return "redstone";
        if(FINAL_UTILITY.contains(id))return "utility";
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
        for(String id:List.of("main","building","organic","utility","decor","redstone"))items.put(id,new ArrayList<>());
        Iznanka.ITEMS.forEach((name,item)->items.get(category(name)).add(item));
        group("main",Iznanka.DEAD_GRASS.asItem(),items.get("main"));
        group("building",Iznanka.RUINED_STONE_BRICKS.asItem(),items.get("building"));
        group("organic",Iznanka.HIVE_CORE.asItem(),items.get("organic"));
        group("utility",Iznanka.ITEMS.get("mirror_furnace"),items.get("utility"));
        group("decor",Iznanka.ITEMS.get("mirror_lantern"),items.get("decor"));
        group("redstone",Iznanka.ITEMS.get("mirror_redstone_lamp"),items.get("redstone"));
        group("tools",InfectedTools.ITEMS.get(1),InfectedTools.ITEMS);
        var story=new ArrayList<Item>(List.of(Iznanka.RIFT_KEY,Iznanka.ECHO_FRAGMENT,Iznanka.HIVE_SIGNAL,Iznanka.FRACTURED_SEAL,Iznanka.MEMORY_ANCHOR,Iznanka.VECNA_EGG));
        story.addAll(RuinsLore.ITEMS);
        story.add(CurseContent.CLOCK_ITEM);story.add(CurseContent.PLAYER);
        group("story",Iznanka.RIFT_KEY,story);
        group("survival",HiveSurvival.SPORE_FILTER,HiveSurvival.ITEMS);
        group("creatures",DemoCreatures.EGGS.get(0),DemoCreatures.EGGS);
    }
}
