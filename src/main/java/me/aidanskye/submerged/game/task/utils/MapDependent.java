package me.aidanskye.submerged.game.task.utils;

import dev.doctor4t.wathe.api.MapEffect;

import java.util.List;

public interface MapDependent {
    /**
     * The list of map effects in which this task can be generated.
     */
    List<Class<? extends MapEffect>> getWhitelistedMaps();

    /**
     * Whether this task can be generated on a specified map effect.
     */
    default boolean isMapWhitelisted(MapEffect currentMapEffect) {
        for (Class<? extends MapEffect> mapEffectClass : getWhitelistedMaps()) {
            if (mapEffectClass.isInstance(currentMapEffect)) return true;
        }
        return false;
    };
}
