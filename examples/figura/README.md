# Living Wind for Figura

Make hair, scarves and other avatar parts move with the local wind. These examples use [Figura](https://www.curseforge.com/minecraft/mc-mods/figura) 0.1.6 on Minecraft 1.20.1 or 1.21.1 with either edition of Living Wind.

## Try it before editing your avatar

1. Download the repository ZIP from GitHub using **Code --> Download ZIP** and extract it. Open `examples/figura`.
2. Copy the entire [LW_Hair_Test](LW_Hair_Test/) folder into your Minecraft instance's `figura/avatars` folder. Check that `avatar.json`, `model.bbmodel` and `script.lua` are directly inside `figura/avatars/LW_Hair_Test/`.
3. Select **LW_Hair_Test** in Figura. Switch to third person and stand outdoors in steady wind. Turn around, then walk into a sheltered room. The strand should change direction and settle indoors. The demo exaggerates the movement so it's easy to see.

## Add wind to your own avatar

1. Back up your avatar. In Blockbench, put the moving hair in its own group under the head. Move the group's pivot to the roots so the tips swing freely. For a scarf, put the pivot at the knot.
2. Save your model. Copy [LivingWind.lua](LivingWind.lua) into your avatar folder alongside `avatar.json`. Leave your existing script in place. The demo avatar's `script.lua` is separate and isn't needed here.
3. Open `LivingWind.lua` in a text editor. Find `local root = models.model`. The second `model` is the filename without `.bbmodel`. For `alex.bbmodel`, use `local root = models.alex`.
4. Match the `add(...)` lines to your group names, including capitalization. Remove the lines for parts you don't have. Save and reload your avatar in Figura.

For example, if your file is `alex.bbmodel` and the group **BackHair** sits directly inside **Head**, replace the model path and example part registrations inside `events.ENTITY_INIT` with these lines.

```lua
local root = models.alex
if not root then return end
add(root.Head and root.Head.BackHair, 10, 14, -32, 2, -22, 22)
```

For a group named **Back Hair** with a space, use `root.Head["Back Hair"]` in place of `root.Head.BackHair`. If another animation controls the same rotation, add a separate parent group for wind and point the script at that group.

## Tuning a part

`add(part, pitchGain, rollGain, minPitch, maxPitch, minRoll, maxRoll)`

The two gains set degrees of tilt per unit of wind. The next four numbers limit the X and Z rotations separately. Keep zero inside each range so the part can settle in calm air. Put the pivot at the root of the hair or the knot of a scarf.

The back hair example allows -32 to +2 degrees of pitch. If it swings into your head, try -2 to +32 instead. If it moves against the wind, reverse the sign of the corresponding gain. Give individual strands different limits as needed. These limits reduce clipping without checking model collisions. Lower `response` for slower movement or raise it for a faster response.


## Lua API

Scripts run on each viewer's client. Check that `livingwind` exists before using it.
The example stays inactive for viewers without the integration. No server plugin or avatar networking is needed.

| Lua call | Returns |
| --- | --- |
| `livingwind:getDirection()` | Direction of travel in degrees. 0 is +Z and 90 is -X. |
| `livingwind:getStrength()` | Global wind strength before local modifiers. |
| `livingwind:getVector()` | Global Figura vector (X, 0, Z), already scaled by strength. |
| `livingwind:getLocalStrength()` | Effective wind at the avatar owner's player. |
| `livingwind:getLocalVector()` | Effective vector including altitude, biome and shelter. |
| `livingwind:getGust()` | Current gust strength. |

Local queries use the viewer's player reading for their own avatar. Nearby remote players
use a cached shelter estimate at eye height, sampled on demand once per game tick per avatar.
Unloaded players, non-player avatars without a matching player and players beyond 64 blocks
return zero for local queries. Use global readings for distant animation.

For a quick check, temporarily add the following to the avatar script and reload it
outdoors in wind. Compare the local and global values again under a solid roof.

```lua
events.ENTITY_INIT:register(function()
   if livingwind then
      print(livingwind:getStrength(), livingwind:getLocalStrength())
   else
      print("Living Wind API unavailable")
   end
end)
```
