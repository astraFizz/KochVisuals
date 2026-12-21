# Koch Visuals — consolidated requirements

**Status:** approved product scope; technical implementation details remain subject to verification.  
**Primary game target:** Minecraft Java Edition 1.21.11 + Fabric.  
**Secondary game target:** Minecraft Java Edition 1.16.5 + Fabric.  
**Launcher target:** Windows 10/11 x64.

## 1. Product goals and boundaries

Koch Visuals is a visual-focused Minecraft client with a separate Windows launcher. Its focus is visual customization, HUD, interface polish, and quality of life.

- No cheat functionality is in scope.
- Do not silently add automation or gameplay advantages.
- AutoTotem is excluded from the initial scope pending separate review and approval.
- The user uses Legacy Launcher. Do not make Microsoft account authentication a requirement for Koch Account.
- Koch Account is a separate local application account, not a Minecraft account.
- Do not implement license circumvention or claim that a local account grants Minecraft ownership or authorization.

## 2. Supported game versions

1. Minecraft 1.21.11 is the first development and release target.
2. Minecraft 1.16.5 is the second target.
3. Both use Fabric.
4. Keep shared client logic in a common core and isolate version-specific game integration in adapters.
5. Sodium and Iris compatibility must be tested separately for each supported game version. Do not claim compatibility before tests pass.

## 3. Approved module inventory

### Visuals and world
- TargetHUD
- Particles
- ChinaHat
- JumpCircles
- Trails
- Animations (item animations only)
- CustomFog
- HitParticles
- MotionBlur
- Blur
- FullBright
- Handposition
- ItemPhysics
- Kill Effect
- CustomNametags
- Potion Highlight

### HUD
- ArmorHUD
- PotionHUD
- ArrayList
- Watermark
- TotemCounter

**Keystrokes is explicitly excluded**: do not implement it, register it, or show it in settings.

### Separately discussed / not approved for initial implementation
- AutoTotem: research and seek separate approval.
- Other automation features such as AutoSprint, AutoTool, AutoGG, ArmorSwap: do not add unless separately approved.

## 4. Module behavior

### TargetHUD
- Targets only players and armor stands.
- Shows name, numeric health, armor and armor durability, and potion effects.
- Appears when looking at a supported target; after an attack it remains visible for a configurable duration.
- Configurable target priority: crosshair target, last attacked, nearest.
- Multiple built-in styles and configurable element visibility, position, and size.
- No health bar, head/skin, held item, or distance display in the approved scope.

### Handposition
- Independent right- and left-hand settings.
- Position, X/Y/Z rotation, scale, animations, and presets.
- Multiple hit-animation variants with speed and smoothness controls.
- User presets can be created and saved independently for each hand.

### Particles
- Built-in 2D, glow, shader-based, and 3D/volumetric styles where technically feasible.
- Configure color, size, speed, count, lifetime, and opacity.
- Events: hits, movement, jumping, falling, and landing.
- HitParticles has independent type, color, size, count, and animation settings.
- JumpCircles appear on jump and landing.
- Trails follow only the local player.
- Configurable particle cap and automatic performance optimization.

### Other visual modules
- ChinaHat: color, size, opacity.
- CustomFog: color, density, distance.
- FullBright: brightness level.
- MotionBlur: strength, smoothness, duration.
- Blur: separate settings for different windows/panels.
- Animations: item animations only.
- ItemPhysics: visual-only item drop, tilt, rotation, and multiple styles; must not change actual game physics or item behavior.
- Kill Effect: effect library and color, size, animation controls.
- CustomNametags: modified player names only; no extra health/armor data.
- Potion Highlight: inventory and container slots; beneficial effects green, harmful effects red; separate configurable colors; mixed effects and potions without effects are not highlighted; non-potion items are not highlighted.

### HUD
- ArmorHUD: position, size, orientation, visibility controls.
- PotionHUD: effect names, icons, and duration.
- ArrayList: list of enabled modules only.
- Watermark: Koch Visuals logo and client version.
- TotemCounter: count totems in inventory; no separate offhand statistic.
- HUD Editor: move, resize, scale, configure, preview, and hide individual elements.
- HUD layouts are stored separately per game profile.

## 5. ClickGUI and visual identity

- Open/close key: Right Shift.
- Premium Dark Glass visual style; dimmed and slightly blurred game background.
- Blue accent color.
- Categories: Visuals, HUD, World, Player, Combat, Client.
- Categories at top; modules below.
- Module settings expand beneath the selected module.
- Search by module name only.
- Module presentation can switch between rows and cards.
- Smooth open/close transitions.
- One global transparency control.
- Built-in blue theme, color editor, multiple saved themes, one active global theme at a time.
- Multiple built-in fonts.
- ON state blue, OFF state gray.
- Logo adapted for dark UI.
- Suggested starting palette (subject to visual tuning): background #101722, panels #202B3A, primary #368BFF, dark blue #1765CC, light blue #69B4FF.

