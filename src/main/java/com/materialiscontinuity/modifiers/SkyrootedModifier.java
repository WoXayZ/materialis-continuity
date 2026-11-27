package com.materialiscontinuity.modifiers;

import java.util.ArrayList;
import java.util.List;

import com.materialiscontinuity.Materialis;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.ProcessLootModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class SkyrootedModifier extends Modifier implements ProcessLootModifierHook {

	public static final TagKey<Item> BLACKLIST = ItemTags.create(new ResourceLocation(Materialis.MOD_ID, "skyrooted_blacklist"));

	@Override
	protected void registerHooks(Builder hookBuilder) {
		hookBuilder.addHook(this, ModifierHooks.PROCESS_LOOT);
	}

	@Override
	public void processLoot(IToolStackView tool, ModifierEntry modifier, List<ItemStack> generatedLoot, LootContext context) {
		if (generatedLoot.isEmpty() || !context.hasParam(LootContextParams.BLOCK_STATE)) {
			return;
		}
		int extra = 0;
		for (int i = 0; i < modifier.getLevel(); i++) {
			if (RANDOM.nextFloat() < 0.5f) {
				extra++;
			}
		}
		if (extra <= 0) {
			return;
		}
		List<ItemStack> copy = new ArrayList<>();
		for (ItemStack stack : generatedLoot) {
			if (canDouble(stack)) {
				copy.add(stack);
			}
		}
		for (int i = 0; i < extra; i++) {
			for (ItemStack stack : copy) {
				generatedLoot.add(stack.copy());
			}
		}
	}

	private static boolean canDouble(ItemStack stack) {
		if (stack.isEmpty() || stack.is(BLACKLIST)) {
			return false;
		}
		CompoundTag tag = stack.getTag();
		if (tag != null && tag.contains("BlockEntityTag")) {
			return false;
		}
		return !stack.getCapability(ForgeCapabilities.ITEM_HANDLER).isPresent();
	}
}
