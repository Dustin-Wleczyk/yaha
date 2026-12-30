package org.robbie.yaha.features.trident

import org.robbie.yaha.*
import net.minecraft.core.UUIDUtil
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.entity.projectile.ProjectileUtil
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.core.particles.ItemParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.Level
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
import org.robbie.yaha.YahaUtils
import org.robbie.yaha.features.paper_plane.PaperPlaneEntity
import org.robbie.yaha.registry.YahaDamageTypes
import org.robbie.yaha.registry.YahaEntities
import org.robbie.yaha.registry.YahaSounds
import java.util.UUID
import kotlin.math.pow

const val MAX_AGE = 600
const val GRAVITY = -0.05
const val DRAG = 0.99

class TridentEntity(
    entityType: EntityType<out TridentEntity>,
    world: Level
) : Projectile(entityType, world) {
    constructor(
        world: Level,
        shooter: Entity?,
        pos: Vec3
    ) : this(YahaEntities.TRIDENT_ENTITY.get(), world) {
        this.shooter = shooter
        setPosition(pos)
    }

    val piercedEntities = hashSetOf<Int>()
    private val piercedIds = linkedSetOf<UUID>()
    private var savedAge = 0

    override fun tick() {
        super.tick()

        if (!world.isClientSide() && savedAge.toLong() + age > MAX_AGE) {
            shatter()
            return
        }

        if (velocity.lengthSqr() != 0.0) YahaUtils.pitchYawFromRotVec(velocity)?.let {
            pitch = it.first
            yaw = it.second
        }

        velocity = velocity.scale(DRAG)
        if (!isNoGravity()) velocity = velocity.add(0.0, GRAVITY, 0.0)
        setPosition(pos.add(velocity))

        while (!isRemoved) {
            val hitResult = ProjectileUtil.getHitResultOnMoveVector(this, ::canHitEntity)
            if (hitResult.type == HitResult.Type.MISS) break
            onHit(hitResult)
        }

        applyEffectsFromBlocks()
    }

    override fun onHitBlock(blockHitResult: BlockHitResult) {
        shatter()
    }

    override fun onHitEntity(entityHitResult: EntityHitResult) {
        val entity = entityHitResult.entity
        if (!piercedIds.add(entity.uuid)) return
        piercedEntities.add(entity.id)

        playSound(YahaSounds.TRIDENT_HIT.get(), 1.0f, 1.0f + 0.2f * random.nextFloat())
        spawnParticles()

        val damage = 20 - 20 * (velocity.lengthSqr() / 15 + 1).pow(-2)
        if (entity !is Projectile) {
            if(world is net.minecraft.server.level.ServerLevel) entity.hurtServer(world as net.minecraft.server.level.ServerLevel, world.damageSources().source(
                YahaDamageTypes.TRIDENT,
                this,
                shooter
            ), damage.toFloat())
        }
        entity.velocity = velocity.reverse()

        if (piercedIds.size >= 3) shatter()
    }

    private fun shatter() {
        playSound(YahaSounds.TRIDENT_SHATTER.get(), 1.0f, 1.0f + 0.2f * random.nextFloat())
        spawnParticles()
        discard()
    }

    private fun spawnParticles() {
        (world as? ServerLevel)?.let {
            val particleParam = ItemParticleOption(ParticleTypes.ITEM, net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(ItemStack(Items.AMETHYST_BLOCK, 1)))
            it.sendParticles(
                particleParam,
                x, y, z,
                8,
                0.0, 0.0, 0.0,
                0.1
            )
        }
    }

    override fun isPickable() = false
    override fun canHitEntity(entity: Entity) = super.canHitEntity(entity)
            && !piercedEntities.contains(entity.id)
            && !piercedIds.contains(entity.uuid)
            && (entity !is PaperPlaneEntity || entity.shooter != shooter)
    override fun defineSynchedData(builder:net.minecraft.network.syncher.SynchedEntityData.Builder) {}

    override fun addAdditionalSaveData(output: ValueOutput) {
        super.addAdditionalSaveData(output)
        output.store("PiercedEntities", UUIDUtil.CODEC.listOf(), piercedIds.toList())
        output.putInt("FlightAge", (savedAge.toLong() + age).coerceIn(0, Int.MAX_VALUE.toLong()).toInt())
    }

    override fun readAdditionalSaveData(input: ValueInput) {
        super.readAdditionalSaveData(input)
        piercedEntities.clear()
        piercedIds.clear()
        piercedIds.addAll(input.read("PiercedEntities", UUIDUtil.CODEC.listOf()).orElse(emptyList()).take(3))
        savedAge = input.getIntOr("FlightAge", 0).coerceAtLeast(0)
    }
}
