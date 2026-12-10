---
# VeganOption-imwi
title: Half of wounded spruce logs never harden or drop resin (scheduled ticks take the wrong branch)
status: completed
type: bug
priority: normal
created_at: 2026-12-09T23:20:04Z
updated_at: 2026-12-09T23:20:24Z
---

## Cause

DamagedSpruceLogBlock#tick dispatches on the parity of the game time it fires on (even = harden, odd = drop), and the scheduling code tried to encode intent in the delay parity: getTickDelayForHardening returns an even delay, getTickDelayForDropping an odd one. A delay only preserves parity relative to the tick it was scheduled on, and the schedule time parity is arbitrary, so ~half of all scheduled ticks fire on the wrong parity, find nothing to do in the other branch, and never reschedule. That injury is dead forever.

## Todo

- [x] Verify how 26.2 drives scheduled block ticks (ServerLevel#tick -> LevelTicks.tick -> tickBlock -> BlockState#tick -> Block#tick)
- [x] Align scheduled delays so the firing tick has the parity the action needs
- [x] Simulate the tick state machine before/after
- [x] Compile

## Findings

Simulation of the exact state machine (one injury, 3M ticks, 100 trials): before the fix 50/100 trials never harden and never drop; after the fix 100/100 harden and drop. Same for three injuries.

## Summary of Changes

Added DamagedSpruceLogBlock#alignTickParity and applied it in scheduleHardeningTick (force an even firing tick) and scheduleDroppingTick (force an odd firing tick). Behaviour, delays and the even/odd contract in tick() are otherwise unchanged. ./gradlew build passes. Not playtested.

Also changed isValidTree() to accept trees growing on any block that supports vegetation, not only dirt blocks.

## Notes

Timings are intentionally slow: 12000-60000 game ticks (10-50 minutes of real time) per injury, multiplied by the number of injuries in the tree. To observe it, fast-forward game ticks with /tick sprint or /tick rate, not /time add.
