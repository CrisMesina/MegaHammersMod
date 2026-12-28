package com.dev.megahammers.item;

import com.dev.megahammers.MegaHammers;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MegaHammers.MODID);

    // HammerItem(tier, daño extra, velocidad de ataque, tamaño del área, profundidad, propiedades)
    public static final RegistryObject<Item> HAMMER_3X3 = ITEMS.register("hammer_3x3",
            () -> new HammerItem(Tiers.NETHERITE, 3, -3.2F, 3, 1,
                    new Item.Properties().tab(CreativeModeTab.TAB_TOOLS).durability(2031).fireResistant()));

    public static final RegistryObject<Item> HAMMER_5X5 = ITEMS.register("hammer_5x5",
            () -> new HammerItem(Tiers.NETHERITE, 3, -3.2F, 5, 1,
                    new Item.Properties().tab(CreativeModeTab.TAB_TOOLS).durability(3000).fireResistant()));

    public static final RegistryObject<Item> HAMMER_10X10 = ITEMS.register("hammer_10x10",
            () -> new HammerItem(Tiers.NETHERITE, 3, -3.2F, 10, 1,
                    new Item.Properties().tab(CreativeModeTab.TAB_TOOLS).durability(5000).fireResistant()));
}
