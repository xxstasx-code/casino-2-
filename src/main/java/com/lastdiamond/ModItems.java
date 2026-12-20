package com.lastdiamond;

import com.lastdiamond.item.CardItem;
import com.lastdiamond.item.FlavorItem;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Rarity;

public class ModItems {
	public static final Item CHIP = reg("chip", new Item(new Item.Settings()));
	public static final Item PLAYING_CARD = reg("playing_card", new CardItem(new Item.Settings().maxDamage(300), 5f));
	public static final Item ACE_CARD = reg("ace_card", new CardItem(new Item.Settings().maxDamage(500).rarity(Rarity.RARE), 8f));
	public static final Item CELL_KEY = reg("cell_key", new Item(new Item.Settings().maxCount(16)));
	public static final Item GOLDEN_CONTRACT = reg("golden_contract", new Item(new Item.Settings().maxCount(16).rarity(Rarity.UNCOMMON)));
	public static final Item OLD_BOOT = reg("old_boot", new FlavorItem(new Item.Settings(), "old_boot"));
	public static final Item RETRY_NOTE = reg("retry_note", new FlavorItem(new Item.Settings(), "retry_note"));

	public static final Item SLOT_MACHINE = reg("slot_machine", new BlockItem(ModBlocks.SLOT_MACHINE, new Item.Settings()));
	public static final Item NEON_SIGN = reg("neon_sign", new BlockItem(ModBlocks.NEON_SIGN, new Item.Settings()));
	public static final Item DEBT_BOOK = reg("debt_book", new BlockItem(ModBlocks.DEBT_BOOK, new Item.Settings()));

	public static final Item CROUPIER_EGG = reg("croupier_spawn_egg", new SpawnEggItem(ModEntities.CROUPIER, 0xE8E4D0, 0x111111, new Item.Settings()));
	public static final Item OWNER_EGG = reg("casino_owner_spawn_egg", new SpawnEggItem(ModEntities.CASINO_OWNER, 0xD4AF37, 0x1E783C, new Item.Settings()));
	public static final Item PRISONER_EGG = reg("prisoner_spawn_egg", new SpawnEggItem(ModEntities.PRISONER, 0x78787D, 0xE67820, new Item.Settings()));

	private static Item reg(String n, Item i) { return Registry.register(Registries.ITEM, LastDiamond.id(n), i); }
	public static void init() {}
}
