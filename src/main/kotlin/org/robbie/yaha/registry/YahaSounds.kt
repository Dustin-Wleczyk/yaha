package org.robbie.yaha.registry
object YahaSounds {
 val SOUNDS=net.neoforged.neoforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.SOUND_EVENT,"yaha")
 private fun make(id:String)=SOUNDS.register(id,java.util.function.Supplier { net.minecraft.sounds.SoundEvent.createVariableRangeEvent(org.robbie.yaha.Yaha.id(id)) })
 val PLANE_SHATTER=make("plane_shatter")
 val ANVIL_HIT=make("anvil_hit")
 val ANVIL_SHATTER=make("anvil_shatter")
 val TRIDENT_HIT=make("trident_hit")
 val TRIDENT_SHATTER=make("trident_shatter")
 fun register(bus:net.neoforged.bus.api.IEventBus)=SOUNDS.register(bus)
}
