package com.phylogeny.extrabitmanipulation.init;

import java.util.Locale;
import java.util.function.BooleanSupplier;

import com.mojang.blaze3d.platform.InputConstants;
import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.reference.Reference;
import mod.chiselsandbits.api.ItemType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public enum KeyBindingsExtraBitManipulation
{
	EDIT_DESIGN("design", InputConstants.KEY_R)
	{
		@Override
		public boolean isActive()
		{
			return ItemStackHelper.isDesignStack(getHeldItemMainhandSafe());
		}
	},

	THROW_BIT("throw.bit", InputConstants.KEY_R)
	{
		@Override
		public boolean isActive()
		{
			return ChiselsAndBitsAPIAccess.apiInstance != null
					&& ChiselsAndBitsAPIAccess.apiInstance.getItemType(getHeldItemMainhandSafe()) == ItemType.CHISELED_BIT;
		}
	},

	THROW_BIT_BIT_BAG("throw.bit.bitbag", InputConstants.KEY_R)
	{
		@Override
		public boolean isActive()
		{
			return ChiselsAndBitsAPIAccess.apiInstance != null
					&& ChiselsAndBitsAPIAccess.apiInstance.getItemType(getHeldItemMainhandSafe()) == ItemType.BIT_BAG;
		}
	},

	OPEN_CHISELED_ARMOR_GUI("chiseledarmor", InputConstants.KEY_G),
	OPEN_CHISELED_ARMOR_SLOTS_GUI("chiseledarmor.slots", InputConstants.KEY_H),

	OPEN_BIT_MAPPING_GUI("bitmapping", InputConstants.KEY_R)
	{
		@Override
		public boolean isActive()
		{
			return ItemStackHelper.isModelingToolStack(getHeldItemMainhandSafe());
		}
	},

	SHIFT("Shift", InputConstants.UNKNOWN.getValue(), () -> Minecraft.getInstance().hasShiftDown())
	{
		@Override
		public boolean isActive()
		{
			ItemStack stack = getHeldItemMainhandSafe();
			return ItemStackHelper.isSculptingToolStack(stack) || ItemStackHelper.isModelingToolStack(stack)
					|| ItemStackHelper.isBitWrenchStack(stack);
		}
	},

	CONTROL("Control", InputConstants.UNKNOWN.getValue(), () -> Minecraft.getInstance().hasControlDown())
	{
		@Override
		public boolean isActive()
		{
			ItemStack stack = getHeldItemMainhandSafe();
			return ItemStackHelper.isSculptingToolStack(stack) || ItemStackHelper.isModelingToolStack(stack)
					|| ItemStackHelper.isChiseledArmorStack(stack);
		}
	},

	ALT("Alt", InputConstants.KEY_X, () -> Minecraft.getInstance().hasAltDown())
	{
		@Override
		public boolean isActive()
		{
			ItemStack stack = getHeldItemMainhandSafe();
			return ItemStackHelper.isSculptingToolStack(stack) || ItemStackHelper.isChiseledArmorStack(stack);
		}
	};

	private final KeyMapping keyBinding;
	private final String description;
	private final BooleanSupplier unboundFallback;
	private static boolean initialized;

	KeyBindingsExtraBitManipulation(String description, int defaultKeyCode)
	{
		this(description, defaultKeyCode, () -> false);
	}

	KeyBindingsExtraBitManipulation(String description, int defaultKeyCode, BooleanSupplier unboundFallback)
	{
		this.description = description;
		this.unboundFallback = unboundFallback;
		this.keyBinding = new KeyMapping("keybinding." + Reference.MOD_ID + "." + description.toLowerCase(Locale.ROOT),
				InputConstants.Type.KEYSYM, defaultKeyCode, CategoryHolder.CATEGORY);
	}

	public boolean isKeyDown()
	{
		return isActive() && (keyBinding.isUnbound() ? unboundFallback.getAsBoolean() : keyBinding.isDown());
	}

	public boolean isActive()
	{
		return true;
	}

	public static void init()
	{
		if (initialized)
			return;

		initialized = true;
		for (KeyBindingsExtraBitManipulation binding : values())
			KeyMappingHelper.registerKeyMapping(binding.keyBinding);
	}

	public String getText()
	{
		return keyBinding.isDefault() ? description.toUpperCase(Locale.ROOT)
				: "[" + keyBinding.getTranslatedKeyMessage().getString() + "]";
	}

	public KeyMapping getKeyBinding()
	{
		return keyBinding;
	}

	private static ItemStack getHeldItemMainhandSafe()
	{
		Minecraft minecraft = Minecraft.getInstance();
		return minecraft.player == null ? ItemStack.EMPTY : minecraft.player.getMainHandItem();
	}

	private static final class CategoryHolder
	{
		private static final KeyMapping.Category CATEGORY =
				KeyMapping.Category.register(ExtraBitManipulation.id("general"));
	}
}
