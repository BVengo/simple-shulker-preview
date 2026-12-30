// NeoForge and newer component binding require the loader-backed client probes.
//? if fabric && <26.1 {
/*package dev.bvengo.simpleshulkerpreview.compat;

import dev.bvengo.simpleshulkerpreview.validation.ContainerDataChecks;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ContainerDataTest {
    @BeforeAll
    static void initialiseVanillaItems() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void shulkerContentsRoundTripWithoutExposingStoredStacks() {
        ContainerDataChecks.verifyShulker();
    }

    @Test
    void bundleContentsUseNativeFullnessAndReturnIndependentStacks() {
        ContainerDataChecks.verifyBundle();
    }
}
*///?}
