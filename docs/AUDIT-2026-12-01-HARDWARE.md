# Hardware diagnostics and session analytics follow-up

- Linux aggregate CPU counters exclude guest and guest_nice from the total because they are already represented in user/nice. Overflow and missing readings are rejected; an unavailable interval resets the sampling baseline.
- Speaker actions cannot overlap; confirmation is disabled during an active tone. Vibration verdicts require an actual successful platform pulse request during this screen session. These are user-confirmed outcomes, not automatic hardware-health certification.
- Session Insights includes minimum, maximum, arithmetic mean and coverage of valid real system-wide CPU readings. Unsupported or invalid values stay unavailable; no synthetic measurements are inserted.
- New JVM tests cover guest accounting, overflow, CPU statistics and missing readings. Device execution and visual acceptance remain required.

Integrated into PR #53 for a single verified Preview 13 publication. Available RAM statistics normalize saved MiB/GiB values, reject unknown units and non-finite/negative values, and report valid sample coverage. No changes to the original design references, app identity, database schema, permissions or release version.
