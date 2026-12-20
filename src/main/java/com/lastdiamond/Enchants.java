package com.lastdiamond;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.World;

public class Enchants {
	public static final RegistryKey<Enchantment> HOMING = RegistryKey.of(RegistryKeys.ENCHANTMENT, LastDiamond.id("homing"));
	public static final RegistryKey<Enchantment> SHARP = RegistryKey.of(RegistryKeys.ENCHANTMENT, LastDiamond.id("sharp_deal"));

	public static int level(World w, RegistryKey<Enchantment> key, ItemStack stack) {
		return w.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(key)
			.map(e -> EnchantmentHelper.getLevel(e, stack)).orElse(0);
	}
}
