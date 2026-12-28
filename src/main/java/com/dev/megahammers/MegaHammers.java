package com.dev.megahammers;

import com.dev.megahammers.item.ModItems;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(MegaHammers.MODID)
public class MegaHammers {
    public static final String MODID = "megahammers";

    public MegaHammers() {
        ModItems.ITEMS.register(FMLJavaModLoadingContext.get().getModEventBus());
    }
}
