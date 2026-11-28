package org.robbie.yaha
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.projectile.Projectile
val Entity.world get()=level()
val Entity.pos get()=position()
val Entity.age get()=tickCount
var Entity.velocity:net.minecraft.world.phys.Vec3
 get()=deltaMovement
 set(v){deltaMovement=v}
var Entity.pitch:Float
 get()=xRot
 set(v){xRot=v}
var Entity.yaw:Float
 get()=yRot
 set(v){yRot=v}
var Projectile.shooter:Entity?
 get()=getOwner()
 set(v){setOwner(v)}
fun Entity.setPosition(v:net.minecraft.world.phys.Vec3)=setPos(v)
fun Entity.setPosition(x:Double,y:Double,z:Double)=setPos(x,y,z)
