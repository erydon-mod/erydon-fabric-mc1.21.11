package com.oliver.erydon;

import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ErydonRenderLayerTest {
    @Test void glazingAndLampsUseTranslucentTerrain() {
        for (String id : List.of("glazing_framed_crystal_slope_vertical", "glazing_bronze_block",
                "borealis_diaphanes", "gelastrum_diaphanes_light_pendant", "aganite_brazier",
                "aganite_oil_burner", "latmion_light_modern", "kelastrion_light_wall")) {
            assertTrue(ErydonClient.translucent(id), id);
        }
    }

    @Test void windowsIncludeAllFinishesAndCasementsWithoutChangingTheSurround() {
        for (String form : List.of("arch", "french_georgian", "gothic", "modern", "romanesque", "byzantine")) {
            assertTrue(ErydonClient.translucent("aganite_window_" + form), form);
            assertTrue(ErydonClient.translucent("porphyros_ashlar_window_" + form), form);
        }
        for (String stone : List.of("aganite_surround_romanesque", "aganite_column_square",
                "aganite_alcove_gothic", "aganite_arch_layer_modern", "aganite_block")) {
            assertFalse(ErydonClient.translucent(stone), stone);
        }
    }
}
