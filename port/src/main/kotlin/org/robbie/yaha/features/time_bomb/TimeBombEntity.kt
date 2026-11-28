package org.robbie.yaha.features.time_bomb

import org.robbie.yaha.*
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.pigment.FrozenPigment
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.projectile.ProjectileUtil
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.nbt.CompoundTag
import net.minecraft.core.particles.ItemParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundSource
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.Level
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
import org.robbie.yaha.YahaUtils
import org.robbie.yaha.registry.YahaEntities
import org.robbie.yaha.registry.YahaItems
import kotlin.math.absoluteValue

const val DRAG = 0.9

class TimeBombEntity(
    entityType: EntityType<out TimeBombEntity>,
    world: Level
) : ThrowableItemProjectile(entityType, world) {
    constructor(
        world: Level,
        shooter: Entity?,
        hex: List<Iota>,
        media: Long,
        pigment: FrozenPigment,
        lifetime: Int,
        pos: Vec3
    ) : this(YahaEntities.TIME_BOMB_ENTITY.get(), world) {
        this.shooter = shooter
        this.hex = hex
        this.media = media
        this.pigment = pigment
        this.lifetime = lifetime
        setPosition(pos)
    }

    private var hex: List<Iota> = listOf()
    private var media: Long = 0
    var pigment = FrozenPigment.DEFAULT.get()
    private var lifetime = 0
    private var savedAge = 0
    private var originalHex: List<CompoundTag>? = null
    private var originalPigment: CompoundTag? = null

    fun getMedia() = media
    fun setMedia(value: Long) {
        media = value.coerceAtLeast(0)
    }

    override fun tick() {
        super.tick()
        if (world is ServerLevel && savedAge.toLong() + age >= lifetime) {
            explode()
            return
        }

        // check collision
        val hitResult = ProjectileUtil.getHitResultOnMoveVector(this, ::canHitEntity)
        if (hitResult.type != HitResult.Type.MISS) onHit(hitResult)

        // update position, rotation, and velocity
        YahaUtils.pitchYawFromRotVec(velocity)?.let {
            pitch = it.first
            yaw = it.second
        }
        setPosition(pos.add(velocity))
        velocity = velocity.scale(DRAG)

        applyEffectsFromBlocks() // other minecraft projectiles seem to call both onHit AND checkBlockCollision
    }

    private fun explode() {
        if (world !is ServerLevel) return

        if (hex.isNotEmpty()) {
            val env = TimeBombCastEnv(world as ServerLevel, this)

            var castingImage = CastingImage()
            val castingVM = CastingVM(castingImage, env)
            castingVM.queueExecuteAndWrapIotas(hex, world as ServerLevel)
        }

        (world as? ServerLevel)?.let {
            it.playSound(
                null,
                x, y, z,
                SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.PLAYERS,
                1.0f, 0.5f
            )
            val particleParam = ItemParticleOption(
                ParticleTypes.ITEM,
                net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(ItemStack(Items.AMETHYST_BLOCK, 1))
            )
            it.sendParticles(
                particleParam,
                x, y, z,
                16,
                0.0, 0.0, 0.0,
                0.5
            )
        }
        discard()
    }

    override fun canHitEntity(entity: Entity) = false
    override fun isPickable() = true

    override fun hurtServer(level:ServerLevel, source: DamageSource, amount: Float): Boolean {
        if (isInvulnerableToBase(source)) return false
        val entity = source.entity
        if (entity == null) return false

        if (!world.isClientSide()) {
            velocity = entity.lookAngle.scale(0.4)
        }

        return true
    }

    override fun onHitBlock(blockHitResult: BlockHitResult) {
        if (blockHitResult == null) return
        val normal = blockHitResult.direction.unitVec3
        val force = velocity.multiply(
            -normal.x.toDouble().absoluteValue,
            -normal.y.toDouble().absoluteValue,
            -normal.z.toDouble().absoluteValue
        )
        velocity = velocity.add(force.scale(1.8))
    }

    override fun addAdditionalSaveData(output: ValueOutput) {
        super.addAdditionalSaveData(output)
        val opaqueHex = originalHex
        if (opaqueHex == null) output.store("Hex", IotaType.TYPED_CODEC.listOf(), hex)
        else output.store("Hex", CompoundTag.CODEC.listOf(), opaqueHex)
        output.putLong("Media", media)
        val opaquePigment = originalPigment
        if (opaquePigment == null) output.store("Pigment", FrozenPigment.CODEC, pigment)
        else output.store("Pigment", CompoundTag.CODEC, opaquePigment)
        output.putInt("Lifetime", lifetime)
        output.putInt("SavedFuseAge", (savedAge.toLong() + age).coerceIn(0, Int.MAX_VALUE.toLong()).toInt())
    }

    override fun readAdditionalSaveData(input: ValueInput) {
        super.readAdditionalSaveData(input)
        val level = world as? ServerLevel
        val rawHex = input.read("Hex", CompoundTag.CODEC.listOf()).orElse(emptyList())
        originalHex = null
        hex = if (level != null && rawHex.any { it.contains("hexcasting:type") }) {
            LegacyTimeBombData.readHex(rawHex, level) ?: emptyList<Iota>().also { originalHex = rawHex }
        } else {
            input.read("Hex", IotaType.TYPED_CODEC.listOf()).orElse(emptyList())
        }
        media = input.getLongOr("Media", 0).coerceAtLeast(0)
        val rawPigment = input.read("Pigment", CompoundTag.CODEC).orElse(null)
        originalPigment = null
        pigment = if (level != null && rawPigment != null && rawPigment.getCompoundOrEmpty("stack").contains("Count")) {
            LegacyTimeBombData.readPigment(rawPigment, level) ?: FrozenPigment.DEFAULT.get().also { originalPigment = rawPigment }
        } else {
            input.read("Pigment", FrozenPigment.CODEC).orElseGet { FrozenPigment.DEFAULT.get() }
        }
        lifetime = input.getIntOr("Lifetime", 0)
        savedAge = input.getIntOr("SavedFuseAge", 0).coerceAtLeast(0)
    }
    override fun getDefaultItem() = YahaItems.TIME_BOMB.get()
    override fun isNoGravity() = true
}
