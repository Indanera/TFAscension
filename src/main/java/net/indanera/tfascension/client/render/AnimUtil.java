package net.indanera.tfascension.client.render;

import net.minecraft.util.Mth;

final class AnimUtil {
    private AnimUtil() {}

    static float easeOutCubic(float t) {
        t = Mth.clamp(t, 0f, 1f);
        float inv = 1f - t;
        return 1f - inv * inv * inv;
    }

    static float easeInQuad(float t) {
        t = Mth.clamp(t, 0f, 1f);
        return t * t;
    }

    static float easeInOut(float t) {
        t = Mth.clamp(t, 0f, 1f);
        return t * t * (3f - 2f * t);
    }

    static float heavySwing(float remaining) {
        if (remaining <= 0f) return 0f;
        float t = Mth.clamp(1f - remaining, 0f, 1f);
        if (t < .35f) {
            return easeOutCubic(t / .35f);
        } else if (t < .58f) {
            float k = (t - .35f) / .23f;
            return Mth.lerp(easeInQuad(k), 1f, -.45f);
        } else {
            float k = (t - .58f) / .42f;
            return Mth.lerp(easeInOut(k), -.45f, 0f);
        }
    }

    static float lungeCurve(float remaining) {
        if (remaining <= 0f) return 0f;
        float t = Mth.clamp(1f - remaining, 0f, 1f);
        if (t < .22f) {
            return Mth.lerp(easeOutCubic(t / .22f), 0f, -.38f);
        } else if (t < .45f) {
            return Mth.lerp(easeOutCubic((t - .22f) / .23f), -.38f, 1f);
        } else {
            return Mth.lerp(easeInOut((t - .45f) / .55f), 1f, 0f);
        }
    }

    static float slashCurve(float remaining) {
        if (remaining <= 0f) return 0f;
        float t = Mth.clamp(1f - remaining, 0f, 1f);
        if (t < .25f) {
            return Mth.lerp(easeOutCubic(t / .25f), 0f, -1f);
        } else if (t < .52f) {
            return Mth.lerp(easeOutCubic((t - .25f) / .27f), -1f, 1f);
        } else {
            return Mth.lerp(easeInOut((t - .52f) / .48f), 1f, 0f);
        }
    }

    static float castCurve(float remaining) {
        if (remaining <= 0f) return 0f;
        float t = Mth.clamp(1f - remaining, 0f, 1f);
        if (t < .25f) {
            return easeOutCubic(t / .25f);
        } else if (t < .55f) {
            return 1f;
        } else {
            return 1f - easeInOut((t - .55f) / .45f);
        }
    }
}
