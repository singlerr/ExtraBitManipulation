package com.phylogeny.extrabitmanipulation.armor.capability;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.armor.ModelPartConcealer;
import com.phylogeny.extrabitmanipulation.client.ClientHelper;
import com.phylogeny.extrabitmanipulation.component.ChiseledArmorComponent;
import com.phylogeny.extrabitmanipulation.component.ModComponents;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * ChiseledArmorSlotsHandler - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * Cardinal Components와 통합된 Chiseled Armor 슬롯 핸들러
 */
public class ChiseledArmorSlotsHandler implements IChiseledArmorSlotsHandler {

	public static final int COUNT_TYPES = 4;
	public static final int COUNT_SETS = 4;
	public static final int COUNT_SLOTS_TOTAL = COUNT_TYPES * COUNT_SETS;

	private final List<ItemStack> stacks;
	private boolean[] syncedSlots;
	private boolean[] hasArmorSet;
	private boolean[] hasArmorType;
	private boolean hasArmor;
	private ModelPartConcealer modelPartConcealer;

	public ChiseledArmorSlotsHandler() {
		stacks = new ArrayList<>(COUNT_SLOTS_TOTAL);
		for (int i = 0; i < COUNT_SLOTS_TOTAL; i++) {
			stacks.add(ItemStack.EMPTY);
		}
		syncedSlots = new boolean[COUNT_SLOTS_TOTAL];
		hasArmorSet = new boolean[COUNT_SETS];
		hasArmorType = new boolean[COUNT_TYPES];
	}

	/**
	 * Player로부터 핸들러 가져오기
	 */
	@Nullable
	public static IChiseledArmorSlotsHandler getCapability(Player player) {
		ChiseledArmorComponent component = ModComponents.CHISELED_ARMOR.getNullable(player);
		return component != null ? component.getHandler() : null;
	}

	@Override
	public int getSlots() {
		return COUNT_SLOTS_TOTAL;
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		if (slot < 0 || slot >= COUNT_SLOTS_TOTAL) {
			return ItemStack.EMPTY;
		}
		return stacks.get(slot);
	}

	@Override
	public void setStackInSlot(int slot, ItemStack stack) {
		if (slot < 0 || slot >= COUNT_SLOTS_TOTAL) {
			return;
		}
		if (stack.isEmpty() || isItemValid(slot, stack)) {
			stacks.set(slot, stack);
			onContentsChanged(slot);
		}
	}

	@Override
	@NotNull
	public ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
		if (!isItemValid(slot, stack)) {
			return stack;
		}

		ItemStack existing = getStackInSlot(slot);
		if (!existing.isEmpty()) {
			return stack;
		}

