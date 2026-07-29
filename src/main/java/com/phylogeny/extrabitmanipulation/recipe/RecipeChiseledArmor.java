package com.phylogeny.extrabitmanipulation.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import mod.chiselsandbits.items.ItemChisel;
import mod.chiselsandbits.registry.ModItems;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class RecipeChiseledArmor extends CustomRecipe
{
	private static final int MAX_BIT_COST = 16 * 16 * 16;
	private static final ThreadLocal<CraftingContext> CRAFTING_CONTEXT = new ThreadLocal<>();

	private final Item input;
	private final Item output;
	private final int bitCost;

	public RecipeChiseledArmor(Item input, Item output, int bitCost)
	{
		this.input = input;
		this.output = output;
		this.bitCost = bitCost;
	}

	@Override
	public boolean matches(CraftingInput craftingInput, Level level)
	{
		boolean foundInput = false;
		boolean foundChisel = false;
		for (int i = 0; i < craftingInput.size(); i++)
		{
			ItemStack stack = craftingInput.getItem(i);
			if (stack.isEmpty())
				continue;
			if (!foundInput && stack.getItem() == input)
				foundInput = true;
			else if (!foundChisel && stack.getItem() instanceof ItemChisel)
				foundChisel = true;
			else
				return false;
		}
		return foundInput && foundChisel;
	}

	@Override
	public ItemStack assemble(CraftingInput craftingInput)
	{
		return matches(craftingInput, null) ? new ItemStack(output) : ItemStack.EMPTY;
	}

	@Override
	public NonNullList<ItemStack> getRemainingItems(CraftingInput craftingInput)
	{
		NonNullList<ItemStack> remaining = NonNullList.withSize(craftingInput.size(), ItemStack.EMPTY);
		for (int i = 0; i < craftingInput.size(); i++)
		{
			ItemStack stack = craftingInput.getItem(i);
			if (stack.getItem() instanceof ItemChisel)
			{
				ItemStack chisel = stack.copyWithCount(1);
				damageChisel(chisel, bitCost);
				remaining.set(i, chisel);
				break;
			}
		}
		return remaining;
	}

	static void damageChisel(ItemStack chisel, int amount)
	{
		CraftingContext context = CRAFTING_CONTEXT.get();
		if (context != null)
		{
			ServerPlayer player = context.player != null && !context.player.hasInfiniteMaterials()
					? context.player : null;
			chisel.hurtAndBreak(amount, context.level, player, ignored -> {});
			return;
		}

		// ponytail: callers without a server level get deterministic damage; add their level context if enchanted automation needs it.
		chisel.setDamageValue(nextDamage(chisel.getDamageValue(), amount));
		if (chisel.isBroken())
			chisel.shrink(1);
	}

	static int nextDamage(int currentDamage, int amount)
	{
		return (int) Math.min(Integer.MAX_VALUE, (long) currentDamage + amount);
	}

	public static void beginCrafting(ServerLevel level, @Nullable ServerPlayer player)
	{
		CRAFTING_CONTEXT.set(new CraftingContext(level, player));
	}

	public static void endCrafting()
	{
		CRAFTING_CONTEXT.remove();
	}

	@Override
	public boolean isSpecial()
	{
		return false;
	}

	@Override
	public boolean showNotification()
	{
		return true;
	}

	@Override
	public PlacementInfo placementInfo()
	{
		return PlacementInfo.create(List.of(Ingredient.of(input), chiselIngredient()));
	}

	@Override
	public List<RecipeDisplay> display()
	{
		return List.of(new ShapelessCraftingRecipeDisplay(
				List.of(Ingredient.of(input).display(), chiselIngredient().display()),
				new SlotDisplay.ItemSlotDisplay(output),
				new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)));
	}

	private static Ingredient chiselIngredient()
	{
		return Ingredient.of(ModItems.ITEM_CHISEL_STONE.get(), ModItems.ITEM_CHISEL_IRON.get(),
				ModItems.ITEM_CHISEL_GOLD.get(), ModItems.ITEM_CHISEL_DIAMOND.get(),
				ModItems.ITEM_CHISEL_NETHERITE.get());
	}

	@Override
	public RecipeSerializer<RecipeChiseledArmor> getSerializer()
	{
		return serializer();
	}

	public static RecipeSerializer<RecipeChiseledArmor> serializer()
	{
		return Serialization.SERIALIZER;
	}

	private static final class Serialization
	{
		private static final MapCodec<RecipeChiseledArmor> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				BuiltInRegistries.ITEM.byNameCodec().fieldOf("input").forGetter(recipe -> recipe.input),
				BuiltInRegistries.ITEM.byNameCodec().fieldOf("output").forGetter(recipe -> recipe.output),
				Codec.intRange(1, MAX_BIT_COST).fieldOf("bit_cost").forGetter(recipe -> recipe.bitCost))
				.apply(instance, RecipeChiseledArmor::new));
		private static final StreamCodec<RegistryFriendlyByteBuf, RecipeChiseledArmor> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.registry(Registries.ITEM), recipe -> recipe.input,
				ByteBufCodecs.registry(Registries.ITEM), recipe -> recipe.output,
				ByteBufCodecs.VAR_INT, recipe -> recipe.bitCost,
				RecipeChiseledArmor::new);
		private static final RecipeSerializer<RecipeChiseledArmor> SERIALIZER =
				new RecipeSerializer<>(CODEC, STREAM_CODEC);
	}

	private record CraftingContext(ServerLevel level, @Nullable ServerPlayer player) {}
}
