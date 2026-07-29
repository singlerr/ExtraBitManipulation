package com.phylogeny.extrabitmanipulation.config;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/** Resolves old registry-name + metadata strings and current property strings. */
public final class LegacyBlockStateMigration
{
	private static final String[] WOODS = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak"};
	private static final String[] COLORS = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
			"light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};

	private LegacyBlockStateMigration()
	{
	}

	public static BlockState resolveState(String configured)
	{
		if (configured == null || configured.isBlank())
			return null;

		String value = configured.trim();
		String properties = "";
		int propertyStart = value.indexOf('[');
		if (propertyStart >= 0 && value.endsWith("]"))
		{
			properties = value.substring(propertyStart + 1, value.length() - 1).replace(',', '&');
			value = value.substring(0, propertyStart);
		}
		else
		{
			int query = value.indexOf('?');
			if (query >= 0)
			{
				properties = value.substring(query + 1);
				value = value.substring(0, query);
			}
		}

		int metadata = -1;
		int lastColon = value.lastIndexOf(':');
		if (lastColon > value.indexOf(':'))
		{
			try
			{
				metadata = Integer.parseInt(value.substring(lastColon + 1));
				value = value.substring(0, lastColon);
			}
			catch (NumberFormatException ignored)
			{
			}
		}

		LegacyId migrated = migrateId(value.toLowerCase(Locale.ROOT), metadata);
		Block block;
		try
		{
			block = BuiltInRegistries.BLOCK.getValue(Identifier.parse(migrated.id));
		}
		catch (RuntimeException error)
		{
			return null;
		}
		if (block == null || block == Blocks.AIR && !migrated.id.equals("minecraft:air"))
			return null;

		BlockState state = block.defaultBlockState();
		if (!migrated.properties.isEmpty())
			state = applyProperties(state, migrated.properties);
		if (!properties.isEmpty())
			state = applyProperties(state, properties);
		return state;
	}

	public static String toConfigString(BlockState state)
	{
		if (state == null)
			return "minecraft:air";
		Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
		if (id == null)
			return "minecraft:air";

		List<Property<?>> properties = new ArrayList<>(state.getProperties());
		properties.sort(Comparator.comparing(Property::getName));
		if (properties.isEmpty())
			return id.toString();

		StringBuilder result = new StringBuilder(id.toString()).append('[');
		for (int i = 0; i < properties.size(); i++)
		{
			if (i > 0)
				result.append(',');
			Property<?> property = properties.get(i);
			result.append(property.getName()).append('=').append(propertyValue(state, property));
		}
		return result.append(']').toString();
	}

	private static BlockState applyProperties(BlockState state, String properties)
	{
		for (String entry : properties.split("[&,]"))
		{
			String[] pair = entry.split("=", 2);
			if (pair.length != 2)
				continue;
			Property<?> property = state.getBlock().getStateDefinition().getProperty(pair[0].trim());
			if (property != null)
				state = setProperty(state, property, pair[1].trim());
		}
		return state;
	}

