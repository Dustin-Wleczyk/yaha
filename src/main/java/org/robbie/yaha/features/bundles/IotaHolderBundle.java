package org.robbie.yaha.features.bundles;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.*;
import net.minecraft.world.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemContainerContents;
import at.petrak.hexcasting.api.item.IotaHolderItem;
import at.petrak.hexcasting.api.casting.iota.*;
import java.util.*;
import java.util.function.Predicate;
public class IotaHolderBundle extends Item implements IotaHolderItem {
 public static final int MAX_COUNT=16;
 public final Predicate<Item> filter;
 public IotaHolderBundle(Properties p,Predicate<Item> filter){super(p);this.filter=filter;}
 public static java.util.stream.Stream<ItemStack> getBundledStacks(ItemStack b){return b.getOrDefault(DataComponents.CONTAINER,ItemContainerContents.EMPTY).itemCopies();}
 public static int getBundleOccupancy(ItemStack b){return (int)getBundledStacks(b).count();}
 private static void contents(ItemStack b,List<ItemStack> stacks){b.set(DataComponents.CONTAINER,ItemContainerContents.fromItems(stacks));b.set(DataComponents.CUSTOM_MODEL_DATA,new net.minecraft.world.item.component.CustomModelData(List.of(stacks.size()/16f),List.of(),List.of(),List.of()));}
 public boolean addOneToBundle(ItemStack b,ItemStack item){var a=new ArrayList<>(getBundledStacks(b).toList());if(a.size()>=16||!filter.test(item.getItem()))return false;a.addFirst(item.copyWithCount(1));contents(b,a);return true;}
 public ItemStack removeFirst(ItemStack b){return remove(b,0);}
 private ItemStack remove(ItemStack b,int i){var a=new ArrayList<>(getBundledStacks(b).toList());if(i<0||i>=a.size())return null;var out=a.remove(i);contents(b,a);return out;}
 public ItemStack removeSelected(ItemStack b,Player p){return remove(b,p.getData(org.robbie.yaha.Yaha.SELECTED));}
 public boolean dropAll(ItemStack b,Player p){var items=getBundledStacks(b).toList();if(items.isEmpty())return false;if(!p.level().isClientSide())for(var item:items)p.drop(item,true,net.minecraft.util.Prediction.SERVER_ONLY);contents(b,List.of());return true;}
 @Override public Iota readIota(ItemStack b){var items=getBundledStacks(b).toList();if(items.isEmpty())return null;var item=items.get(org.robbie.yaha.Yaha.RANDOM.nextInt(items.size()));var i=item.getItem() instanceof IotaHolderItem h?h.readIota(item):null;return i==null?new NullIota():i;}
 @Override public boolean writeable(ItemStack b){return false;}
 @Override public boolean canWrite(ItemStack b,Iota i){return false;}
 @Override public void writeDatum(ItemStack b,Iota i){}
 @Override public boolean isBarVisible(ItemStack b){return getBundleOccupancy(b)>0;}
 @Override public int getBarWidth(ItemStack b){return Math.min(13,1+12*getBundleOccupancy(b)/16);}
 @Override public int getBarColor(ItemStack b){return 0x6666ff;}
 @Override
 public boolean overrideStackedOnOther(ItemStack bundle, Slot slot, ClickAction click, Player player) {
  if (click != ClickAction.SECONDARY) return false;
  var target = slot.getItem();
  if (target.isEmpty()) {
   var first = getBundledStacks(bundle).findFirst().orElse(ItemStack.EMPTY);
   if (!first.isEmpty() && slot.safeInsert(first).isEmpty()) {
    removeFirst(bundle);
    sound(player, net.minecraft.sounds.SoundEvents.BUNDLE_REMOVE_ONE);
   }
  } else if (slot.mayPickup(player) && target.getItem().canFitInsideContainerItems() && addOneToBundle(bundle, target)) {
   target.shrink(1);
   slot.setChanged();
   sound(player, net.minecraft.sounds.SoundEvents.BUNDLE_INSERT);
  }
  return true;
 }

 @Override
 public boolean overrideOtherStackedOnMe(ItemStack bundle, ItemStack carried, Slot slot, ClickAction click,
                                         Player player, net.minecraft.world.entity.SlotAccess cursor) {
  if (click != ClickAction.SECONDARY) return false;
  if (!slot.mayPickup(player)) return true;
  if (carried.isEmpty()) {
   int selected = org.robbie.yaha.BundleSelection.indexFor(player, slot, bundle);
   if (selected < 0) return true;
   var item = getBundledStacks(bundle).skip(selected).findFirst().orElse(ItemStack.EMPTY);
   if (!item.isEmpty() && cursor.set(item)) {
    remove(bundle, selected);
    slot.setChanged();
    sound(player, net.minecraft.sounds.SoundEvents.BUNDLE_REMOVE_ONE);
   }
  } else if (addOneToBundle(bundle, carried)) {
   carried.shrink(1);
   slot.setChanged();
   sound(player, net.minecraft.sounds.SoundEvents.BUNDLE_INSERT);
  }
  return true;
 }
 @Override public InteractionResult use(net.minecraft.world.level.Level l,Player p,InteractionHand hand){if(!dropAll(p.getItemInHand(hand),p))return InteractionResult.FAIL;p.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(this));p.playSound(net.minecraft.sounds.SoundEvents.BUNDLE_DROP_CONTENTS,0.8f,0.8f+l.getRandom().nextFloat()*0.4f);return InteractionResult.SUCCESS;}
 @Override public void onDestroyed(ItemEntity e){if(e.level().isClientSide())return;for(var item:getBundledStacks(e.getItem()).toList())e.level().addFreshEntity(new ItemEntity(e.level(),e.getX(),e.getY(),e.getZ(),item));}
 private static void sound(Player p,net.minecraft.sounds.SoundEvent sound){p.playSound(sound,0.8f,0.8f+p.getRandom().nextFloat()*0.4f);}
 @Override public java.util.Optional<net.minecraft.world.inventory.tooltip.TooltipComponent> getTooltipImage(ItemStack b){return java.util.Optional.of(new IotaBundleTooltipData(getBundledStacks(b).toList()));}
 @Override public void appendHoverText(ItemStack b,Item.TooltipContext c,net.minecraft.world.item.component.TooltipDisplay display,java.util.function.Consumer<net.minecraft.network.chat.Component> out,TooltipFlag flag){out.accept(net.minecraft.network.chat.Component.translatable("item.minecraft.bundle.fullness",getBundleOccupancy(b),16).withStyle(net.minecraft.ChatFormatting.GRAY));}
}
