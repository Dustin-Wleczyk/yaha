package org.robbie.yaha.features.paper_plane

import org.robbie.yaha.*
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityDimensions
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.EntityType
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.entity.projectile.ProjectileUtil
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.nbt.CompoundTag
import net.minecraft.core.particles.ItemParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.Level
import org.robbie.yaha.YahaUtils
import org.robbie.yaha.registry.YahaCriteria
import org.robbie.yaha.registry.YahaDamageTypes
import org.robbie.yaha.registry.YahaEntities
import org.robbie.yaha.registry.YahaSounds
import java.util.UUID

const val ACCELERATION = 0.1
const val DRAG = 0.9
const val MAX_AGE = 200

class PaperPlaneEntity(
    entityType: EntityType<out PaperPlaneEntity>,
    world: Level
) : Projectile(entityType, world) {
    constructor(
        world: Level,
        shooter: Entity?,
        target: Entity?,
        pos: Vec3
    ) : this(YahaEntities.PAPER_PLANE_ENTITY.get(), world) {
        this.shooter = shooter
        setTarget(target)
        setPosition(pos)

        target ?: return
        YahaUtils.pitchYawFromRotVec(target.position().subtract(pos))?.let {
            pitch = it.first
            yaw = it.second
        }
    }

    private var target: Entity? = null
    private var targetUUID: UUID? = null

    override fun tick() {
        super.tick()

        if (!world.isClientSide() && age > MAX_AGE) shatter()

        // check collision
        val hitResult = ProjectileUtil.getHitResultOnMoveVector(this, ::canHitEntity)
        if (hitResult.type != HitResult.Type.MISS) onHit(hitResult)

        // update position, rotation, and velocity
        YahaUtils.pitchYawFromRotVec(velocity)?.let {
            pitch = it.first
            yaw = it.second
        }

        setPosition(pos.add(velocity))
        val accelDirection = getTarget()?.let{
            it.eyePosition.add(it.velocity).subtract(pos)
        } ?: lookAngle
        velocity = velocity
            .add(accelDirection.normalize().scale(ACCELERATION))
            .scale(DRAG)

        applyEffectsFromBlocks() // other minecraft projectiles seem to call both onHit AND checkBlockCollision
    }

    override fun canHitEntity(entity: Entity) = super.canHitEntity(entity) && (entity !is PaperPlaneEntity || target == entity)
    override fun isPickable() = true

    override fun hurtServer(level:ServerLevel, source: DamageSource, amount: Float): Boolean {
        if (isInvulnerableToBase(source)) return false
        val entity = source.entity ?: return false

        if (!world.isClientSide()) {
            velocity = entity.lookAngle.scale(2.0)
            shooter = entity
            setTarget(null)
        }

        return true
    }

    fun getTarget(): Entity? {
        // also updates the target accordingly if it is null or removed

        target?.let {
            if (it.isRemoved) setTarget(null)
        } ?: if (targetUUID != null && world is ServerLevel) {
            setTarget((world as ServerLevel).getEntity(targetUUID!!))
        } else setTarget(null)

        return target
    }

    fun setTarget(entity: Entity?) {
        target = entity
        targetUUID = entity?.uuid
    }

    override fun onHitBlock(blockHitResult: BlockHitResult) {
        shatter()
    }

    override fun onHitEntity(entityHitResult: EntityHitResult) {
        val entity = entityHitResult.entity
        if(world is net.minecraft.server.level.ServerLevel) entity.hurtServer(world as net.minecraft.server.level.ServerLevel, world.damageSources().source(YahaDamageTypes.PAPER_PLANE, this, shooter), 6f)
        if (entity is PaperPlaneEntity && shooter is ServerPlayer)
            YahaCriteria.COLLIDE_PLANES.trigger(shooter as ServerPlayer)

        shatter()
    }

    private fun shatter() {
        (world as? ServerLevel)?.let {
            playSound(YahaSounds.PLANE_SHATTER.get(), 1.0f, 1.0f + 0.2f * random.nextFloat())
            val particleParam = ItemParticleOption(ParticleTypes.ITEM, net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(ItemStack(Items.AMETHYST_BLOCK, 1)))
            it.sendParticles(
                particleParam,
                x, y, z,
                8,
                0.0, 0.0, 0.0,
                0.1
            )
        }
        discard()
    }

    override fun addAdditionalSaveData(out:net.minecraft.world.level.storage.ValueOutput){super.addAdditionalSaveData(out);targetUUID?.let{out.store("Target",net.minecraft.core.UUIDUtil.CODEC,it)}}
    override fun readAdditionalSaveData(input:net.minecraft.world.level.storage.ValueInput){super.readAdditionalSaveData(input);targetUUID=input.read("Target",net.minecraft.core.UUIDUtil.CODEC).orElse(null);target=null}
    override fun isNoGravity() = true
    override fun defineSynchedData(builder:net.minecraft.network.syncher.SynchedEntityData.Builder) {}
}