		if (!simulate) {
			setStackInSlot(slot, stack.copy());
		}
		return ItemStack.EMPTY;
	}

	@Override
	@NotNull
	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		if (amount == 0) {
			return ItemStack.EMPTY;
		}

		ItemStack existing = getStackInSlot(slot);
		if (existing.isEmpty()) {
			return ItemStack.EMPTY;
		}

		ItemStack result = existing.copy();
		if (!simulate) {
			stacks.set(slot, ItemStack.EMPTY);
			onContentsChanged(slot);
		}
		return result;
	}

	@Override
	public int getSlotLimit(int slot) {
		return 1;
	}

	@Override
	public boolean isItemValid(int slot, ItemStack stack) {
		return ItemStackHelper.isChiseledArmorStack(stack)
				&& ((ItemChiseledArmor) stack.getItem()).armorType.ordinal() == slot % COUNT_TYPES
				&& ItemStackHelper.isChiseledArmorNotEmpty(stack);
	}

	@Override
	public void syncAllSlots(Player player) {
		// Fabric 네트워킹을 통해 슬롯 동기화
		// 클라이언트-서버 간 동기화는 Cardinal Components가 자동 처리
		// 추가적인 수동 동기화가 필요한 경우 여기서 패킷 전송
		for (int i = 0; i < COUNT_SLOTS_TOTAL; i++) {
			if (!syncedSlots[i]) {
				// Cardinal Components의 sync() 메서드가 자동으로 동기화를 처리
				// 필요시 ModComponents.CHISELED_ARMOR.sync(player) 호출
				syncedSlots[i] = true;
			}
		}
	}

	@Override
	public void markAllSlotsDirty() {
		syncedSlots = new boolean[COUNT_SLOTS_TOTAL];
	}

	@Override
	public void markSlotDirty(int index) {
		if (index >= 0 && index < COUNT_SLOTS_TOTAL) {
			syncedSlots[index] = false;
		}
	}

	@Override
	@Nullable
	public ModelPartConcealer getAndApplyModelPartConcealer(HumanoidModel<?> model) {
		return modelPartConcealer == null ? null : modelPartConcealer.copy().applyToModel(model);
	}

	@Override
	public void onContentsChanged(int slot) {
		markSlotDirty(slot);

		// 세트 갑옷 확인
		int setIndex = slot / COUNT_TYPES;
		hasArmorSet[setIndex] = false;
		int start = setIndex * COUNT_TYPES;
		for (int i = start; i < start + COUNT_TYPES; i++) {
			if (!stacks.get(i).isEmpty()) {
				hasArmorSet[setIndex] = true;
				break;
			}
		}

		// 전체 갑옷 확인
		hasArmor = false;
		for (boolean setHasArmor : hasArmorSet) {
			if (setHasArmor) {
				hasArmor = true;
				break;
			}
		}

		// 타입별 갑옷 확인
		int typeIndex = slot % COUNT_TYPES;
		hasArmorType[typeIndex] = !stacks.get(typeIndex).isEmpty();

		// ModelPartConcealer 업데이트
		ModelPartConcealer newConcealer = new ModelPartConcealer();
		for (int i = 0; i < COUNT_SLOTS_TOTAL && !newConcealer.isFull(); i++) {
			ItemStack stack = stacks.get(i);
			CompoundTag nbt = stack.getTag();
			if (nbt != null) {
				newConcealer.merge(ModelPartConcealer.loadFromNBT(nbt));
			}
		}
		this.modelPartConcealer = !newConcealer.isEmpty() ? newConcealer : null;
	}

	public static int findNextArmorSetIndex(int startIndex) {
		int indexNext = startIndex;
		do {
			indexNext = (indexNext + 1) % (COUNT_TYPES + 1);
			if (setHasArmor(indexNext)) {
				return indexNext;
			}
		} while (indexNext != startIndex);
		return -1;
	}

	public static boolean setHasArmor(int index) {
		Player player = ClientHelper.getPlayer();
		if (player == null)
			return false;

		for (ArmorType armorType : ArmorType.values()) {
			if (ItemStackHelper.isChiseledArmorStack(ItemStackHelper.getChiseledArmorStack(player, armorType.ordinal(), index))) {
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean hasArmor() {
		return hasArmor;
	}

	@Override
	public boolean hasArmorSet(int indexSet) {
		return indexSet >= 0 && indexSet < COUNT_SETS && hasArmorSet[indexSet];
	}

	@Override
	public boolean hasArmorType(int indexType) {
		return indexType >= 0 && indexType < COUNT_TYPES && hasArmorType[indexType];
	}

	// ========== NBT 저장/로드 ==========

	public void saveToNBT(CompoundTag nbt) {
		ListTag stackList = new ListTag();
		for (ItemStack stack : stacks) {
			CompoundTag stackTag = new CompoundTag();
			stack.save(stackTag);
			stackList.add(stackTag);
		}
		nbt.put("Stacks", stackList);
	}

	public void loadFromNBT(CompoundTag nbt) {
		ListTag stackList = nbt.getList("Stacks", Tag.TAG_COMPOUND);
		for (int i = 0; i < Math.min(stackList.size(), COUNT_SLOTS_TOTAL); i++) {
			stacks.set(i, ItemStack.of(stackList.getCompound(i)));
		}

		// 로드 후 상태 업데이트
		for (int i = 0; i < COUNT_SLOTS_TOTAL; i++) {
			onContentsChanged(i);
		}
	}
}