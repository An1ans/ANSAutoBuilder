---
name: mc-1710-security-anti-dupe
description: Security and anti-duplication audit for Minecraft 1.7.10 Forge / GTNH mods - packets, permissions, claims, AE2 access, item dupes, crashes, DoS. Use when reviewing or writing server-side code of a 1.7.10 mod.
---
# MC 1.7.10 security and anti-dupe checklist

Report every finding as: severity, file:line, concrete attack steps, smallest fix. No steps = no finding.

## Packets (every IMessageHandler)
- Treat all fields as hostile. Bound every string, array, count and coordinate BEFORE allocating.
- 1.7.10 handlers run on the Netty thread: world/inventory/NBT access must be queued to the server tick.
- Check the sender: ownership, op level, dimension, distance, and that the target still exists.
- Rate-limit per player; cap chunked uploads by total bytes and time; free state on logout.
- Client-only classes must not be reachable from server code.

## Permissions
- Every world change respects claims (ServerUtilities, forge BlockEvent.PlaceEvent/BreakEvent). Reflection failure must fail closed when the claim mod is present.
- Every AE2 read/extract/craft checks the security grid (EXTRACT/CRAFT) for THAT player at time of use, not only at bind time.
- Never accept or print an ME encryption key without BUILD permission on its security terminal.
- Commands: permission level on execution and tab completion.

## Dupes
- Pay before place; refund only what was actually taken, exactly once (cancel, logout, restart, block destroyed).
- Never copy tile NBT from a schematic: allowlist keys, clamp values, overwrite id/x/y/z.
- The item charged must match the block and meta placed (no cheap item -> expensive block).
- Persisted tasks: no replay after crash (save order), no double refund.
- Containers, facades, covers, stacks with NBT, fluids: count and contents must not come from the client.

## Files and parsers
- Filenames: allowlist extensions, no path separators, stay inside the folder, no overwrite.
- Cap compressed and decompressed size, NBT depth/count, volume (multiply as long).

## Server health
- Bound per-tick work and every map/queue that players can grow. No blocking I/O on the tick.
