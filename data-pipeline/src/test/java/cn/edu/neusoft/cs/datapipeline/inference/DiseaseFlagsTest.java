package cn.edu.neusoft.cs.datapipeline.inference;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DiseaseFlags inference tests")
class DiseaseFlagsTest {

    @Test
    @DisplayName("fatal flag: curedProb <= 20 returns 1")
    void fatal_lowCureRate() {
        assertEquals(1, DiseaseFlags.fatalFlag(new BigDecimal("15"), null));
    }

    @Test
    @DisplayName("fatal flag: symptom contains death keyword returns 1")
    void fatal_deathKeyword() {
        assertEquals(1, DiseaseFlags.fatalFlag(null, "可能导致死亡"));
    }

    @Test
    @DisplayName("fatal flag: normal data returns 0")
    void fatal_normal() {
        assertEquals(0, DiseaseFlags.fatalFlag(new BigDecimal("85"), "咳嗽发热"));
    }

    @Test
    @DisplayName("smoking flag: cause contains smoking keyword returns 1")
    void smoking_present() {
        assertEquals(1, DiseaseFlags.smokingFlag("长期吸烟导致"));
    }

    @Test
    @DisplayName("smoking flag: no smoking keyword returns 0")
    void smoking_absent() {
        assertEquals(0, DiseaseFlags.smokingFlag("遗传因素"));
    }

    @Test
    @DisplayName("exercise flag: prevent contains exercise keyword returns 1")
    void exercise_present() {
        assertEquals(1, DiseaseFlags.exerciseFlag("适当运动"));
    }

    @Test
    @DisplayName("infectious flag: null or blank returns 0")
    void infectious_empty() {
        assertEquals(0, DiseaseFlags.infectiousFlag(null));
        assertEquals(0, DiseaseFlags.infectiousFlag(""));
    }

    @Test
    @DisplayName("infectious flag: not infectious text returns 0")
    void infectious_notInfectious() {
        assertEquals(0, DiseaseFlags.infectiousFlag("无传染性"));
    }

    @Test
    @DisplayName("infectious flag: has content returns 1")
    void infectious_present() {
        assertEquals(1, DiseaseFlags.infectiousFlag("飞沫传播"));
    }

    @Test
    @DisplayName("chronic flag: contains chronic keyword returns 1")
    void chronic_present() {
        assertEquals(1, DiseaseFlags.chronicFlag("慢性病程"));
    }

    @Test
    @DisplayName("chronic flag: null returns 0")
    void chronic_null() {
        assertEquals(0, DiseaseFlags.chronicFlag(null));
    }
}
