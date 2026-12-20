package com.lastdiamond;

import com.lastdiamond.entity.PrisonerEntity;
import com.lastdiamond.net.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.function.Consumer;

public class LastDiamond implements ModInitializer {
	public static final String ID = "lastdiamond";
	/** Заполняется клиентом: открывает экран автомата. */
	public static Consumer<BlockPos> slotOpener = null;

	public static Identifier id(String p) { return Identifier.of(ID, p); }

	@Override
	public void onInitialize() {
		ModBlocks.init();
		ModEntities.init();
		ModItems.init();
		ModGroup.init();

		PayloadTypeRegistry.playC2S().register(SpinC2S.ID, SpinC2S.CODEC);
		PayloadTypeRegistry.playC2S().register(SetTaskC2S.ID, SetTaskC2S.CODEC);
		PayloadTypeRegistry.playS2C().register(SpinResultS2C.ID, SpinResultS2C.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(SpinC2S.ID, (p, ctx) -> SlotLogic.spin(ctx.player(), p.pos()));
		ServerPlayNetworking.registerGlobalReceiver(SetTaskC2S.ID, (p, ctx) -> {
			Entity e = ctx.player().getWorld().getEntityById(p.entityId());
			if (e instanceof PrisonerEntity pr && pr.isOwnedBy(ctx.player()) && pr.distanceTo(ctx.player()) < 96) {
				if (p.task() == 4) pr.recall(ctx.player());
				else pr.setTask(p.task());
			}
		});
	}
}
