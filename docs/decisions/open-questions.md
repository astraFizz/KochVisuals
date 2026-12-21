# Open questions and technical risks

These items must be resolved or explicitly accepted before the affected feature is implemented.

## Product contradictions

### OQ-001 — Offline behavior vs local Koch Account
The selected launcher behavior says that launching is blocked when offline. Koch Account is also explicitly local-only, and no server is planned. Clarify whether the launcher must require internet only for update/news checks, or whether offline game launching is genuinely blocked. Do not silently change either requirement.

### OQ-002 — Automatic Legacy Launcher installation
The launcher should offer to install Legacy Launcher if it is not found. Confirm the official distribution source and user-consent flow. Do not bundle third-party binaries without checking redistribution terms.

### OQ-003 — Java installation source
Select a reputable Java runtime distribution and verify its redistribution/licensing terms. Keep runtime downloads version-pinned and integrity-checked.

## Integration validation

### OQ-004 — Legacy Launcher 170.2 Stable launch contract
Verify supported command-line arguments and how the launcher selects an installation/profile and game directory. Confirm whether it can launch a Fabric profile prepared in the Koch Visuals-managed directory. Capture a sanitized test command and observed behavior in a compatibility report.

### OQ-005 — Fabric versions and mappings
Resolve exact Fabric Loader, Fabric API, Loom, mappings, Gradle, and Java versions for Minecraft 1.21.11 and 1.16.5 from official metadata. Pin all selected versions.

### OQ-006 — Rendering hooks
Validate world rendering, hand rendering, GUI rendering, blur, motion blur, and shader behavior independently on both versions. Sodium/Iris support is not guaranteed until tested.

### OQ-007 — Minecraft distribution and user data
The launcher should manage Koch Visuals files and prepare the user's game profile. Any Minecraft game files must come from authorized distribution channels and respect the user's account/licensing arrangements. Do not implement authentication bypasses or redistribute proprietary game assets.

## Product behavior details

### OQ-008 — FullBright implementation
Choose a version-safe visual implementation and test its effect on lighting and shader compatibility.

### OQ-009 — Kill Effect trigger
Specify which observable game event triggers the effect and how it behaves on servers. Keep it cosmetic and avoid inferring hidden server state.

### OQ-010 — Armor stand TargetHUD data
Define how to present name/health/armor/effects when the target is an armor stand and some fields are unavailable. Do not fabricate values.

### OQ-011 — Statistics meaning
Confirm whether total play time is accumulated from Koch Visuals-managed game sessions only. Proposed default: count only sessions launched and tracked by Koch Visuals Launcher.

### OQ-012 — Automatic restart
Choose a finite retry policy. Proposed safe default: one automatic retry per crash, then stop and show the log location.

### OQ-013 — Profile deletion
The approved behavior removes the profile record but preserves game files. Confirm how orphaned managed files are displayed and whether a separate manual cleanup action is needed.

## Release gate

No item above should be represented as resolved until tested or explicitly decided by the project owner. Record outcomes in docs/decisions/ and docs/testing/.


## Resolved decisions

### RD-001 — Offline launch behavior
- **Status:** Confirmed by project owner.
- When the launcher has no internet connection, it must fully block Minecraft launch, even though Koch Account data is stored locally.
- The launcher should explain that an internet connection is required and provide a retry action.
- Do not silently fall back to offline play.
