package com.fancyinnovations.fancyholograms.hologram;

import com.fancyinnovations.fancyholograms.api.data.BlockHologramData;
import com.fancyinnovations.fancyholograms.api.data.DisplayHologramData;
import com.fancyinnovations.fancyholograms.api.data.ItemHologramData;
import org.bukkit.entity.Display;
import org.joml.Vector3f;

/**
 * Works out the box clients use to decide whether an item or block hologram is on screen.
 * <p>
 * A display entity whose width or height is 0 is never frustum-culled by the client, so every
 * hologram in range gets drawn even when it is behind the player. With a size set, the client checks
 * {@code x ± width/2, y .. y + height, z ± width/2}, grown by 0.5 on every side, against the view.
 * The box ignores the display's transformation, so it has to cover the whole model however it is
 * scaled, translated or turned. It can't reach more than 0.5 below the entity, so holograms whose
 * model hangs lower than that belong in the exclude list.
 */
final class HologramCulling {

    /**
     * No box: the client always draws the entity while it's in range.
     */
    static final float[] NONE = {0f, 0f};

    /**
     * Item models are centred on the entity (NONE transform) and their elements must stay within
     * -16..32, so they reach at most 1.5 blocks from it along each axis.
     */
    private static final float ITEM_REACH = 1.5f;

    /**
     * Block models start at the entity's corner, so the same element limits put them within -1..2.
     */
    private static final float BLOCK_REACH = 2f;

    private HologramCulling() {
    }

    /**
     * @param data          {@link DisplayHologramData} of the hologram.
     * @param pitch         {@link Float} pitch the entity is shown at.
     * @return {@link Float} array of width and height, {@link #NONE} for text holograms.
     */
    static float[] boxFor(DisplayHologramData data, float pitch) {
        final float reach;
        if (data instanceof ItemHologramData) {
            reach = ITEM_REACH;
        } else if (data instanceof BlockHologramData) {
            reach = BLOCK_REACH;
        } else {
            return NONE;
        }

        Vector3f scale = data.getScale();
        Vector3f translation = data.getTranslation();
        float sx = Math.abs(scale.x), sy = Math.abs(scale.y), sz = Math.abs(scale.z);

        float halfWidth;
        float height;
        Display.Billboard billboard = data.getBillboard();
        boolean turnsAboutYOnly = pitch == 0f
                && (billboard == Display.Billboard.FIXED || billboard == Display.Billboard.VERTICAL);
        if (turnsAboutYOnly) {
            // any yaw: cover the horizontal radius, the height is unaffected
            halfWidth = (float) (Math.hypot(translation.x, translation.z) + reach * Math.hypot(sx, sz));
            height = translation.y + reach * sy;
        } else {
            // pitched or facing the camera: the model can point any way, so cover a sphere
            float radius = translation.length() + reach * (float) Math.sqrt(sx * sx + sy * sy + sz * sz);
            halfWidth = radius;
            height = radius;
        }

        if (!(halfWidth > 0f) || !(height > 0f)) {
            return NONE;
        }
        return new float[]{2f * halfWidth, height};
    }

}
