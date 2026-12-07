# DualDex 1.2.6-rc.1: more GBA hacks recognized

Nine more GBA hacks now produce a catalog. Nine control hacks keep byte-identical saved output. There are no regressions and no read/parse, persistence or cross-reference errors, and all originals are unchanged.

- **Hacks whose Nintendo logo was overwritten are now detected.** A GBA header without the logo is accepted when the ARM entry branch, the fixed 0x96 byte and the header checksum all validate. This affects five hacks:
  - Septo Conquest: 0% → 99.49%
  - Order & Chaos Remastered: 0% → 94.27%
  - Let's Go Pikachu: 0% → 91.30%
  - Harvestcraft: 0% → 86.96%
  - Sors: 0% → 78.26%
- **Multi-language species tables.** Recharged Emerald (41.67% → 87.23%) and Recharged Yellow (29.17% → 83.07%) store English, French and German name blocks back to back. Their species domain is now one language block, so base stats, sprites and cross-table checks resolve.
- **pokeemerald-expansion hacks:**
  - Light and Shadow: 7.95% → 89.88%, through its custom-ordered type chart.
  - Lazarus: 8.20% → 73.61%, because disabled species families no longer break shape detection.
- **Cache.** Parser cache revision 145 rebuilds revision 144 catalogs on first open. SQLite schema 2 is unchanged.
- **Build.** The Gradle wrapper moves to 9.9.2, and the Android companion is now a library module.

Qualification: the [1.2.6 bounded qualification report](https://github.com/Darkaxt/DualScreenDex/blob/master/docs/reports/corpus/2026-12-07-release-1.2.6-qualification.md). It covers 18 inputs (9 affected and 9 controls) at the final parser source. They were compared against a v1.2.5-source runtime that reproduces the released B4 full342 rows. The released full342 baseline is retained, and the [ROM compatibility matrix](https://github.com/Darkaxt/DualScreenDex/blob/master/docs/rom-compatibility-matrix.md) still shows that v1.2.5 run.

Selected hacks still have unsupported optional domains, so selection does not mean complete ROM or gameplay compatibility. Production signing and publication remain governed by the protected GitHub release workflow. No physical-device acceptance is claimed.
