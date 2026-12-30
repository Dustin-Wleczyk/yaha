package org.robbie.yaha.features.anvil

import org.robbie.yaha.*
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityDimensions
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.entity.projectile.ProjectileUtil
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.nbt.CompoundTag
import net.minecraft.core.particles.ItemParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.Level
import org.robbie.yaha.YahaUtils
import org.robbie.yaha.features.paper_plane.PaperPlaneEntity
import org.robbie.yaha.registry.YahaDamageTypes
import org.robbie.yaha.registry.YahaEntities
import org.robbie.yaha.registry.YahaSounds
import kotlin.math.pow

const val MAX_AGE = 600
const val GRAVITY = -0.04
const val DRAG = 0.98

class AnvilEntity(
    entityType: EntityType<out AnvilEntity>,
    world: Level
) : Projectile(entityType, world) {
    constructor(
        world: Level,
        shooter: Entity?,
        pos: Vec3
    ) : this(YahaEntities.ANVIL_ENTITY.get(), world) {
        this.shooter = shooter
        setPosition(pos)
    }

    private var cooldown = 2
    private var count = 3

    override fun tick() {
        super.tick()

        if (!world.isClientSide() && age > MAX_AGE) shatter()
        if (cooldown != 0) cooldown--

        YahaUtils.pitchYawFromRotVec(velocity)?.let {
            pitch = it.first
            yaw = it.second
        }
        if (!isNoGravity()) velocity = velocity.add(0.0, GRAVITY, 0.0)
        setPosition(pos.add(velocity))
        velocity = velocity.scale(DRAG)

        applyEffectsFromBlocks()
        val hitResult = ProjectileUtil.getHitResultOnMoveVector(this, ::canHitEntity)
        if (hitResult.type != HitResult.Type.MISS) onHit(hitResult)
    }

    override fun canHitEntity(entity: Entity) = super.canHitEntity(entity)
            && entity !is AnvilEntity
            && (
            entity !is PaperPlaneEntity
                    || entity.shooter != shooter
            )
    override fun isPickable() = false

    override fun onHitBlock(blockHitResult: BlockHitResult) {
        setPosition(blockHitResult.location)
        org.robbie.yaha.SpectrumHooks.crush(this)
        if (!world.isClientSide()) shatter()
    }

    override fun onHitEntity(entityHitResult: EntityHitResult) {
        val entity = entityHitResult.entity
        if (cooldown != 0) return

        playSound(YahaSounds.ANVIL_HIT.get(), 1.0f, 1.0f + 0.2f * random.nextFloat())
        spawnParticles()

        val damage = 20 - 20 * (velocity.lengthSqr() / 15 + 1).pow(-2)
        if (entity !is Projectile) {
            if(world is net.minecraft.server.level.ServerLevel) entity.hurtServer(world as net.minecraft.server.level.ServerLevel, world.damageSources().source(
                YahaDamageTypes.ANVIL,
                this,
                shooter
            ), damage.toFloat())
        }
        val entityVelocity = entity.velocity
        entity.velocity = velocity
        velocity = entityVelocity
        cooldown = 2

        count--
        if (count == 0 && !world.isClientSide()) shatter()
    }

    private fun shatter() {
        playSound(YahaSounds.ANVIL_SHATTER.get(), 0.8f, 1.0f + 0.2f * random.nextFloat())
        spawnParticles()
        discard()
    }

    private fun spawnParticles() {
        (world as? ServerLevel)?.let {
            val particleParam = ItemParticleOption(ParticleTypes.ITEM, net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(ItemStack(Items.AMETHYST_BLOCK, 1)))
            it.sendParticles(
                particleParam,
                x, y + 0.5, z,
                16,
                0.2, 0.2, 0.2,
                0.1
            )
        }
    }

    override fun addAdditionalSaveData(out:net.minecraft.world.level.storage.ValueOutput){super.addAdditionalSaveData(out);out.putInt("Count",count)}
    override fun readAdditionalSaveData(input:net.minecraft.world.level.storage.ValueInput){super.readAdditionalSaveData(input);count=input.getIntOr("Count",3)}
    override fun canCollideWith(other: Entity) = (other.canBeCollidedWith(null) || other.isPushable) && !isPassengerOfSameVehicle(other)
    override fun canBeCollidedWith(entity: Entity?) = cooldown == 0
    override fun defineSynchedData(builder:net.minecraft.network.syncher.SynchedEntityData.Builder) {}
}
