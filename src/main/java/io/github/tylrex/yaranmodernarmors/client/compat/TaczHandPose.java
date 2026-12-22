package io.github.tylrex.yaranmodernarmors.client.compat;

import com.tacz.guns.api.client.other.KeepingItemRenderer;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.animation.third.AnimationRenderContext;
import net.minecraft.client.player.AbstractClientPlayer;

public final class TaczHandPose {
    private TaczHandPose() {}

    // Match TaCZ's PlayerModelMixin. While swapping items the rendered gun
    // can differ from the stack in the newly selected hotbar slot.
    public static boolean usesStraightArms(AbstractClientPlayer player) {
        return AnimationRenderContext.isFirstPersonHand(player)
                && IGun.getIGunOrNull(KeepingItemRenderer.getRenderer().getCurrentItem()) != null;
    }
}