	private static LegacyId migrateId(String id, int metadata)
	{
		if (!id.contains(":"))
			id = "minecraft:" + id;
		if (!id.startsWith("minecraft:"))
			return new LegacyId(id, "");

		String path = id.substring("minecraft:".length());
		int meta = Math.max(metadata, 0);
		return switch (path)
		{
			case "planks" -> id(WOODS[Math.min(meta, 5)] + "_planks");
			case "wooden_slab" -> id(WOODS[Math.min(meta & 7, 5)] + "_slab", (meta & 8) != 0 ? "type=top" : "type=bottom");
			case "double_wooden_slab" -> id(WOODS[Math.min(meta & 7, 5)] + "_planks");
			case "log" -> id((meta & 3) == 1 ? "spruce_log" : (meta & 3) == 2 ? "birch_log" : (meta & 3) == 3 ? "jungle_log" : "oak_log");
			case "log2" -> id((meta & 1) == 1 ? "dark_oak_log" : "acacia_log");
			case "leaves" -> id((meta & 3) == 1 ? "spruce_leaves" : (meta & 3) == 2 ? "birch_leaves" : (meta & 3) == 3 ? "jungle_leaves" : "oak_leaves");
			case "leaves2" -> id((meta & 1) == 1 ? "dark_oak_leaves" : "acacia_leaves");
			case "wool" -> id(COLORS[Math.min(meta, 15)] + "_wool");
			case "stained_hardened_clay" -> id(COLORS[Math.min(meta, 15)] + "_terracotta");
			case "stained_glass" -> id(COLORS[Math.min(meta, 15)] + "_stained_glass");
			case "stained_glass_pane" -> id(COLORS[Math.min(meta, 15)] + "_stained_glass_pane");
			case "stonebrick" -> id(meta == 1 ? "mossy_stone_bricks" : meta == 2 ? "cracked_stone_bricks" : meta == 3 ? "chiseled_stone_bricks" : "stone_bricks");
			case "stone_slab" -> legacyStoneSlab(meta, false);
			case "double_stone_slab" -> legacyStoneSlab(meta, true);
			case "stone_slab2" -> id("red_sandstone_slab", (meta & 8) != 0 ? "type=top" : "type=bottom");
			case "double_stone_slab2" -> id("red_sandstone");
			case "red_flower" -> id(switch (meta)
			{
				case 1 -> "blue_orchid";
				case 2 -> "allium";
				case 3 -> "azure_bluet";
				case 4 -> "red_tulip";
				case 5 -> "orange_tulip";
				case 6 -> "white_tulip";
				case 7 -> "pink_tulip";
				case 8 -> "oxeye_daisy";
				default -> "poppy";
			});
			case "yellow_flower" -> id("dandelion");
			case "cobblestone_wall" -> id(meta == 1 ? "mossy_cobblestone_wall" : "cobblestone_wall");
			case "wheat" -> id("wheat", "age=" + Math.min(meta, 7));
			case "cocoa" -> id("cocoa", "age=" + Math.min(meta >> 2, 2) + "&facing=" + new String[]{"south", "west", "north", "east"}[meta & 3]);
			case "brick_block" -> id("bricks");
			case "hardened_clay" -> id("terracotta");
			case "grass_path" -> id("dirt_path");
			case "red_nether_brick" -> id("red_nether_bricks");
			case "nether_brick" -> id("nether_bricks");
			case "nether_brick_fence" -> id("nether_brick_fence");
			case "noteblock" -> id("note_block");
			case "lit_pumpkin" -> id("jack_o_lantern");
			case "golden_rail" -> id("powered_rail");
			case "reeds" -> id("sugar_cane");
			case "web" -> id("cobweb");
			case "snow_layer" -> id("snow");
			case "wooden_door" -> id("oak_door");
			case "trapdoor" -> id("oak_trapdoor");
			case "fence" -> id("oak_fence");
			case "fence_gate" -> id("oak_fence_gate");
			case "wooden_button" -> id("oak_button");
			case "wooden_pressure_plate" -> id("oak_pressure_plate");
			case "standing_sign", "wall_sign" -> id("oak_sign");
			case "standing_banner", "wall_banner" -> id("white_banner");
			case "lit_redstone_lamp" -> id("redstone_lamp", "lit=true");
			case "lit_redstone_ore" -> id("redstone_ore", "lit=true");
			case "unlit_redstone_torch" -> id("redstone_torch", "lit=false");
			case "flowing_water" -> id("water");
			case "flowing_lava" -> id("lava");
			case "melon_block" -> id("melon");
			case "silver_shulker_box" -> id("light_gray_shulker_box");
			default -> id(path);
		};
	}

	private static LegacyId legacyStoneSlab(int meta, boolean doubled)
	{
		String block = switch (meta & 7)
		{
			case 1 -> "sandstone";
			case 2 -> "oak_planks";
			case 3 -> "cobblestone";
			case 4 -> "bricks";
			case 5 -> "stone_bricks";
			case 6 -> "nether_bricks";
			case 7 -> "quartz_block";
			default -> "stone";
		};
		if (doubled || block.endsWith("planks") || block.endsWith("bricks") || block.equals("cobblestone") || block.equals("quartz_block"))
			return id(block);
		return id(block + "_slab", (meta & 8) != 0 ? "type=top" : "type=bottom");
	}

	private static LegacyId id(String path)
	{
		return id(path, "");
	}

	private static LegacyId id(String path, String properties)
	{
		return new LegacyId(path.contains(":") ? path : "minecraft:" + path, properties);
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private static BlockState setProperty(BlockState state, Property property, String value)
	{
		Optional parsed = property.getValue(value);
		return parsed.isPresent() ? state.setValue(property, (Comparable) parsed.get()) : state;
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private static String propertyValue(BlockState state, Property property)
	{
		Comparable value = state.getValue(property);
		return value instanceof StringRepresentable representable ? representable.getSerializedName() : value.toString();
	}

	private record LegacyId(String id, String properties)
	{
	}
}
