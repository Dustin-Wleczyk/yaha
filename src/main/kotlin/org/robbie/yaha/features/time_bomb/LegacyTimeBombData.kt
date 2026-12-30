package org.robbie.yaha.features.time_bomb

import at.petrak.hexcasting.api.HexAPI
import at.petrak.hexcasting.api.casting.eval.vm.LegacyContinuationNbt
import at.petrak.hexcasting.api.casting.iota.BooleanIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.iota.ListIota
import at.petrak.hexcasting.api.casting.iota.NullIota
import at.petrak.hexcasting.api.casting.iota.Vec3Iota
import at.petrak.hexcasting.api.pigment.FrozenPigment
import com.mojang.serialization.Dynamic
import net.minecraft.SharedConstants
import net.minecraft.core.UUIDUtil
import net.minecraft.nbt.ByteTag
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.LongArrayTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag
import net.minecraft.resources.RegistryOps
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.datafix.DataFixers
import net.minecraft.util.datafix.fixes.References
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.Vec3

internal object LegacyTimeBombData {
    private const val MINECRAFT_1_20_1 = 3465

    fun readHex(hex: List<CompoundTag>, level: ServerLevel): List<Iota>? = try {
        val ops = RegistryOps.create(NbtOps.INSTANCE, level.registryAccess())
        val raw = ListTag().apply { addAll(hex) }
        val program = HexReader(ops).read(raw, 0)
        program.takeUnless { IotaType.isTooLargeToSerialize(it) }
    } catch (_: IllegalArgumentException) {
        null
    }

    fun readPigment(saved: CompoundTag, level: ServerLevel): FrozenPigment? {
        val owner = saved.read("owner", UUIDUtil.CODEC).orElse(null) ?: return null
        val old = saved.getCompound("stack").orElse(null) ?: return null
        val fixed = DataFixers.getDataFixer().update(
            References.ITEM_STACK, Dynamic<Tag>(NbtOps.INSTANCE, old), MINECRAFT_1_20_1,
            SharedConstants.getCurrentVersion().dataVersion().version()
        )
        val ops = RegistryOps.create(NbtOps.INSTANCE, level.registryAccess())
        val item = ItemStack.CODEC.parse(ops, fixed.value).result().orElse(null) ?: return null
        if (HexAPI.instance().findPigment(item, owner) == null) return null
        return FrozenPigment(item, owner)
    }

    private class HexReader(private val ops: RegistryOps<Tag>) {
        private var total = 0

        fun read(value: Tag, depth: Int): List<Iota> {
            require(depth < IotaType.MAX_SERIALIZATION_DEPTH)
            return LegacyContinuationNbt.requireList(value, "original time bomb program").map { raw ->
                require(++total < IotaType.MAX_SERIALIZATION_TOTAL && raw is CompoundTag)
                val data = requireNotNull(raw.get("hexcasting:data"))
                when (raw.getStringOr("hexcasting:type", "")) {
                    "hexcasting:pattern", "hexcasting:double" -> {
                        val old = ListTag().apply { add(raw) }
                        requireNotNull(IotaType.TYPED_CODEC.parse(ops, LegacyContinuationNbt.iotas(old).first()).result().orElse(null))
                    }
                    "hexcasting:vec3" -> Vec3Iota(vector(data))
                    "hexcasting:list" -> ListIota(read(data, depth + 1))
                    "hexcasting:boolean" -> BooleanIota(requireNotNull((data as? ByteTag)?.asBoolean()?.orElse(null)))
                    "hexcasting:null" -> NullIota()
                    else -> throw IllegalArgumentException("Unsupported original time bomb instruction")
                }
            }
        }

        private fun vector(data: Tag): Vec3 {
            val point = when (data) {
                is LongArrayTag -> {
                    val coords = data.asLongArray
                    require(coords.size == 3)
                    Vec3(Double.fromBits(coords[0]), Double.fromBits(coords[1]), Double.fromBits(coords[2]))
                }
                is CompoundTag -> Vec3(
                    data.getDoubleOr("x", Double.NaN), data.getDoubleOr("y", Double.NaN), data.getDoubleOr("z", Double.NaN)
                )
                else -> throw IllegalArgumentException("Invalid original time bomb vector")
            }
            require(point.x.isFinite() && point.y.isFinite() && point.z.isFinite())
            return point
        }
    }
}
