package com.phylogeny.extrabitmanipulation.armor;

import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.phys.Vec3;

import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;

import java.util.ArrayList;
import java.util.List;

/**
 * Data class representing a chiseled armor piece with its bit composition
 */
public class DataChiseledArmorPiece {
    
    private ItemStack bitStack;
    private Vec3 offset;
    private Vec3 scale;
    private Vec3 rotation;
    private ItemChiseledArmor.ArmorType armorType;
    
    // Part items for each moving part
    private List<List<ArmorItem>> partItems;
    
    public DataChiseledArmorPiece() {
        this.bitStack = ItemStack.EMPTY;
        this.offset = Vec3.ZERO;
        this.scale = new Vec3(1, 1, 1);
        this.rotation = Vec3.ZERO;
        this.partItems = new ArrayList<>();
    }
    
    public DataChiseledArmorPiece(CompoundTag nbt) {
        this();
        loadFromNBT(nbt);
    }
    
    public DataChiseledArmorPiece(CompoundTag nbt, ItemChiseledArmor.ArmorType armorType) {
        this();
        this.armorType = armorType;
        loadFromNBT(nbt);
        
        // Initialize part items based on armor type
        int partCount = armorType != null ? armorType.getMovingpartCount() : 3;
        while (partItems.size() < partCount) {
            partItems.add(new ArrayList<>());
        }
    }
    
    public void loadFromNBT(CompoundTag nbt) {
        if (nbt != null) {
            if (nbt.contains("OffsetX")) {
                this.offset = new Vec3(
                    nbt.getDouble("OffsetX"),
                    nbt.getDouble("OffsetY"),
                    nbt.getDouble("OffsetZ")
                );
            }
            if (nbt.contains("ScaleX")) {
                this.scale = new Vec3(
                    nbt.getDouble("ScaleX"),
                    nbt.getDouble("ScaleY"),
                    nbt.getDouble("ScaleZ")
                );
            }
            if (nbt.contains("RotationX")) {
                this.rotation = new Vec3(
                    nbt.getDouble("RotationX"),
                    nbt.getDouble("RotationY"),
                    nbt.getDouble("RotationZ")
                );
            }
            
            // Load part items
            if (nbt.contains(NBTKeys.ARMOR_PARTS, Tag.TAG_LIST)) {
                ListTag partsList = nbt.getList(NBTKeys.ARMOR_PARTS, Tag.TAG_COMPOUND);
                for (int i = 0; i < partsList.size(); i++) {
                    CompoundTag partTag = partsList.getCompound(i);
                    List<ArmorItem> items = new ArrayList<>();
                    
                    if (partTag.contains("Items", Tag.TAG_LIST)) {
                        ListTag itemsList = partTag.getList("Items", Tag.TAG_COMPOUND);
                        for (int j = 0; j < itemsList.size(); j++) {
                            items.add(new ArmorItem(itemsList.getCompound(j)));
                        }
                    }
                    partItems.add(items);
                }
            }
        }
    }
    
    public CompoundTag toNbt() {
        CompoundTag nbt = new CompoundTag();
        saveToNBT(nbt);
        return nbt;
    }
    
    public void saveToNBT(CompoundTag nbt) {
        nbt.putDouble("OffsetX", offset.x);
        nbt.putDouble("OffsetY", offset.y);
        nbt.putDouble("OffsetZ", offset.z);
        nbt.putDouble("ScaleX", scale.x);
        nbt.putDouble("ScaleY", scale.y);
        nbt.putDouble("ScaleZ", scale.z);
        nbt.putDouble("RotationX", rotation.x);
        nbt.putDouble("RotationY", rotation.y);
        nbt.putDouble("RotationZ", rotation.z);
        
        // Save part items
        ListTag partsList = new ListTag();
        for (List<ArmorItem> items : partItems) {
            CompoundTag partTag = new CompoundTag();
            ListTag itemsList = new ListTag();
            for (ArmorItem item : items) {
                CompoundTag itemTag = new CompoundTag();
                item.saveToNBT(itemTag);
                itemsList.add(itemTag);
            }
            partTag.put("Items", itemsList);
            partsList.add(partTag);
        }
        nbt.put(NBTKeys.ARMOR_PARTS, partsList);
    }
    
