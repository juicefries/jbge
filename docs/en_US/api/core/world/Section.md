# Section

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/world/Section.md)

`cn.jbge.world.Section` (`@Epb(since = "0.0.4")`, **reserved placeholder**)

Reserved placeholder type for a sub-region inside a chunk. The world module has not been formally developed; currently only two constants exist.

| Constant | Description |
| --- | --- |
| `public final static int SECTION_DIAMETER` | `Region.SIZE` (from fct-util). |
| `public final static int SECTION_VOLUME` | `Region.VOLUME`. |

`Section` has no instance fields or methods and does not participate in world storage. `BlockModel.MAXIMUM_RANGE_DIAMETER` and `WorldTemplate` validation reference `SECTION_DIAMETER`.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
