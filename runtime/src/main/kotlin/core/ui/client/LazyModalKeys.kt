package rhx.lazy.core.ui.client

import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.Minecraft

/** Client-only access to the player's current key mappings for common modal behavior. */
internal object LazyModalKeys {
    fun isInventoryKey(
        keyCode: Int,
        scanCode: Int,
    ): Boolean =
        Minecraft
            .getInstance()
            .options
            .keyInventory
            .isActiveAndMatches(InputConstants.getKey(keyCode, scanCode))
}