    /**
     * Add an armor item to a specific part
     */
    public void addItemToPart(int partIndex, ArmorItem item) {
        while (partItems.size() <= partIndex) {
            partItems.add(new ArrayList<>());
        }
        partItems.get(partIndex).add(item);
    }
    
    /**
     * Get items for a specific part
     */
    public List<ArmorItem> getItemsForPart(int partIndex) {
        if (partIndex >= 0 && partIndex < partItems.size()) {
            return new ArrayList<>(partItems.get(partIndex));
        }
        return new ArrayList<>();
    }
    
    /**
     * Alias for getItemsForPart - used by GUI
     */
    public List<ArmorItem> getArmorItemsForPart(int partIndex) {
        return getItemsForPart(partIndex);
    }
    
    /**
     * Get armor item for a specific part at a specific index
     */
    public ArmorItem getArmorItemForPart(int partIndex, int itemIndex) {
        List<ArmorItem> items = getItemsForPart(partIndex);
        if (itemIndex >= 0 && itemIndex < items.size()) {
            return items.get(itemIndex);
        }
        return null;
    }
    
    /**
     * Get global GL operations (pre or post)
     */
    public List<GlOperation> getGlobalGlOperations(boolean pre) {
        // Return empty list for now - GL operations stored separately
        return new ArrayList<>();
    }
    
    /**
     * Get all part items
     */
    public List<List<ArmorItem>> getAllPartItems() {
        return partItems;
    }
    
    // Getters and setters
    public ItemStack getBitStack() {
        return bitStack;
    }
    
    public void setBitStack(ItemStack stack) {
        this.bitStack = stack;
    }
    
    public Vec3 getOffset() {
        return offset;
    }
    
    public void setOffset(Vec3 offset) {
        this.offset = offset;
    }
    
    public void setOffset(double x, double y, double z) {
        this.offset = new Vec3(x, y, z);
    }
    
    public Vec3 getScale() {
        return scale;
    }
    
    public void setScale(Vec3 scale) {
        this.scale = scale;
    }
    
    public void setScale(double x, double y, double z) {
        this.scale = new Vec3(x, y, z);
    }
    
    public Vec3 getRotation() {
        return rotation;
    }
    
    public void setRotation(Vec3 rotation) {
        this.rotation = rotation;
    }
    
    public void setRotation(double x, double y, double z) {
        this.rotation = new Vec3(x, y, z);
    }
    
    public ItemChiseledArmor.ArmorType getArmorType() {
        return armorType;
    }
    
    /**
     * Render this armor piece at a specific part index
     * 
     * @param pieceIndex Index of the piece/part to render
     * @param entity The entity wearing the armor
     * @param poseStack The pose stack for transformations
     * @param buffer The buffer source for rendering
     * @param packedLight The packed light value
     * @param scale The scale to render at
     */
    public void render(int pieceIndex, net.minecraft.world.entity.LivingEntity entity, 
            com.mojang.blaze3d.vertex.PoseStack poseStack, 
            net.minecraft.client.renderer.MultiBufferSource buffer, 
            int packedLight, float scale) {
        // Get items for this part
        List<ArmorItem> items = getItemsForPart(pieceIndex);
        if (items.isEmpty()) {
            return;
        }
        
        poseStack.pushPose();
        
        // Apply global pre-GL operations
        for (GlOperation op : getGlobalGlOperations(true)) {
            op.execute(poseStack);
        }
        
        // Render each armor item for this part
        // Determine if this is a right leg or foot for z-fighting adjustments
        boolean isRightLegOrFoot = (pieceIndex == 1); // Typically right limb
        for (ArmorItem item : items) {
            item.render(poseStack, buffer, entity, packedLight, scale, isRightLegOrFoot);
        }
        
        // Apply global post-GL operations
        for (GlOperation op : getGlobalGlOperations(false)) {
            op.execute(poseStack);
        }
        
        poseStack.popPose();
    }
}