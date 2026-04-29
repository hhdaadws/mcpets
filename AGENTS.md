# MCPets Development Notes

## Repository Workflow

- `main` is reserved for syncing with upstream `Nocsy-Workshop/mcpets`.
- Feature work for the built-in Grace farming system lives on `alpha`.
- Do not split Grace farming into a separate plugin; it is implemented inside MCPets.
- Build locally with Java 21 and Maven. The usual verification command is `mvn test package`.
- The active test server plugin folder is `E:\我的世界开发\26.1.2\plugins`.

## Grace Farming Code Map

- `GraceFarmManager` owns CustomCrops initialization, active farm sessions, start/stop lifecycle, and storage resolution.
- `GraceFarmSession` owns scanning the fixed start-center area, selecting harvest/plant/water targets, moving the pet, performing one operation per cycle, and stopping with player-facing reasons.
- `GraceFarmPetControl` owns pausing MCPets' original follow AI, clearing the current MythicMobs navigation target, and restoring AI after normal Grace stop.
- `CompositeStorageAdapter` implements combined storage: pet farm backpack first, dimension-pocket bound chest second.
- `InventoryStorageAdapter` is the concrete adapter for Bukkit inventories and must fire its save/update callback on mutation.
- `PetTalentLore` appends saved farm talent lore to pet GUI icons without rolling new talents.

## Grace Farming Behavior

- `/mcpetsfarm start [petId]` uses the command executor's current block as the fixed farm center.
- The owner moving away must not move the farm center.
- While Grace is running, the pet should work around the farm center, not follow the owner.
- Target priority is harvest and replant, then plant empty pots, then water.
- Harvest output goes to the configured pet farm backpack first. If full and the pet has `dimension_pocket` plus a valid bound chest, overflow goes to the chest.
- Seeds and watering tools are searched in the same order: backpack first, bound chest second.
- If backpack is full and no usable chest exists, or both backpack and chest are full, Grace stops and tells the owner.
- Opening pet GUIs must only show already saved owned talents. It must not call `ensureRolled` or otherwise trigger random talent rolling.

## Movement Bug Memory

- `pet.stopAI()` only cancels MCPets' repeating follow scheduler.
- It does not automatically clear a MythicMobs navigation target that was already issued by `PathFindingUtils.moveTo(...)`.
- If Grace starts while the pet was already walking toward the owner, the old MythicMobs path can continue after `stopAI()`.
- Grace start must clear the current path immediately after pausing AI, using `PathFindingUtils.forceStop(...)`.
- When `GraceFarmSession` finds no farm target, it holds the pet at the fixed farm center instead of returning while preserving any old navigation target.
- Normal Grace stop should restore `pet.AI()`. Plugin shutdown should cancel sessions without restoring AI.

## Important Constraints

- Keep CustomCrops as a soft dependency.
- Do not change the rule that only pets with `dimension_pocket` can bind a chest.
- Do not change Grace scan center semantics.
- Do not add owner-distance auto-stop unless explicitly requested.
- Do not make idle Grace pets return to the owner.
