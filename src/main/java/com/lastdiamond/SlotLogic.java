package com.lastdiamond;

import com.lastdiamond.net.SpinResultS2C;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Символы: 0 алмаз, 1 вишня, 2 семёрка, 3 фишка, 4 картошка, 5 башмак. */
public class SlotLogic {
	private static final Map<UUID, Integer> LAST = new HashMap<>();

	public static int count(PlayerEntity p) {
		int n = 0;
		for (ItemStack s : p.getInventory().main) if (s.isOf(ModItems.CHIP)) n += s.getCount();
		return n;
	}

	public static boolean take(PlayerEntity p, int n) {
		if (count(p) < n) return false;
		for (ItemStack s : p.getInventory().main) {
			if (n <= 0) break;
			if (s.isOf(ModItems.CHIP)) { int d = Math.min(n, s.getCount()); s.decrement(d); n -= d; }
		}
		return true;
	}

	public static void spin(ServerPlayerEntity player, BlockPos pos) {
		World w = player.getWorld();
		if (player.squaredDistanceTo(Vec3d.ofCenter(pos)) > 64 || !w.getBlockState(pos).isOf(ModBlocks.SLOT_MACHINE)) return;
		int now = player.server.getTicks();
		Integer last = LAST.get(player.getUuid());
		if (last != null && now - last < 50) return;
		LAST.put(player.getUuid(), now);

		if (!take(player, 1)) {
			ServerPlayNetworking.send(player, new SpinResultS2C(0, 0, 0, -1, count(player)));
			return;
		}
		var r = w.random;
		int roll = r.nextInt(100), a, b, c, msg;
		if (roll < 3) { a = b = c = 0; msg = 5; give(player, new ItemStack(ModItems.CHIP, 20)); give(player, new ItemStack(Items.DIAMOND)); }
		else if (roll < 8) { a = b = c = 2; msg = 4; give(player, new ItemStack(ModItems.CHIP, 8)); }
		else if (roll < 20) { a = b = c = 3; msg = 3; give(player, new ItemStack(ModItems.CHIP, 3)); }
		else {
			// «почти джекпот»: два алмаза и что-то ещё — но приз всё равно мусорный
			if (roll < 50) { a = 0; b = 0; c = 1 + r.nextInt(5); }
			else { a = r.nextInt(6); b = r.nextInt(6); c = r.nextInt(6); if (a == b && b == c) c = (c + 1) % 6; }
			int j = r.nextInt(4);
			if (j < 2) { msg = 0; give(player, new ItemStack(Items.POTATO)); }
			else if (j == 2) { msg = 1; give(player, new ItemStack(ModItems.OLD_BOOT)); }
			else { msg = 2; give(player, new ItemStack(ModItems.RETRY_NOTE)); }
		}
		w.playSound(null, pos, msg >= 3 ? SoundEvents.ENTITY_PLAYER_LEVELUP : SoundEvents.BLOCK_NOTE_BLOCK_BASS.value(), SoundCategory.BLOCKS, 0.8f, 1f);
		ServerPlayNetworking.send(player, new SpinResultS2C(a, b, c, msg, count(player)));
	}

	private static void give(PlayerEntity p, ItemStack s) { p.getInventory().offerOrDrop(s); }
}
