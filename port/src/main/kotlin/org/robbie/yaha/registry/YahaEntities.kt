package org.robbie.yaha.registry

import org.robbie.yaha.*
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.Registry
import org.robbie.yaha.Yaha
import org.robbie.yaha.features.anvil.AnvilEntity
import org.robbie.yaha.features.paper_plane.PaperPlaneEntity
import org.robbie.yaha.features.time_bomb.TimeBombEntity
import org.robbie.yaha.features.trident.TridentEntity

object YahaEntities {
 val ENTITIES=net.neoforged.neoforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,"yaha")
 private fun <T:Entity> make(id:String,w:Float,h:Float,f:EntityType.EntityFactory<T>)=ENTITIES.register(id,java.util.function.Supplier { EntityType.Builder.of(f,net.minecraft.world.entity.MobCategory.MISC).sized(w,h).build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,Yaha.id(id))) })
 val PAPER_PLANE_ENTITY=make("paper_plane",0.5f,0.5f,::PaperPlaneEntity)
 val TIME_BOMB_ENTITY=make("time_bomb",0.75f,0.75f,::TimeBombEntity)
 val ANVIL_ENTITY=make("anvil",1f,1f,::AnvilEntity)
 val TRIDENT_ENTITY=make("trident",0.5f,0.5f,::TridentEntity)
 fun register(bus:net.neoforged.bus.api.IEventBus)=ENTITIES.register(bus)
}
