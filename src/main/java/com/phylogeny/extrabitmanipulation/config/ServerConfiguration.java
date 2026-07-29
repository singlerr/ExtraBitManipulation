package com.phylogeny.extrabitmanipulation.config;

import com.phylogeny.extrabitmanipulation.packet.PacketThrowBit.BitBagBitSelectionMode;
import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedEnum;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;

/** Authoritative gameplay settings, synced from the server to connected clients. */
public final class ServerConfiguration extends ExtraBitManipulationConfig
{
	public Sculpting sculpting = new Sculpting();
	public ThrownBits thrownBits = new ThrownBits();

	public ServerConfiguration()
	{
		super("server", true);
	}

	public static final class Sculpting extends ConfigSection
	{
		public ValidatedBoolean placeBitsInInventory = new ValidatedBoolean(true);
		public ValidatedBoolean dropBitsInBlockSpace = new ValidatedBoolean(true);
		public ValidatedFloat bitSpawnBoxContraction = new ValidatedFloat(0.25F, 0.5F, 0.0F);
		public ValidatedBoolean dropBitsPerBlock = new ValidatedBoolean(true);
		public ValidatedBoolean dropBitsAsFullChiseledBlocks = new ValidatedBoolean(false);
	}

	public static final class ThrownBits extends ConfigSection
	{
		public ValidatedBoolean enabled = new ValidatedBoolean(true);
		public ValidatedEnum<BitBagBitSelectionMode> bitBagSelection = new ValidatedEnum<>(BitBagBitSelectionMode.RANDOM);
		public ValidatedFloat initialVelocity = new ValidatedFloat(1.5F, Float.MAX_VALUE, 0.0F);
		public ValidatedFloat initialVelocityFromBitBag = new ValidatedFloat(0.5F, Float.MAX_VALUE, 0.0F);
		public ValidatedFloat inaccuracy = new ValidatedFloat(1.0F, Float.MAX_VALUE, 0.0F);
		public ValidatedFloat inaccuracyFromBitBag = new ValidatedFloat(10.0F, Float.MAX_VALUE, 0.0F);
		public ValidatedFloat damageInflicted = new ValidatedFloat(Float.MIN_VALUE, Float.MAX_VALUE, 0.0F);
		public ValidatedFloat damageInflictedOnBlazes = new ValidatedFloat(1.0F, Float.MAX_VALUE, 0.0F);
		public ValidatedBoolean disableInflictedDamage = new ValidatedBoolean(false);
		public ValidatedBoolean disableInflictedBlazeDamage = new ValidatedBoolean(false);
		public ValidatedInt entityBurnTime = new ValidatedInt(1, Integer.MAX_VALUE, 0);
	}
}
