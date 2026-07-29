package com.phylogeny.extrabitmanipulation.armor.capability;

import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;

public final class ChiseledArmorTransferSelfCheck {
    private ChiseledArmorTransferSelfCheck() {}

    public static void main(String[] args) {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        ChiseledArmorSlotsHandler.TransferContainer container =
                new ChiseledArmorSlotsHandler.TransferContainer();
        require(container.transferStorage() == container.transferStorage(),
                "each player container must keep one wrapper per transfer slot");

        for (int set = 0; set < ChiseledArmorSlotsHandler.COUNT_SETS; set++) {
            for (ArmorType armorType : ArmorType.values()) {
                int slot = set * ChiseledArmorSlotsHandler.COUNT_TYPES + armorType.ordinal();
                require(ChiseledArmorSlotsHandler.SlotRules.matches(slot, armorType),
                        "every vanity set must preserve armor-slot ordering");
            }
        }
        require(!ChiseledArmorSlotsHandler.SlotRules.matches(-1, ArmorType.HELMET),
                "negative slots must be rejected");
        require(!ChiseledArmorSlotsHandler.SlotRules.matches(
                        ChiseledArmorSlotsHandler.COUNT_SLOTS_TOTAL, ArmorType.HELMET),
                "out-of-range slots must be rejected");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
