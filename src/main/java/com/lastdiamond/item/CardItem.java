package com.lastdiamond.item;

import com.lastdiamond.Enchants;
import com.lastdiamond.entity.ThrownCardEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

/** Метательная карта: пронзает цели насквозь и возвращается к владельцу. */
public class CardItem extends Item {
	public final float damage;

	public CardItem(Settings s, float damage) { super(s); this.damage = damage; }

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);
		if (!world.isClient) {
			ThrownCardEntity e = new ThrownCardEntity(world, player, stack.copyWithCount(1), damage,
				Enchants.level(world, Enchants.HOMING, stack), Enchants.level(world, Enchants.SHARP, stack));
			e.setVelocity(player, player.getPitch(), player.getYaw(), 0f, 1.8f, 0f);
			world.spawnEntity(e);
			stack.damage(1, player, LivingEntity.getSlotForHand(hand));
		}
		world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_SNOWBALL_THROW, SoundCategory.PLAYERS, 0.6f, 1.7f);
		player.getItemCooldownManager().set(this, 8);
		return TypedActionResult.success(stack, world.isClient());
	}

	@Override public int getEnchantability() { return 15; }

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext ctx, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable("item.lastdiamond.card.desc"));
	}
}
