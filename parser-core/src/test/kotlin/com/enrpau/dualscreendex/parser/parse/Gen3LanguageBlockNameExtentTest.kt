package com.enrpau.dualscreendex.parser.parse

import com.enrpau.dualscreendex.parser.io.RomImage
import com.enrpau.dualscreendex.parser.model.TableLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class Gen3LanguageBlockNameExtentTest {
    @Test
    fun trimsThreeLanguageBlocksToOneBlockWhenBaseStatsEndAtThePeriod() {
        val bytes = rom(blocks = 3, populatedStats = PERIOD)

        assertEquals(PERIOD, resolve(bytes, PERIOD * 3))
    }

    @Test
    fun keepsTheCountWhenBlocksAreByteCopies() {
        val bytes = rom(blocks = 2, populatedStats = PERIOD, distinctBlocks = false)

        assertNull(resolve(bytes, PERIOD * 2))
    }

    @Test
    fun keepsTheCountWhenTheSentinelAlsoRecursOffThePeriod() {
        val bytes = rom(blocks = 3, populatedStats = PERIOD)
        writeName(bytes, NAMES + (PERIOD + 7) * 11, SENTINEL)

        assertNull(resolve(bytes, PERIOD * 3))
    }

    @Test
    fun keepsTheCountWhenBaseStatsValidateAcrossEveryBlock() {
        val bytes = rom(blocks = 3, populatedStats = PERIOD * 3)

        assertNull(resolve(bytes, PERIOD * 3))
    }

    @Test
    fun keepsTheCountWhenItIsNotAWholeNumberOfBlocks() {
        val bytes = rom(blocks = 3, populatedStats = PERIOD)

        assertNull(resolve(bytes, PERIOD * 3 - 1))
    }

    private fun resolve(bytes: ByteArray, count: Int): Int? = Gen3LanguageBlockNameExtent.period(
        RomImage(bytes),
        TableLayout(NAMES, count, 11),
        count,
        TableLayout(STATS, count, 28),
    )

    private fun rom(blocks: Int, populatedStats: Int, distinctBlocks: Boolean = true): ByteArray {
        val bytes = ByteArray(0x14000)
        repeat(blocks) { block ->
            writeName(bytes, NAMES + block * PERIOD * 11, SENTINEL)
            for (index in 1 until PERIOD) {
                val letter = if (distinctBlocks) block else 0
                writeName(bytes, NAMES + (block * PERIOD + index) * 11, byteArrayOf((0xBB + letter).toByte(), 0xBC.toByte(), (0xBB + index % 26).toByte()))
            }
        }
        repeat(populatedStats) { index ->
            val base = STATS + index * 28
            for (stat in 0 until 6) bytes[base + stat] = (40 + index % 50).toByte()
            bytes[base + 6] = (index % 17).toByte()
            bytes[base + 7] = ((index + 3) % 17).toByte()
        }
        return bytes
    }

    private fun writeName(bytes: ByteArray, offset: Int, text: ByteArray) {
        text.copyInto(bytes, offset)
        bytes[offset + text.size] = 0xFF.toByte()
    }

    private companion object {
        const val PERIOD = 400
        const val NAMES = 0x1000
        const val STATS = 0x8000
        val SENTINEL = ByteArray(10) { 0xAC.toByte() }
    }
}