## 6. Launcher

- Separate Windows desktop application for Windows 10/11 x64.
- Premium Dark Glass design consistent with ClickGUI.
- Main screen: logo, Koch Account, selected game version, Play.
- Version screen uses cards for Minecraft 1.21.11 and 1.16.5 with install/launch actions.
- Screens: Home, Settings, Versions, Account, News, Discord.
- News appears only inside the launcher.
- One installer is the approved distribution format.
- First launch shows a short welcome and setup flow.
- Launcher settings are local.
- Launcher profile includes launch history and settings.
- Closing the launcher closes the Minecraft process it started.
- On launch, check for updates; download and install updates after Minecraft exits.
- Automatically verify and redownload damaged managed files.
- Keep error logs and launch history locally; never upload diagnostics automatically.
- If Minecraft crashes, the launcher may attempt an automatic restart; implement a strict retry limit and clear user feedback.
- If the launcher is offline, the approved answer was to block launching. This conflicts with a fully local account model and is listed as an unresolved product decision in docs/decisions/open-questions.md.

## 7. Legacy Launcher integration

Target installation shown by the user: **Legacy Launcher 170.2 Stable**.

Approved desired flow:
1. Auto-detect Legacy Launcher.
2. If not found, offer the user an installation option.
3. Support one Legacy Launcher installation.
4. Prepare/select the intended game profile automatically.
5. Install Fabric automatically for supported versions.
6. Install/select suitable Java automatically.
7. Koch Visuals prepares the profile; Legacy Launcher performs the actual game launch.
8. Automatically install/repair the Koch Visuals mod in the managed profile.
9. Use a separate Koch Visuals game directory.
10. Closing Koch Visuals Launcher closes the game process it launched.

Implementation must verify the actual command-line/launch behavior of the user's Legacy Launcher 170.2 Stable build. Do not assume undocumented APIs, paths, or profile formats. Provide a safe fallback if the integration contract differs.

## 8. Koch Account and local data

- Local-only account storage; registration is nickname + password.
- Account login is required before launching Minecraft.
- No password recovery is planned.
- Registration is immediate after nickname/password entry.
- One account per launcher installation is the desired local rule; it is not a robust global identity guarantee.
- Store password verifiers using a modern password-hashing scheme with unique salts; never store plaintext passwords.
- No server-side account system in the initial design.
- Keep architecture migration-friendly in case a server is introduced later.
- Account deletion removes account data.
- No administrator/moderator roles in the local-only design.
- Settings, profiles, launch history, and statistics are local.
- User selected statistics: launch count and total play time.

## 9. Discord Rich Presence

- Include Discord RPC integration.
- Disabled by default; user must enable it.
- When enabled, show Koch Visuals, Minecraft version, game status, and elapsed play time.
- No Discord server panel or invitation feature is required.

## 10. Localization, settings, presets

- Russian and English UI.
- Settings are separate per game profile.
- Auto-save after each setting change.
- Provide reset for an individual module.
- Built-in and user-created presets.
- No settings backup feature was requested.

## 11. Performance and compatibility

- Target a balance between visual quality and performance.
- Avoid unnecessary per-frame allocations and expensive work when modules are disabled.
- Use configurable particle limits and graceful degradation.
- Test each supported Minecraft version independently.
- Test Sodium/Iris separately; unsupported combinations must be documented rather than silently claimed compatible.

## 12. Security and update integrity

Preferred update design:
- HTTPS transport.
- SHA-256 digest for every managed artifact.
- Signed update manifest.
- Public verification key embedded in launcher; signing key kept offline/secure.
- Verify manifest signature and artifact hashes before installation.
- Do not automatically enable paid infrastructure or paid service tiers.

## 13. Minecraft menus and client presentation

- Keep the standard Minecraft loading screen.
- Replace the main menu with a Koch Visuals-styled menu.
- Keep standard Minecraft sounds.
- Keep standard Minecraft notifications/messages.
- About/client information displays only the Koch Visuals version.
- Use the supplied logo and adapt it for dark surfaces.

## 14. Delivery and development

- Full first-release scope is desired rather than a deliberately reduced feature set.
- Build the 1.21.11 implementation first, then adapt/test 1.16.5.
- Deliver one Windows installer.
- Do not claim a feature is complete until it builds and passes a relevant test.
- Keep technical assumptions and compatibility results documented.
