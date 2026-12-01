# Hardware diagnostics and session analytics follow-up

- Linux aggregate CPU counters exclude guest and guest_nice from the total because they are already represented in user/nice. Overflow and missing readings are rejected; an unavailable interval resets the sampling baseline.
- Speaker actions cannot overlap; confirmation is disabled during an active tone. Vibration verdicts require an actual successful platform pulse request during this screen session. These are user-confirmed outcomes, not automatic hardware-health certification.
- Session Insights includes minimum, maximum, arithmetic mean and coverage of valid real system-wide CPU readings. Unsupported or invalid values stay unavailable; no synthetic measurements are inserted.
- New JVM tests cover guest accounting, overflow, CPU statistics and missing readings. Device execution and visual acceptance remain required.

This isolated follow-up must not be merged while Preview 13 publication is pending. No changes to the original design references, app identity, database schema, permissions or release version.
