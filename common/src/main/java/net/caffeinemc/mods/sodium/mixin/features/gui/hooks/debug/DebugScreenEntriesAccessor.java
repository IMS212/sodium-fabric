package net.caffeinemc.mods.sodium.mixin.features.gui.hooks.debug;

import net.caffeinemc.mods.sodium.client.SodiumClientMod;
import net.caffeinemc.mods.sodium.client.gui.SodiumDebugEntry;
import net.caffeinemc.mods.sodium.client.gui.SodiumFpsPercentilesEntry;
import net.minecraft.client.gui.components.debug.DebugEntryNoop;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Mixin(DebugScreenEntries.class)
public class DebugScreenEntriesAccessor {
    @Inject(method = "bootstrap", at = @At("RETURN"))
    private static void sodium$register(Registry<DebugScreenEntry> registry, CallbackInfoReturnable<Object> cir) {
        Registry.register(registry, SodiumClientMod.SODIUM_DEBUG_ENTRY_FULL, new SodiumDebugEntry(true));
        Registry.register(registry, SodiumClientMod.SODIUM_DEBUG_ENTRY_REDUCED, new SodiumDebugEntry(false));
        Registry.register(registry, SodiumClientMod.SODIUM_DEBUG_ENTRY_BUFFER_ARENA, new DebugEntryNoop());
        Registry.register(registry, SodiumClientMod.SODIUM_FPS_PERCENTILES, new SodiumFpsPercentilesEntry());
    }
}
