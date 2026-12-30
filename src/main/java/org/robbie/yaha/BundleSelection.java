package org.robbie.yaha;

import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.robbie.yaha.features.bundles.IotaHolderBundle;

public record BundleSelection(int selected, int containerId, int slotIndex) implements CustomPacketPayload {
    public static final Type<BundleSelection> TYPE = new Type<>(Yaha.id("bundle_select"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BundleSelection> CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, BundleSelection::selected,
        ByteBufCodecs.VAR_INT, BundleSelection::containerId,
        ByteBufCodecs.VAR_INT, BundleSelection::slotIndex,
        BundleSelection::new);
    record Highlight(AbstractContainerMenu menu, Slot slot, ItemStack bundle,
                             ItemContainerContents contents, int selected) {}

    public BundleSelection(int selected) {
        this(selected, -1, -1);
    }

    @Override
    public Type<BundleSelection> type() {
        return TYPE;
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("2").playToServer(TYPE, CODEC,
            (payload, context) -> context.enqueueWork(() -> payload.apply(context.player())));
    }

    public boolean apply(Player player) {
        var menu = player.containerMenu;
        if (menu.containerId != containerId || slotIndex < 0 || slotIndex >= menu.slots.size() || selected < 0) return false;
        var slot = menu.getSlot(slotIndex);
        var stack = slot.getItem();
        if (!(stack.getItem() instanceof IotaHolderBundle) || !slot.mayPickup(player)
            || selected >= IotaHolderBundle.getBundleOccupancy(stack)) return false;
        player.setData(Yaha.BUNDLE_HIGHLIGHT, Optional.of(new Highlight(menu, slot, stack, contents(stack), selected)));
        player.setData(Yaha.SELECTED, selected);
        return true;
    }

    public static int indexFor(Player player, Slot slot, ItemStack stack) {
        var highlight = player.getExistingDataOrNull(Yaha.BUNDLE_HIGHLIGHT);
        if (highlight == null || highlight.isEmpty()) return 0;
        var active = highlight.get();
        if (active.menu != player.containerMenu || active.slot != slot) return 0;
        if (active.bundle != stack || !active.contents.equals(contents(stack))) {
            player.removeData(Yaha.BUNDLE_HIGHLIGHT);
            return -1;
        }
        return active.selected;
    }

    private static ItemContainerContents contents(ItemStack bundle) {
        return bundle.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
    }
}
