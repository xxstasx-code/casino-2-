package com.lastdiamond;

import com.lastdiamond.block.DebtBookBlock;
import com.lastdiamond.block.SlotMachineBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public class ModBlocks {
	public static final Block SLOT_MACHINE = reg("slot_machine", new SlotMachineBlock(
		AbstractBlock.Settings.create().mapColor(MapColor.RED).strength(3.0f).sounds(BlockSoundGroup.METAL).luminance(s -> 5)));
	public static final Block NEON_SIGN = reg("neon_sign", new Block(
		AbstractBlock.Settings.create().mapColor(MapColor.MAGENTA).strength(0.6f).sounds(BlockSoundGroup.GLASS).luminance(s -> 15)));
	public static final Block DEBT_BOOK = reg("debt_book", new DebtBookBlock(
		AbstractBlock.Settings.create().mapColor(MapColor.DARK_RED).strength(0.8f).sounds(BlockSoundGroup.WOOD).nonOpaque()));

	private static Block reg(String n, Block b) { return Registry.register(Registries.BLOCK, LastDiamond.id(n), b); }
	public static void init() {}
}
