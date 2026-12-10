package com.astral.asttweaks.feature.autorestock;

import com.astral.asttweaks.ASTTweaks;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Dynamic;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Optional;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.RegistryOps;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.item.ItemStack;

/**
 * 設定に保存するアイテムの付加データ（AutoRestockEntry.nbt）の読み書き。
 * 26.1 以降はデータコンポーネントの差分（DataComponentPatch）を文字列にする。
 */
final class AutoRestockItemData {
    // Data version of Minecraft 1.19.4, which the previous builds of this mod targeted
    private static final int LEGACY_DATA_VERSION = 3337;

    private static boolean legacyEntriesMigrated = false;
    private static WeakReference<RegistryAccess> canonicalizedFor = new WeakReference<>(null);

    private AutoRestockItemData() {}

    /** stack の付加データ（耐久値を除く）を保存用の文字列にする。無ければ空文字 */
    static String encode(ItemStack stack) {
        DataComponentPatch patch = stack.getComponentsPatch().forget(type -> type == DataComponents.DAMAGE);
        if (patch.isEmpty()) {
            return "";
        }
        return DataComponentPatch.CODEC.encodeStart(registryOps(), patch).result()
                .map(Tag::toString)
                .orElse("");
    }

    /** 保存した文字列を stack に適用する。解釈できなければ false */
    static boolean apply(ItemStack stack, String data) {
        try {
            Tag tag = TagParser.parseCompoundFully(data);
            Optional<DataComponentPatch> patch = DataComponentPatch.CODEC.parse(registryOps(), tag).result();
            if (patch.isEmpty()) {
                return false;
            }
            stack.applyComponents(patch.get());
            return true;
        } catch (CommandSyntaxException e) {
            return false;
        }
    }

    /**
     * 保存済みのエントリを今の形式に直す。変更があれば true。
     * 1.19.4 版が保存した NBT の移行は起動後 1 回、表記の正規化はワールドのレジストリが変わるたびに行う。
     */
    static boolean upgrade(List<AutoRestockEntry> entries) {
        boolean changed = false;
        if (!legacyEntriesMigrated) {
            legacyEntriesMigrated = true;
            changed |= migrateLegacyEntries(entries);
        }
        Minecraft client = Minecraft.getInstance();
        if (client.level != null && canonicalizedFor.get() != client.level.registryAccess()) {
            canonicalizedFor = new WeakReference<>(client.level.registryAccess());
            changed |= canonicalizeEntries(entries);
        }
        return changed;
    }

    /**
     * Entries saved by the 1.19.4 builds hold the item's raw NBT ("tag"). Runs them through
     * the vanilla DataFixer to get the data-component form this version stores.
     */
    private static boolean migrateLegacyEntries(List<AutoRestockEntry> entries) {
        boolean changed = false;
        for (AutoRestockEntry entry : entries) {
            if (entry == null || entry.itemId == null || entry.nbt == null || entry.nbt.isBlank()) {
                continue;
            }
            CompoundTag legacyTag;
            try {
                legacyTag = TagParser.parseCompoundFully(entry.nbt);
            } catch (CommandSyntaxException e) {
                continue;
            }
            if (!isLegacyItemTag(legacyTag)) {
                continue;
            }

            CompoundTag legacyStack = new CompoundTag();
            legacyStack.putString("id", entry.itemId);
            legacyStack.putByte("Count", (byte) 1);
            legacyStack.put("tag", legacyTag);
            try {
                Dynamic<Tag> fixed = DataFixers.getDataFixer().update(References.ITEM_STACK,
                        new Dynamic<>(NbtOps.INSTANCE, legacyStack),
                        LEGACY_DATA_VERSION, SharedConstants.getCurrentVersion().dataVersion().version());
                if (!(fixed.getValue() instanceof CompoundTag stack)) {
                    continue;
                }
                CompoundTag components = stack.getCompoundOrEmpty("components").copy();
                components.remove("minecraft:damage");
                entry.itemId = stack.getStringOr("id", entry.itemId);
                entry.nbt = components.isEmpty() ? "" : components.toString();
                changed = true;
                ASTTweaks.LOGGER.info("Auto Restock: migrated 1.19.4 entry {} to {}", legacyStack, entry.nbt);
            } catch (RuntimeException e) {
                ASTTweaks.LOGGER.warn("Auto Restock: failed to migrate 1.19.4 entry {}", legacyStack, e);
            }
        }
        return changed;
    }

    // Component patch keys are namespaced ("minecraft:enchantments", "!minecraft:food");
    // 1.19.4 item NBT keys are not ("Enchantments", "display").
    private static boolean isLegacyItemTag(CompoundTag tag) {
        for (String key : tag.keySet()) {
            if (key.indexOf(':') < 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * Re-encodes stored patches the same way {@link #encode} does, so entries coming from
     * the DataFixer (or older codec versions) keep matching. Needs the world's registries.
     */
    private static boolean canonicalizeEntries(List<AutoRestockEntry> entries) {
        boolean changed = false;
        for (AutoRestockEntry entry : entries) {
            if (entry == null || entry.nbt == null || entry.nbt.isBlank()) {
                continue;
            }
            ItemStack stack = AutoRestockConfig.parseConfiguredStack(entry);
            if (stack == null) {
                continue;
            }
            String canonical = encode(stack);
            if (!canonical.equals(entry.nbt)) {
                entry.nbt = canonical;
                changed = true;
            }
        }
        return changed;
    }

    private static RegistryOps<Tag> registryOps() {
        return AutoRestockConfig.getDefaultRegistryLookup().createSerializationContext(NbtOps.INSTANCE);
    }
}
