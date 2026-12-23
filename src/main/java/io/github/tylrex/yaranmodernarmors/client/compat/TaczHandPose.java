package io.github.tylrex.yaranmodernarmors.client.compat;

import com.tacz.guns.api.client.other.KeepingItemRenderer;
import com.tacz.guns.api.item.IGun;

public final class TaczHandPose {
    private TaczHandPose() {}

    // RenderArmEvent already identifies the first-person pass. Both TaCZ builds
    // expose the rendered stack, which can lag behind a hotbar change.
    public static boolean usesStraightArms() {
        return IGun.getIGunOrNull(KeepingItemRenderer.getRenderer().getCurrentItem()) != null;
    }
}
