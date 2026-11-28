package org.robbie.yaha.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.robbie.yaha.BundleSelection;
import org.robbie.yaha.Yaha;
import org.robbie.yaha.features.bundles.IotaHolderBundle;

@EventBusSubscriber(modid = Yaha.MOD_ID, value = Dist.CLIENT)
public final class BundleInput {
    public static int selected;
    private static Slot previousSlot;
    private static ItemStack previousStack;
    private static ItemContainerContents previousContents;

    private BundleInput() {}

    private static void select(AbstractContainerScreen<?> screen, Slot slot, int index) {
        selected = index;
        var client = Minecraft.getInstance();
        if (client.player == null || client.getConnection() == null) return;
        var packet = new BundleSelection(index, screen.getMenu().containerId, slot.index);
        if (packet.apply(client.player)) client.getConnection().send(new ServerboundCustomPayloadPacket(packet));
    }

    @SubscribeEvent
    public static void scroll(ScreenEvent.MouseScrolled.Pre event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen) || event.getScrollDeltaY() == 0) return;
        var slot = updateHover(screen);
        if (slot == null) return;
        int count = IotaHolderBundle.getBundleOccupancy(slot.getItem());
        if (count == 0) return;
        select(screen, slot, Math.floorMod(selected + (event.getScrollDeltaY() < 0 ? 1 : -1), count));
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void render(ScreenEvent.Render.Pre event) {
        if (event.getScreen() instanceof AbstractContainerScreen<?> screen) updateHover(screen);
    }

    private static Slot updateHover(AbstractContainerScreen<?> screen) {
        var slot = screen.getHoveredSlot();
        var stack = slot == null ? ItemStack.EMPTY : slot.getItem();
        if (!(stack.getItem() instanceof IotaHolderBundle)) {
            selected = 0;
            previousSlot = null;
            previousStack = null;
            previousContents = null;
            return null;
        }
        var contents = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        if (slot != previousSlot || stack != previousStack || !contents.equals(previousContents)) {
            previousSlot = slot;
            previousStack = stack;
            previousContents = contents;
            select(screen, slot, 0);
        }
        return slot;
    }
}
