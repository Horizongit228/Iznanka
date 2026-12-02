package io.github.horizongit228.iznanka;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import java.util.*;
public final class InfectedTools {
    public static final List<Item> ITEMS=new ArrayList<>();
    private InfectedTools(){}
    public static void register(){
        add("infected_iron_sword", new SwordItem(ToolMaterials.IRON,new Item.Settings().attributeModifiers(SwordItem.createAttributeModifiers(ToolMaterials.IRON,3,-2.4f))));
        add("infected_iron_pickaxe", new PickaxeItem(ToolMaterials.IRON,new Item.Settings().attributeModifiers(PickaxeItem.createAttributeModifiers(ToolMaterials.IRON,1f,-2.8f))));
        add("infected_iron_axe", new AxeItem(ToolMaterials.IRON,new Item.Settings().attributeModifiers(AxeItem.createAttributeModifiers(ToolMaterials.IRON,6f,-3.1f))));
        add("infected_iron_shovel", new ShovelItem(ToolMaterials.IRON,new Item.Settings().attributeModifiers(ShovelItem.createAttributeModifiers(ToolMaterials.IRON,1.5f,-3f))));
        add("infected_iron_hoe", new HoeItem(ToolMaterials.IRON,new Item.Settings().attributeModifiers(HoeItem.createAttributeModifiers(ToolMaterials.IRON,-2,-1f))));
        add("infected_diamond_sword", new SwordItem(ToolMaterials.DIAMOND,new Item.Settings().attributeModifiers(SwordItem.createAttributeModifiers(ToolMaterials.DIAMOND,3,-2.4f))));
        add("infected_diamond_pickaxe", new PickaxeItem(ToolMaterials.DIAMOND,new Item.Settings().attributeModifiers(PickaxeItem.createAttributeModifiers(ToolMaterials.DIAMOND,1f,-2.8f))));
        add("infected_diamond_axe", new AxeItem(ToolMaterials.DIAMOND,new Item.Settings().attributeModifiers(AxeItem.createAttributeModifiers(ToolMaterials.DIAMOND,6f,-3.1f))));
        add("infected_diamond_shovel", new ShovelItem(ToolMaterials.DIAMOND,new Item.Settings().attributeModifiers(ShovelItem.createAttributeModifiers(ToolMaterials.DIAMOND,1.5f,-3f))));
        add("infected_diamond_hoe", new HoeItem(ToolMaterials.DIAMOND,new Item.Settings().attributeModifiers(HoeItem.createAttributeModifiers(ToolMaterials.DIAMOND,-2,-1f))));
        add("infected_iron_ingot", new Item(new Item.Settings()));
        add("infected_diamond", new Item(new Item.Settings()));
    }
    private static void add(String id,Item item){ ITEMS.add(Registry.register(Registries.ITEM,Iznanka.id(id),item)); }
}
