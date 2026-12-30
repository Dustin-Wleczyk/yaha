package org.robbie.yaha.registry
import net.minecraft.world.item.*
import net.minecraft.resources.ResourceKey
import net.minecraft.core.registries.Registries
import org.robbie.yaha.Yaha
import org.robbie.yaha.features.bundles.IotaHolderBundle
object YahaItems {
 val ITEMS=net.neoforged.neoforge.registries.DeferredRegister.create(Registries.ITEM,"yaha")
 private fun properties(id:String)=Item.Properties().setId(ResourceKey.create(Registries.ITEM,Yaha.id(id))).stacksTo(1)
 val TIME_BOMB=ITEMS.register("time_bomb",java.util.function.Supplier { Item(properties("time_bomb").food(net.minecraft.world.food.FoodProperties.Builder().nutrition(2).alwaysEdible().build()).rarity(Rarity.UNCOMMON)) })
 val SPINDLE=ITEMS.register("spindle",java.util.function.Supplier { IotaHolderBundle(properties("spindle")) { it is at.petrak.hexcasting.common.items.storage.ItemThoughtKnot } })
 val POUCH=ITEMS.register("pouch",java.util.function.Supplier { IotaHolderBundle(properties("pouch")) { it is at.petrak.hexcasting.common.items.storage.ItemFocus } })
 fun register(bus:net.neoforged.bus.api.IEventBus)=ITEMS.register(bus)
}
