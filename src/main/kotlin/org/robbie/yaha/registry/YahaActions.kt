package org.robbie.yaha.registry

import org.robbie.yaha.*
import at.petrak.hexcasting.api.casting.ActionRegistryEntry
import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.math.HexDir
import at.petrak.hexcasting.api.casting.math.HexPattern
import at.petrak.hexcasting.common.lib.hex.HexActions
import net.minecraft.core.Registry
import org.robbie.yaha.Yaha
import org.robbie.yaha.features.anvil.OpAnvil
import org.robbie.yaha.features.armor_stand.OpStandPose
import org.robbie.yaha.features.armor_stand.OpStandToggle
import org.robbie.yaha.features.armor_stand.OpStandYaw
import org.robbie.yaha.features.paper_plane.OpPaperPlane
import org.robbie.yaha.features.paper_plane.OpPaperPlaneTarget
import org.robbie.yaha.features.spells.OpPotionToItem
import org.robbie.yaha.features.spells.OpSussifyBlock
import org.robbie.yaha.features.time_bomb.OpTimeBomb
import org.robbie.yaha.features.time_bomb.OpTimeBombPos
import org.robbie.yaha.features.trident.OpTrident

object YahaActions {
    val ACTIONS=net.neoforged.neoforge.registries.DeferredRegister.create(at.petrak.hexcasting.api.HexRegistries.ACTION,"yaha")
 fun register(bus:net.neoforged.bus.api.IEventBus) {
        register("paper_plane", HexDir.NORTH_WEST, "wwqaqwwdw", OpPaperPlane)
        register("paper_plane_target", HexDir.NORTH_WEST, "wwqaqwwdedde", OpPaperPlaneTarget)
        register("time_bomb", HexDir.NORTH_WEST, "eewaqawee", OpTimeBomb)
        register("time_bomb_pos", HexDir.NORTH_WEST, "eewaqaweedd", OpTimeBombPos)
        register("anvil", HexDir.WEST, "dqdwdqdqaa", OpAnvil)
        register("trident", HexDir.SOUTH_EAST, "ddwwdaaeaa", OpTrident)

        register("sussify_block", HexDir.EAST, "eqqqeawqwqwqwqwqw", OpSussifyBlock)
        register("potion_to_item", HexDir.EAST, "dqqqqqedwda", OpPotionToItem)

        register("stand_toggle_arms", HexDir.WEST, "eddweaqadaq", OpStandToggle(OpStandToggle.Toggle.SHOW_ARMS))
        register("stand_toggle_base", HexDir.NORTH_WEST, "dawddwe", OpStandToggle(OpStandToggle.Toggle.HIDE_BASEPLATE))
        register("stand_toggle_tiny", HexDir.EAST, "adaaea", OpStandToggle(OpStandToggle.Toggle.MAKE_SMALL))
        register("stand_rotate_head", HexDir.NORTH_EAST, "edweaqadaw", OpStandPose(OpStandPose.Part.HEAD))
        register("stand_rotate_body", HexDir.NORTH_WEST, "aweaqadawd", OpStandPose(OpStandPose.Part.BODY))
        register("stand_rotate_yaw", HexDir.NORTH_EAST, "eadawddwea", OpStandYaw)
        register("stand_rotate_left_arm", HexDir.EAST, "addweaqada", OpStandPose(OpStandPose.Part.LEFT_ARM))
        register("stand_rotate_right_arm", HexDir.WEST, "eddweaqada", OpStandPose(OpStandPose.Part.RIGHT_ARM))
        register("stand_rotate_left_leg", HexDir.SOUTH_EAST, "daqadawddw", OpStandPose(OpStandPose.Part.LEFT_LEG))
        register("stand_rotate_right_leg", HexDir.SOUTH_WEST, "dwddweaqad", OpStandPose(OpStandPose.Part.RIGHT_LEG))
        ACTIONS.register(bus)
    }

    private fun register(name: String, startDir: HexDir, sig: String, action: Action) =
        ACTIONS.register(name,java.util.function.Supplier { ActionRegistryEntry(HexPattern.fromAngleString(sig,startDir),action) })
}
