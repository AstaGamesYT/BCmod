package com.modbc.blackclover.registry;

import com.modbc.blackclover.BlackCloverMod;
import com.modbc.blackclover.item.*;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, BlackCloverMod.MODID);

    // ---- Materiais ----
    public static final RegistryObject<Item> MANA_CRYSTAL = ITEMS.register("mana_crystal",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> BLANK_GRIMOIRE = ITEMS.register("blank_grimoire",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> MANA_POTION = ITEMS.register("mana_potion",
            () -> new ManaPotionItem(new Item.Properties().stacksTo(16)));

    // ---- Grimórios ----
    public static final RegistryObject<Item> FIRE_GRIMOIRE = grimoire("fire_grimoire", GrimoireAttribute.FIRE);
    public static final RegistryObject<Item> WIND_GRIMOIRE = grimoire("wind_grimoire", GrimoireAttribute.WIND);
    public static final RegistryObject<Item> WATER_GRIMOIRE = grimoire("water_grimoire", GrimoireAttribute.WATER);
    public static final RegistryObject<Item> LIGHTNING_GRIMOIRE = grimoire("lightning_grimoire", GrimoireAttribute.LIGHTNING);
    public static final RegistryObject<Item> SPATIAL_GRIMOIRE = grimoire("spatial_grimoire", GrimoireAttribute.SPATIAL);
    public static final RegistryObject<Item> DARK_GRIMOIRE = grimoire("dark_grimoire", GrimoireAttribute.DARK);
    public static final RegistryObject<Item> ANTI_MAGIC_GRIMOIRE = grimoire("anti_magic_grimoire", GrimoireAttribute.ANTI_MAGIC);

    // ---- Espadas ----
    public static final RegistryObject<Item> DEMON_SLAYER_SWORD = ITEMS.register("demon_slayer_sword",
            () -> new DemonSlayerSword(ModTiers.ANTI_MAGIC, 6, -3.2F,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> DEMON_DWELLER_SWORD = ITEMS.register("demon_dweller_sword",
            () -> new DemonDwellerSword(ModTiers.ANTI_MAGIC, 2, -2.0F,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> DEMON_DESTROYER_SWORD = ITEMS.register("demon_destroyer_sword",
            () -> new DemonDestroyerSword(ModTiers.ANTI_MAGIC, 3, -2.4F,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> YAMI_KATANA = ITEMS.register("yami_katana",
            () -> new YamiKatana(ModTiers.DARK_STEEL, 4, -2.2F,
                    new Item.Properties().rarity(Rarity.RARE)));

    // ---- Armadura ----
    public static final RegistryObject<Item> BLACK_BULL_ROBE = ITEMS.register("black_bull_robe",
            () -> new ArmorItem(ModArmorMaterials.BLACK_BULL, ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().rarity(Rarity.RARE)));

    // ---- Blocos ----
    public static final RegistryObject<Item> MANA_ORE = ITEMS.register("mana_ore",
            () -> new BlockItem(ModBlocks.MANA_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> DEEPSLATE_MANA_ORE = ITEMS.register("deepslate_mana_ore",
            () -> new BlockItem(ModBlocks.DEEPSLATE_MANA_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> GRIMOIRE_ALTAR = ITEMS.register("grimoire_altar",
            () -> new BlockItem(ModBlocks.GRIMOIRE_ALTAR.get(), new Item.Properties().rarity(Rarity.RARE)));

    // ---- Orbes (visual dos projéteis mágicos; fora da aba criativa) ----
    public static final RegistryObject<Item> ORB_FIRE = orb("orb_fire");
    public static final RegistryObject<Item> ORB_WIND = orb("orb_wind");
    public static final RegistryObject<Item> ORB_WATER = orb("orb_water");
    public static final RegistryObject<Item> ORB_DARK = orb("orb_dark");
    public static final RegistryObject<Item> ORB_ANTI = orb("orb_anti");

    private static RegistryObject<Item> grimoire(String name, GrimoireAttribute attribute) {
        return ITEMS.register(name, () -> new GrimoireItem(attribute,
                new Item.Properties().stacksTo(1).rarity(attribute.leaves() >= 4 ? Rarity.EPIC : Rarity.RARE).fireResistant()));
    }

    private static RegistryObject<Item> orb(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }

    private ModItems() {}
}
