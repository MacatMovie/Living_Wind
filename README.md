# Living Wind

Living Wind is a dynamic wind system for Minecraft, featuring changing wind direction, strength, and gusts. Other mods can read its wind values to drive their own animations, particles, and, in the original edition, gameplay and physics.

The original wind API examples below apply to Living Wind **v1.4.0 and later**; support for both editions is documented as of **v1.4.2**. Use the JAR for your Minecraft version and mod loader.

## For mod developers

You do **not** need to reproduce Living Wind's simulation. Read the wind values through its public API and apply them to your own mod's behavior. Server and client APIs serve different purposes.

### Which edition should your integration support?

| | [Living Wind](https://www.curseforge.com/minecraft/mc-mods/living-wind) | [Living Wind: Client Edition](https://www.curseforge.com/minecraft/mc-mods/living-wind-client-edition) |
| --- | --- | --- |
| Mod ID | `livingwind` | `livingwind_client` |
| Wind simulation | Server-authoritative; synchronized to clients | Local to each client; not synchronized between players |
| `ClientWindApi` (visuals and audio) | Yes | Yes |
| `ParticleWindApi` (particle immunity) | Yes | Yes |
| `WindApi` (server-side gameplay and physics) | Yes | No |

Both editions expose the same client API class names and method signatures for a given Minecraft version. A visual integration can use the same Java code for either edition. Client Edition does not provide `WindApi`, and its wind readings must never be used to determine authoritative gameplay or physics. Support gameplay integrations only when the original edition is installed on the server.

The editions are alternatives, not addons to each other. Do not install both in the same game instance or require both as dependencies. Although Client Edition has a different mod ID, the shared Java package (`com.macatmovie.livingwind.api`) and resource namespace (`livingwind`) remain the same.

### 1. Server-side wind API (gameplay and physics)

**Original edition only.** Use `WindApi` when the result needs to be authoritative, such as a boat's movement, a windmill's output, or another game mechanic. Call it with a `ServerLevel`, **not** a client `Level`.

```java
import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.wind.WindSnapshot;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

// Inside server-side code, where serverLevel and pos are already available:
WindSnapshot wind = WindApi.getAt(serverLevel, pos);

float strength = wind.strength();
float direction = wind.directionDegrees();
float windX = wind.windX();
float windZ = wind.windZ();
```

**Which server method should you use?**

| Method | Returns | Good for |
| --- | --- | --- |
| `WindApi.get(serverLevel)` | The current atmospheric wind for that dimension, without altitude scaling. | A general wind reading for the dimension. |
| `WindApi.getAt(serverLevel, pos)` | Wind at `pos`, including the configured **Overworld altitude scaling** and **biome-specific strength modifiers**. | A windmill, balloon, or other object at a specific height. |

`getAt` checks the biome at the requested position, while `get` deliberately stays a dimension-wide reading. Both methods retain their original names, parameters and return type. Read `getAt` on the server thread at a loaded position; do not query world biomes from async particle or physics workers.

`getAt` does **not** calculate whether `pos` is sheltered inside a building. Living Wind's local shelter/exposure detection is client-side. If your server-side physics need shelter, implement and cache a suitable enclosure check in your mod.

`WindSnapshot` exposes these values:

| Value | Meaning |
| --- | --- |
| `strength()` | Current wind intensity. It is **not** limited to 0–1; stronger weather or gusts can exceed 1.0. |
| `directionDegrees()` | Direction the wind is blowing **toward**, in degrees: `0` = south (+Z), `90` = west (−X), `180` = north (−Z), `270` = east (+X). |
| `windX()` / `windZ()` | Horizontal directional vector already scaled by wind strength. Useful for applying a force or offset. |
| `turbulence()` | Turbulence information from the simulation. |
| `gustStrength()` | Current gust contribution. |
| `directionInstability()` | How variable the direction currently is. |
| `windyPeriod()` / `stormFront()` | Flags for wind events. |
| `gameTime()` | Game tick associated with the snapshot. |

The values are *wind data*, not Minecraft velocity units. Choose your own multiplier for movement and physics. Avoid also multiplying `windX()` and `windZ()` by `strength()` unless you specifically want a squared strength response.

**Dimension settings matter:** If Living Wind is disabled in a dimension, `WindApi.get(...)` and `getAt(...)` return calm wind (zero strength and vector). Otherwise, the selected dimension mode is handled by the simulation; integrations generally do not need to special-case the Nether or End. A dimension explicitly set to **Disabled** stays windless even in a modified biome.

### 2. Client-side wind API (visuals and animations)

**Both editions.** Use `ClientWindApi` on the **physical client only**, for things like hanging decorations, particle motion, visual sway, or wind-responsive audio. The original edition receives wind data from the server; Client Edition simulates wind locally. Both expose smoothed client readings through the same methods.

```java
import com.macatmovie.livingwind.api.ClientWindApi;

// Inside client-side code, after checking that either edition is installed:
if (ClientWindApi.hasWindState()) {
    float atmosphericWind = ClientWindApi.globalStrength();
    float playerWind = ClientWindApi.localStrength(); // includes the player biome
    float direction = ClientWindApi.directionDegrees();
    float x = ClientWindApi.localWindX();
    float z = ClientWindApi.localWindZ();

    // Assume xPos, yPos and zPos are the world coordinates of your effect.
    // Outdoor visual/particle effect at that position (no shelter check):
    float strengthHere = ClientWindApi.strengthAt(xPos, yPos, zPos);
    float windXHere = ClientWindApi.windXAt(xPos, yPos, zPos);
    float windZHere = ClientWindApi.windZAt(xPos, yPos, zPos);
}
```

**Choose the appropriate client reading:**

| Method | Meaning |
| --- | --- |
| `hasWindState()` | Whether a wind state is available: synchronized data from the server/world in the original edition, or an initialized local simulation in Client Edition. Check this before relying on client readings. |
| `globalStrength()` | Dimension-wide atmospheric strength before altitude, biome and shelter modifiers. Unchanged for existing integrations. |
| `altitudeStrength()` | Altitude-scaled strength including the **local player's smoothed biome modifier**, before shelter reduction. |
| `localStrength()` | Strength at the **local player**, after altitude, biome and shelter/exposure reduction. |
| `directionDegrees()` | Current smoothed direction, following the same degrees convention as the server API. |
| `globalWindX()` / `globalWindZ()` | Dimension-wide vector before altitude, biome or shelter modifiers. |
| `localWindX()` / `localWindZ()` | Wind vector after the **local player's** altitude, biome and shelter modifiers. |
| `strengthAt(x, y, z)` | Position-aware, altitude- and biome-adjusted strength, **without shelter**. Reads a thread-safe sampled biome cache. |
| `windXAt(x, y, z)` / `windZAt(x, y, z)` | The position-aware wind vector, already multiplied by strength; **without shelter**. |
| `turbulence()` / `windyPeriod()` | Additional wind conditions for visual effects, synchronized or local depending on the edition. |
| `stormFront()` | Pre-storm wind event flag in the original edition. In Client Edition this method exists for compatibility but always returns `false`; local wind still responds to current rain and thunderstorms. |

**Important:** `localStrength()` describes the **player's exposure**, not the exposure at any arbitrary rendered block. For example, if the player stands inside a house, outdoor leaves should not necessarily stop moving. For distant/world-space animations, prefer `strengthAt(x, y, z)` or `windXAt` / `windZAt` and any position-specific exposure logic your own mod needs. These methods never look up chunks on particle threads. Their sampled biome cache follows the local player, covers nearby positions, and may temporarily return unmodified atmospheric wind outside its range or before the next refresh. It is intended for visuals, **not authoritative gameplay**.

For animated objects, smooth your animation in your own renderer if needed. If neither edition is installed, or `hasWindState()` is false, fall back to your mod's normal behavior. An available state may legitimately contain zero wind strength. For gameplay-affecting movement, use the **original edition's server API** instead of trusting a client reading.

### 3. Adding Living Wind as an optional integration

You can make compatibility optional, so your mod still works when neither edition is installed:

1. Obtain one Living Wind JAR matching your development target. Use the original edition if you also need the server API; either edition is sufficient for the shared client APIs.
2. Add it as a **compile-only** dependency in your development project; do not bundle Living Wind's classes inside your JAR or add both editions to the same development classpath.
3. Detect the appropriate mod ID **before using its API**, and isolate code referring to Living Wind classes in a compatibility class that only loads when the appropriate edition is present. Keep client and server compatibility classes separate.
4. Test visual integrations with each edition separately and with neither installed. Test gameplay integrations with the original edition installed on a server and with it absent. A visual-only integration should not require Living Wind on the server.

For a simple local-JAR setup, place the appropriate JAR in your project's `libs/` folder. A Gradle starting point is:

```gradle
// Example for NeoForge 1.21.1; select the JAR matching your target.
dependencies {
    compileOnly files('libs/LivingWind-NeoForge-1.21.1-v1.4.2.jar')
}
```

This is a **generic Gradle file-dependency example**, not a universal loader-specific dependency recipe. Depending on your Forge, NeoForge or Fabric toolchain and mappings, use its appropriate development remapping or mod-dependency configuration (e.g. `modCompileOnly` in remapping Fabric Loom projects). **No public Maven artifact coordinates are provided here.**

**Detecting either edition for client-side compatibility**

On Forge or NeoForge, use the appropriate `ModList` class (`net.minecraftforge.fml.ModList` or `net.neoforged.fml.ModList`):

```java
// Inside physical-client setup, not common/server initialization.
if (ModList.get().isLoaded("livingwind")
        || ModList.get().isLoaded("livingwind_client")) {
    // Initialize your separate client compatibility class here.
}
```

On Fabric, use `net.fabricmc.loader.api.FabricLoader`:

```java
// Inside a client entry point (ClientModInitializer).
if (FabricLoader.getInstance().isModLoaded("livingwind")
        || FabricLoader.getInstance().isModLoaded("livingwind_client")) {
    // Initialize your separate client compatibility class here.
}
```

The client compatibility class can use `ClientWindApi` and `ParticleWindApi` in exactly the same way for either edition. For gameplay compatibility, check **only** `livingwind` using the relevant loader's check on the server side, then invoke a separate server compatibility class that uses `WindApi`. Do not use the combined check for code that refers to `WindApi`.

If you declare dependency metadata, keep the supported edition IDs optional rather than required (`mandatory=false` in Forge `mods.toml`, `type="optional"` in NeoForge `neoforge.mods.toml` on the newer loader versions, or `suggests` in Fabric `fabric.mod.json`). For client-only integrations, use the appropriate client-side dependency scope where supported. The JAR's filename includes `v`, but the mod metadata version is numeric, such as `1.4.2`.

**Do not run `ClientWindApi` or `ParticleWindApi` from common initialization on a dedicated server.** Keep client-only APIs behind your loader's physical-client setup/dist separation. In particular, never put direct references to optional or client-only classes in fields, method signatures or static initializers of classes that must load when those APIs are unavailable.

### 4. Particle compatibility: prevent wind forces

**Both editions.** By default, Living Wind can push modded particles. If your particle already responds to wind, or should never be moved, you can make it immune. Three approaches are available. Runtime registration (Options B and C) works with either edition without changes; the data-only approach uses different resource paths.

**Option A: Data tag / local resource (no Java dependency required)**

Add the following JSON to **your mod** at the path(s) for the edition(s) you support:

| Edition | Resource path |
| --- | --- |
| Original | `src/main/resources/data/livingwind/tags/particle_type/wind_immune.json` |
| Client Edition | `src/main/resources/assets/livingwind/local_tags/particle_type/wind_immune.json` |

To support both editions without Java code, provide the same JSON at both paths. Client Edition reads its local definition from the client resource manager rather than relying on a server-side data tag. Keep the `livingwind` resource namespace for both.

```json
{
  "replace": false,
  "values": [
    "yourmod:your_particle"
  ]
}
```

Use the registered **particle type ID**, not the Java class name. Keep `replace` set to `false` so other integrations can contribute their own entries. This is the easiest option for normally registered particle types.

**Option B: Register a particle ID at client setup**

```java
import com.macatmovie.livingwind.api.ParticleWindApi;

ParticleWindApi.registerImmune("yourmod:your_particle");
```

The string overload works across the supported Minecraft versions. The typed overload uses `ResourceLocation` on 1.20.1/1.21.1 and `Identifier` on 26.x (Mojang names).

**Option C: Register a custom particle implementation class at client setup**

```java
import com.macatmovie.livingwind.api.ParticleWindApi;

ParticleWindApi.registerImmuneParticleClass(YourParticleClass.class);
```

Option C is useful for directly constructed particles that don't retain a registry ID. It also covers subclasses of the registered class. Replace `YourParticleClass` with your own class extending Minecraft's client `Particle`.

Use runtime registration **only when either Living Wind edition is loaded**, and only on the physical client. Registration is intended to happen once during client initialization, not once per particle or frame.

### Reading biome-adjusted wind

Biome modifiers are included automatically when you use the **position-aware** API. Choose `WindApi.getAt(serverLevel, pos)` for server-side physics (original edition only), or `ClientWindApi.strengthAt(x, y, z)` / `windXAt` / `windZAt` for client visuals (either edition). You do not need to detect individual biomes or duplicate Living Wind's modifier logic. Global readings remain dimension-wide, and dimension-disabled wind remains disabled.

### API source references

The corresponding implementations in this repository are:

- `shared/common/java/com/macatmovie/livingwind/api/WindApi.java`
- `shared/common/java/com/macatmovie/livingwind/wind/WindSnapshot.java`
- `targets/forge-1.20.1/src/main/java/com/macatmovie/livingwind/api/ClientWindApi.java`
- `targets/neoforge-1.21.1/src/main/java/com/macatmovie/livingwind/api/ClientWindApi.java`
- `shared/common/java/com/macatmovie/livingwind/api/ParticleWindApi.java`

The corresponding 26.x shared API sources are in `shared/26x/<version>/java/com/macatmovie/livingwind/api/`; the loader-specific `ClientWindApi.java` sources are in their respective `targets/<target>/src/main/java/com/macatmovie/livingwind/api/` directories. Client Edition uses the same public client API entry points.

You do not need to access Living Wind's internal wind simulation or config classes to read wind values.
