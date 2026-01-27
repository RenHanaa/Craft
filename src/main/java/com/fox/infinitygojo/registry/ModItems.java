package com.fox.infinitygojo.registry;

import com.fox.infinitygojo.InfinityGojo;
import com.fox.infinitygojo.item.ActivatedNetherStarItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, InfinityGojo.MODID);

    public static final RegistryObject<Item> ACTIVATED_NETHER_STAR = ITEMS.register("activated_nether_star",
            () -> new ActivatedNetherStarItem(new Item.Properties().stacksTo(16)));

    private ModItems() {}
}
