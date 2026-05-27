package com.studytrack.india.core.util

import com.studytrack.india.core.model.OemBrand
import org.junit.Assert.assertEquals
import org.junit.Test

class OemDetectionTest {

    @Test
    fun `xiaomi manufacturer is detected`() {
        assertEquals(OemBrand.XIAOMI, OemDetection.detectFrom("xiaomi", "xiaomi"))
    }

    @Test
    fun `redmi brand is mapped to xiaomi`() {
        assertEquals(OemBrand.XIAOMI, OemDetection.detectFrom("xiaomi", "redmi"))
    }

    @Test
    fun `poco brand is mapped to xiaomi`() {
        assertEquals(OemBrand.XIAOMI, OemDetection.detectFrom("xiaomi", "poco"))
    }

    @Test
    fun `samsung is detected`() {
        assertEquals(OemBrand.SAMSUNG, OemDetection.detectFrom("samsung", "samsung"))
    }

    @Test
    fun `realme is detected`() {
        assertEquals(OemBrand.REALME, OemDetection.detectFrom("realme", "realme"))
    }

    @Test
    fun `vivo is detected`() {
        assertEquals(OemBrand.VIVO, OemDetection.detectFrom("vivo", "vivo"))
    }

    @Test
    fun `iqoo brand is mapped to vivo`() {
        assertEquals(OemBrand.VIVO, OemDetection.detectFrom("vivo", "iqoo"))
    }

    @Test
    fun `oppo is detected`() {
        assertEquals(OemBrand.OPPO, OemDetection.detectFrom("oppo", "oppo"))
    }

    @Test
    fun `oneplus is detected`() {
        assertEquals(OemBrand.ONEPLUS, OemDetection.detectFrom("oneplus", "oneplus"))
    }

    @Test
    fun `motorola is detected`() {
        assertEquals(OemBrand.MOTOROLA, OemDetection.detectFrom("motorola", "motorola"))
    }

    @Test
    fun `moto brand is mapped to motorola`() {
        assertEquals(OemBrand.MOTOROLA, OemDetection.detectFrom("motorola", "moto g84"))
    }

    @Test
    fun `nothing is detected`() {
        assertEquals(OemBrand.NOTHING, OemDetection.detectFrom("nothing", "nothing"))
    }

    @Test
    fun `google pixel is detected via manufacturer`() {
        assertEquals(OemBrand.PIXEL, OemDetection.detectFrom("google", "pixel"))
    }

    @Test
    fun `tecno is detected`() {
        assertEquals(OemBrand.TECNO, OemDetection.detectFrom("tecno", "tecno"))
    }

    @Test
    fun `infinix is mapped to tecno bucket`() {
        assertEquals(OemBrand.TECNO, OemDetection.detectFrom("infinix", "infinix"))
    }

    @Test
    fun `unknown device returns UNKNOWN fallback`() {
        assertEquals(OemBrand.UNKNOWN, OemDetection.detectFrom("acme", "acme"))
    }

    @Test
    fun `empty strings return UNKNOWN`() {
        assertEquals(OemBrand.UNKNOWN, OemDetection.detectFrom("", ""))
    }

    @Test
    fun `uppercase manufacturer is normalised before matching`() {
        assertEquals(OemBrand.SAMSUNG, OemDetection.detectFrom("SAMSUNG", "SAMSUNG"))
    }
}
