package com.enrpau.dualscreendex.parser.parse

import com.enrpau.dualscreendex.parser.io.RomImage
import com.enrpau.dualscreendex.parser.model.TableLayout
import com.enrpau.dualscreendex.parser.validate.TableValidators

/**
 * Some multi-language hacks store one species-name block per language back to back, so a count
 * bounded by the next table spans every block. The species domain is one block when the slot-0
 * name recurs exactly at, and only at, multiples of one period that divides the count, the blocks
 * are not byte copies of each other, and the base-stat table validates at the period but not at
 * the full count. Anything less leaves the count unchanged.
 */
internal object Gen3LanguageBlockNameExtent {
    fun period(rom: RomImage, names: TableLayout, count: Int, baseStats: TableLayout?): Int? {
        if (baseStats == null || names.variableLength || names.valuesArePointers) return null
        val stride = names.stride ?: names.recordSize
        if (stride <= 0 || count <= 0) return null
        if (names.offset < 0 || names.offset.toLong() + count.toLong() * stride > rom.size) return null
        val sentinel = rom.slice(names.offset, names.recordSize)
        if (sentinel.all { it.toInt() == 0 }) return null
        val repeats = (1 until count).filter { index ->
            rom.slice(names.offset + index * stride, names.recordSize).contentEquals(sentinel)
        }
        val period = repeats.firstOrNull() ?: return null
        if (period < MINIMUM_PERIOD || count % period != 0) return null
        val blocks = count / period
        if (repeats != (1 until blocks).map { it * period }) return null
        val first = rom.slice(names.offset, period * stride)
        val copies = (1 until blocks).any { block ->
            rom.slice(names.offset + block * period * stride, period * stride).contentEquals(first)
        }
        if (copies) return null
        val atPeriod = TableValidators.baseStats(rom, baseStats.offset, period, baseStats.recordSize, generation = 3)
        val atCount = TableValidators.baseStats(rom, baseStats.offset, count, baseStats.recordSize, generation = 3)
        return period.takeIf { atPeriod.compatible && !atCount.compatible }
    }

    private const val MINIMUM_PERIOD = 300
}
