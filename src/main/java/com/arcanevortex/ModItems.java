package com.arcanevortex;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.List;
import java.util.Map;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ArcaneVortex.MODID);
    public static final DeferredRegister<ArmorMaterial> ARMOR = DeferredRegister.create(Registries.ARMOR_MATERIAL, ArcaneVortex.MODID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> VAN_SH_ARMOR = ARMOR.register("van_sh", () -> new ArmorMaterial(
        Map.of(ArmorItem.Type.BOOTS, 20, ArmorItem.Type.LEGGINGS, 20, ArmorItem.Type.CHESTPLATE, 20, ArmorItem.Type.HELMET, 20, ArmorItem.Type.BODY, 20),
        30, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> Ingredient.EMPTY,
        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(ArcaneVortex.MODID, "van_sh"))), 20f, 1f));

    private static Item.Properties epic() { return new Item.Properties().rarity(Rarity.EPIC).fireResistant(); }
    private static Item.Properties epic1() { return epic().stacksTo(1); }

    public static final DeferredItem<Item> VAN_SH = ITEMS.register("van_sh", () -> new VanShSword(false));
    public static final DeferredItem<Item> VAN_SH_RADIANT_SUN = ITEMS.register("van_sh_radiant_sun", () -> new VanShSword(true));
    public static final DeferredItem<Item> VAN_SH_PICKAXE = ITEMS.register("van_sh_pickaxe", VanShPickaxe::new);
    public static final DeferredItem<Item> VAN_SH_AXE = ITEMS.register("van_sh_axe", VanShAxe::new);
    public static final DeferredItem<Item> VAN_SH_SHOVEL = ITEMS.register("van_sh_shovel", VanShShovel::new);
    public static final DeferredItem<Item> VAN_SH_HOE = ITEMS.register("van_sh_hoe", VanShHoe::new);
    public static final DeferredItem<Item> VAN_SH_SHEARS = ITEMS.register("van_sh_shears", VanShShears::new);
    public static final DeferredItem<Item> VAN_SH_BOW = ITEMS.register("van_sh_bow", () -> new InfiniteBow(InfiniteBow.Kind.VANSH, 1.0e30));
    public static final DeferredItem<Item> VAN_SH_GEMSTONE = ITEMS.register("van_sh_gemstone", () -> new Item(epic()));
    public static final DeferredItem<Item> VAN_SH_PI = ITEMS.register("van_sh_pi", VanShPi::new);
    public static final DeferredItem<Item> VAN_SH_SINGULARITY = ITEMS.register("van_sh_singularity", () -> new Item(epic()));
    public static final DeferredItem<Item> VAN_SH_HELMET = ITEMS.register("van_sh_helmet", () -> new ArmorItem(VAN_SH_ARMOR, ArmorItem.Type.HELMET, epic1()));
    public static final DeferredItem<Item> VAN_SH_CHESTPLATE = ITEMS.register("van_sh_chestplate", () -> new ArmorItem(VAN_SH_ARMOR, ArmorItem.Type.CHESTPLATE, epic1()));
    public static final DeferredItem<Item> VAN_SH_LEGGINGS = ITEMS.register("van_sh_leggings", () -> new ArmorItem(VAN_SH_ARMOR, ArmorItem.Type.LEGGINGS, epic1()));
    public static final DeferredItem<Item> VAN_SH_BOOTS = ITEMS.register("van_sh_boots", () -> new ArmorItem(VAN_SH_ARMOR, ArmorItem.Type.BOOTS, epic1()));

    public static final DeferredItem<Item> NEBULA_BOW = ITEMS.register("nebula_bow", () -> new InfiniteBow(InfiniteBow.Kind.NEBULA, 600));
    public static final DeferredItem<Item> SKY_RIPPER = ITEMS.register("sky_ripper", () -> new InfiniteBow(InfiniteBow.Kind.SKY_RIPPER, 6000));
    public static final DeferredItem<Item> ANNIHILATION = ITEMS.register("annihilation", () -> new InfiniteBow(InfiniteBow.Kind.ANNIHILATION, 1200));
    public static final DeferredItem<Item> BLACK_METEOR_RAINBOW_TRACE = ITEMS.register("black_meteor_rainbow_trace", BlackMeteorSword::new);

    private static Item.Properties tool(ModTier t, float dmg, float spd) { return epic().attributes(DiggerItem.createAttributes(t, dmg, spd)); }
    public static final DeferredItem<Item> APOCALYPSE_PICKAXE = ITEMS.register("apocalypse_pickaxe", () -> new PickaxeItem(ModTier.APOCALYPSE, tool(ModTier.APOCALYPSE, 568, -2.4f)));
    public static final DeferredItem<Item> APOCALYPSE_AXE = ITEMS.register("apocalypse_axe", () -> new AxeItem(ModTier.APOCALYPSE, tool(ModTier.APOCALYPSE, 852f, -2.6f)));
    public static final DeferredItem<Item> APOCALYPSE_SHOVEL = ITEMS.register("apocalypse_shovel", () -> new ShovelItem(ModTier.APOCALYPSE, tool(ModTier.APOCALYPSE, 568, -2.4f)));
    public static final DeferredItem<Item> APOCALYPSE_HOE = ITEMS.register("apocalypse_hoe", () -> new HoeItem(ModTier.APOCALYPSE, tool(ModTier.APOCALYPSE, 497, -2.0f)));
    public static final DeferredItem<Item> ANNIVIRE_PICKAXE = ITEMS.register("annivire_pickaxe", () -> new PickaxeItem(ModTier.ANNIVIRE, tool(ModTier.ANNIVIRE, 568, -2.4f)));
    public static final DeferredItem<Item> ANNIVIRE_AXE = ITEMS.register("annivire_axe", () -> new AxeItem(ModTier.ANNIVIRE, tool(ModTier.ANNIVIRE, 852f, -2.6f)));
    public static final DeferredItem<Item> ANNIVIRE_SHOVEL = ITEMS.register("annivire_shovel", () -> new ShovelItem(ModTier.ANNIVIRE, tool(ModTier.ANNIVIRE, 568, -2.4f)));
    public static final DeferredItem<Item> ANNIVIRE_HOE = ITEMS.register("annivire_hoe", () -> new HoeItem(ModTier.ANNIVIRE, tool(ModTier.ANNIVIRE, 497, -2.0f)));
}
