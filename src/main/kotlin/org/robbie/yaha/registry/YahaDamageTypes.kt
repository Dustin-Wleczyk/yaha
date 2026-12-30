package org.robbie.yaha.registry

import org.robbie.yaha.*
import net.minecraft.world.damagesource.DamageType
import net.minecraft.resources.ResourceKey
import org.robbie.yaha.Yaha

object YahaDamageTypes {
    val PAPER_PLANE: ResourceKey<DamageType> = ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE, Yaha.id("paper_plane"))
    val ANVIL: ResourceKey<DamageType> = ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE, Yaha.id("anvil"))
    val TRIDENT: ResourceKey<DamageType> = ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE, Yaha.id("trident"))

    fun register() {}
}
