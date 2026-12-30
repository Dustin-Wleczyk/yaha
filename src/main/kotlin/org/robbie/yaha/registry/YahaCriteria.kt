package org.robbie.yaha.registry
object YahaCriteria {
 val TRIGGERS=net.neoforged.neoforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.TRIGGER_TYPE,"yaha")
 val COLLIDE_PLANES=Criterion()
 val SUSCEPTION=Criterion()
 val BOMB_DEFUSAL=Criterion()
 class Criterion:net.minecraft.advancements.triggers.SimpleCriterionTrigger<Condition>() {
 override fun codec():com.mojang.serialization.Codec<Condition> = Condition.CODEC
 fun trigger(p:net.minecraft.server.level.ServerPlayer){super.trigger(p){true}}
 }
 data class Condition(val predicate:java.util.Optional<net.minecraft.core.Holder<net.minecraft.world.level.storage.loot.predicates.LootItemCondition>>):net.minecraft.advancements.triggers.SimpleCriterionTrigger.SimpleInstance {
 override fun player()=predicate
 companion object {val CODEC:com.mojang.serialization.Codec<Condition> = com.mojang.serialization.codecs.RecordCodecBuilder.create {i->i.group(net.minecraft.world.level.storage.loot.predicates.LootItemCondition.CODEC.optionalFieldOf("player").forGetter(Condition::predicate)).apply(i,::Condition)}}
 }
 fun register(bus:net.neoforged.bus.api.IEventBus){TRIGGERS.register("collide_planes",java.util.function.Supplier{COLLIDE_PLANES});TRIGGERS.register("susception",java.util.function.Supplier{SUSCEPTION});TRIGGERS.register("bomb_defusal",java.util.function.Supplier{BOMB_DEFUSAL});TRIGGERS.register(bus)}
}
