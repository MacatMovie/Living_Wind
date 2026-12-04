# Optional maintainer tool; not needed by Gradle or end users. Review transforms before regenerating.
from pathlib import Path
import re,json,shutil,difflib
root=Path(__file__).resolve().parents[3]; orig=root/'targets/neoforge-1.21.1'; dst=root/'targets/neoforge-1.21.1-client'; pkg='com/macatmovie/livingwind/'; common=root/'shared/common/java'/pkg; target=orig/'src/main/java'/pkg
out=dst/'src/main/java'/pkg; out.mkdir(parents=True,exist_ok=True)
allfiles={str(p.relative_to(common)):p for p in common.rglob('*.java')}; allfiles.update({str(p.relative_to(target)):p for p in target.rglob('*.java')}); src={k:p.read_text() for k,p in allfiles.items()}
selected={k for k in src if k.startswith('client/') and not k.startswith(('client/gui/','client/vane/','client/windmill/')) and k.split('/')[-1] not in {'CreateWindmillTooltip.java','GliderWindCompat.java','ImmersiveEngineeringGliderWind.java'}}
selected.update(k for k in src if k.startswith('client/gui/') and k.split('/')[-1] not in {'EntityBlacklistScreen.java','EntityResponseMultiplierListScreen.java','ProjectileBlacklistScreen.java','ProjectileTypePickerScreen.java'} )
selected.update(['api/ClientWindApi.java','api/ParticleWindApi.java','compat/SeasonalWindCompat.java','config/WindConfig.java','config/ClientWindConfig.java','LivingWind.java','LivingWindClient.java','wind/WindMath.java','wind/WindBiomeModifiers.java','wind/DailyWindProfile.java','wind/GustPulse.java','wind/CloudDrift.java','wind/WindSnapshot.java','wind/WeatherWindProfiles.java','wind/WindDimensionSettings.java','wind/WindDimensionBlacklist.java','wind/ShelterRules.java','wind/GroundedWindMode.java','server/WindSavedData.java'])
mix=json.loads((orig/'src/main/resources/livingwind.mixins.json').read_text()); mix['client']=[x for x in mix['client'] if x not in {'SmallShipsClientWindManagerMixin','HighSeasWindVaneSmoothingMixin','BeyondWindParticleMixin'}]; mix.pop('mixins'); selected.update('mixin/'+x+'.java' for x in mix['client'])
modified={k:src[k] for k in selected}; renamed={}
def edit(k,fn): modified[k]=fn(modified[k])
def replace(k,a,b):
 assert a in modified[k],(k,a); edit(k,lambda s:s.replace(a,b))
def method(s, name, replacement=''):
 # remove entire method including immediate declaration, not preceding Javadoc (comments harmless)
 m=re.search(r'^    (?:public|private|protected) [^\n]*\b'+re.escape(name)+r'\([^\n]*\)[^\n]*\{',s,re.M)
 if not m: raise ValueError(name)
 start=m.start(); i=m.end(); depth=1
 # methods contain no unmatched curly braces within string/comment (verified on result)
 while depth:
  if s[i]=='{':depth+=1
  elif s[i]=='}':depth-=1
  i+=1
 return s[:start]+replacement+s[i:]
# simulation: derive from unchanged server source, not a copied implementation
k='server/WindSavedData.java'; s=modified[k]; s=s.replace('package com.macatmovie.livingwind.server;', 'package com.macatmovie.livingwind.client;').replace('WindSavedData','LocalWindSimulation').replace(' extends SavedData','').replace('ServerLevel level','ClientLevel level')
s=re.sub(r'^import (?:net.minecraft.nbt\.[^;]+|net.minecraft.core.HolderLookup|net.minecraft.server.level.ServerLevel|net.minecraft.world.level.saveddata.SavedData|net.minecraft.world.level.storage.ServerLevelData|net.minecraft.world.level.GameRules);\n','',s,flags=re.M)
s=s.replace('import com.macatmovie.livingwind.config.WindConfig;', 'import com.macatmovie.livingwind.config.WindConfig;\nimport net.minecraft.client.multiplayer.ClientLevel;')
# drop serialization and server data lookup entirely
start=s.index('    public static LocalWindSimulation get('); end=s.index('    private long graceTicksRemaining',start); s=s[:start]+s[end:]
s=method(s,'graceTicksRemaining','    private long graceTicksRemaining(ClientLevel level) { return 0L; }\n'); s=method(s,'updateStormFront'); s=method(s,'isPreStormWindow'); s=s.replace('        updateStormFront(level, random);','').replace('effectiveStormFront = stormFrontPlanned && isPreStormWindow(level);','effectiveStormFront = false;'); s=s.replace('        if (BeyondEndWindCompat.scopedEnd(level)) return true;',''); s=s.replace('level.getGameTime()', 'simulationTick').replace('level.getRandom()', 'randomSource'); s=s.replace('public void tick(ClientLevel level) {','private final RandomSource randomSource = RandomSource.create();\n    private long simulationTick;\n    public void tick(ClientLevel level) {\n        simulationTick++;'); s=re.sub(r'\bsetDirty\(\);','',s); # handle bare if statement after dirty removal
s=s.replace('if (!overlappingGusts.isEmpty() && overlappingGusts.removeIf(p -> now >= p.endTick())) ', 'if (!overlappingGusts.isEmpty()) overlappingGusts.removeIf(p -> now >= p.endTick());')
# Retain the original command behavior, but use the same session clock as tick().
s=s.replace('public void commandPushStrength(float value, long now) {', 'public void commandPushStrength(float value, int seconds) {\n        long now = simulationTick;')
s=s.replace('forcedStrengthEndTick = now + 600L;', 'forcedStrengthEndTick = now + 20L * seconds;')
s=s.replace('public void commandPushDirection(float degrees, long now) {', 'public void commandPushDirection(float degrees, int seconds) {\n        long now = simulationTick;')
s=s.replace('forcedDirectionEndTick = now + 600L;', 'forcedDirectionEndTick = now + 20L * seconds;')
s=s.replace('public void commandStartGust(float magnitude, int durationTicks, long now) {', 'public void commandStartGust(float magnitude, int durationTicks) {\n        long now = simulationTick;')
s=s.replace('public void commandStartWindyPeriod(float boost, int durationTicks, long now) {', 'public void commandStartWindyPeriod(float boost, int durationTicks) {\n        long now = simulationTick;')
s=s.replace('public void commandReturnToNatural(long now) {', 'public void commandReturnToNatural() {\n        long now = simulationTick;')
# Local direction testing uses an exact global bearing, including during gusts.
s=s.replace('effectiveDirection = WindMath.normalizeDegrees(baseDirection + directionWander + gustDirection);','effectiveDirection = forcedDirectionEndTick > now ? baseDirection : WindMath.normalizeDegrees(baseDirection + directionWander + gustDirection);')
s=s.replace('Force the FINAL effective wind strength for exactly 600 game ticks (30 seconds),','Force the FINAL effective wind strength for the requested number of local ticks,')
s=s.replace('Push direction immediately, then hand control back to natural retargeting after ~30 seconds.', 'Lock the global direction until the requested local tick deadline.')
s=s.replace('return profile + "\\n" + base + "\\n" + scheduled + "\\n" + overrides;', 'return profile + "\\n" + base + "\\n" + scheduled + "\\n" + overrides + " | Direction lock: " + (forcedDirectionEndTick > now ? ((forcedDirectionEndTick - now + 19L) / 20L) + "s" : "off");')
s=s.replace('    public WindSnapshot snapshot(long gameTime)', '    public WindSnapshot currentSnapshot() { return snapshot(simulationTick); }\n\n    public WindSnapshot snapshot(long gameTime)')
s=re.sub(r'^import .*BeyondEndWindCompat;\n','',s,flags=re.M)
s=s.replace('public final class LocalWindSimulation','public final class LocalWindSimulation')
modified[k]=s; renamed[k]='client/LocalWindSimulation.java'
# client state, no packet class or gameplay eligibility
k='client/ClientWindState.java'; s=modified[k].replace('import com.macatmovie.livingwind.network.WindSyncPayload;','import com.macatmovie.livingwind.wind.WindSnapshot;\nimport com.macatmovie.livingwind.config.WindConfig;\nimport com.macatmovie.livingwind.wind.CloudDrift;')
s=method(s,'accept','''    /** Local snapshots never grant authoritative gameplay permissions. */
    public static void acceptLocal(WindSnapshot wind, String dimension, CloudDrift.Sample drift, boolean disabled, String summary) {
        dimensionWindDisabled = disabled;
        targetStrength = disabled ? 0f : wind.strength();
        targetDirection = WindMath.normalizeDegrees(wind.directionDegrees());
        turbulence = disabled ? 0f : wind.turbulence();
        directionInstability = disabled ? 0f : wind.directionInstability();
        gustStrength = disabled ? 0f : wind.gustStrength();
        windyPeriod = !disabled && wind.windyPeriod();
        stormFront = false;
        debugSummary = summary;
        cloudState = disabled ? null : new CloudState(dimension, drift);
        altitudeScalingEnabled = WindConfig.ALTITUDE_SCALING_ENABLED.get();
        altitudeMinY = WindConfig.ALTITUDE_MIN_Y.get();
        altitudeMaxY = WindConfig.ALTITUDE_MAX_Y.get();
        altitudeMinMultiplier = WindConfig.ALTITUDE_MIN_MULTIPLIER.get().floatValue();
        altitudeMaxMultiplier = WindConfig.ALTITUDE_MAX_MULTIPLIER.get().floatValue();
        if (!hasLocalState || disabled) {
            currentStrength = targetStrength;
            currentDirection = targetDirection;
        }
        hasLocalState = true;
    }
''')
s=s.replace('private static volatile boolean hasServerState;', 'private static final boolean hasServerState = false;\n    private static volatile boolean hasLocalState;').replace('hasServerState = false;\n        dimensionWindDisabled', 'hasLocalState = false;\n        dimensionWindDisabled').replace('if (!hasServerState) return;', 'if (!hasLocalState) return;').replace('dimensionWindDisabled || !hasServerState','dimensionWindDisabled || !hasLocalState').replace('public static boolean hasServerState() { return hasServerState; }','public static boolean hasServerState() { return false; }\n    public static boolean hasWindState() { return hasLocalState; }').replace('waiting for server','waiting for local simulation')
s=method(s,'entityWindWeatherMultiplier','    public static double entityWindWeatherMultiplier(Level level) { return 1.0; }\n'); s=s.replace('import com.macatmovie.livingwind.wind.EntityWindWeather;\n',''); modified[k]=s
for k in list(modified):
 if k!='client/ClientWindState.java': modified[k]=modified[k].replace('ClientWindState.hasServerState()', 'ClientWindState.hasWindState()')
# dimension settings
replace('wind/WindDimensionSettings.java','ServerLevel level','Level level'); replace('wind/WindDimensionSettings.java','            if (BeyondEndWindCompat.scopedEnd(level)) return Mode.NORMAL;','')
replace('wind/WindDimensionBlacklist.java','ServerLevel level','net.minecraft.world.level.Level level')
# strip server shelter functions but leave client rules and validity methods
k='wind/ShelterRules.java'; s=modified[k]; s=method(s,'serverRules'); s=method(s,'serverWire'); s=s.replace('import com.macatmovie.livingwind.config.WindConfig;\n',''); modified[k]=s
# keep config sections only for active simulation, remove unused config fields and assignments
k='config/WindConfig.java'; s=modified[k]; keep={'wind','weather','events','altitude','dimensions','seasonalCompatibility'}
# match section begin to pop, simple flat original layout
pattern=r'(?m)^        b\.comment\([\s\S]*?\.push\("([^"\n]+)"\);[\s\S]*?^        b\.pop\(\);'
s=re.sub(pattern,lambda m:m.group(0) if m.group(1) in keep else '',s)
for name in ['INTRO_GRACE_PERIOD_DAYS','PRE_STORM_FRONT_CHANCE','PRE_STORM_LEAD_TICKS']:
 s=re.sub(r'(?m)^        '+name+r' = [\s\S]*?;\s*\n','',s)
assigned=set(re.findall(r'(?m)^        ([A-Z][A-Z_0-9]+) = ',s)); s=re.sub(r'(?m)^    public static final ModConfigSpec\.[^\n]*?\b([A-Z][A-Z_0-9]+);[^\n]*\n',lambda m:m.group(0) if m.group(1) in assigned else '',s)
s=s.replace('Core synchronized wind simulation values.','Core local wind simulation values.').replace('whole synchronized wind result','whole local wind result').replace('Server controls affect the synchronized wind for every player.','Controls local visual wind.'); modified[k]=s
# Client config remove weather instruments and Sable-only setting, not used in prototype
k='config/ClientWindConfig.java'; s=modified[k]
for name in ['WIND_VANE_POINTS_DOWNWIND','WINDMILL_POINTS_DOWNWIND','SABLE_SUBLEVEL_SHELTER','BEYOND_WIND_PARTICLE_COMPAT']:
 s=re.sub(r'(?m)^    public static final [^\n]*\b'+name+r';[^\n]*\n','',s); s=re.sub(r'(?m)^        '+name+r' = [\s\S]*?;\s*\n','',s)
modified[k]=s
# client events preserve original bounded sampling, reset on world identity before ticking; no movement hooks
k='client/ClientWindEvents.java'; s=modified[k]; s=s.replace('import com.macatmovie.livingwind.compat.SableShelterCompat;','import com.macatmovie.livingwind.wind.WindDimensionSettings;'); s=s.replace('    private static int tickCounter;', '    private static ClientLevel previousLevel;\n    private static LocalWindSimulation simulation;\n    private static String summary;\n    private static int tickCounter;'); s=s.replace('if (level == null || player == null) {','if (level != previousLevel || level == null || player == null) {'); s=s.replace('            com.macatmovie.livingwind.client.compat.GliderWindCompat.reset();','            simulation = null;\n            summary = null;\n            previousLevel = level;\n            LocalEmitterTags.invalidate();'); s=s.replace('            return;\n        }\n\n        if (ClientWindState.dimensionWindDisabled())', '''            if (level == null || player == null) return;
        }
        if (mc.isPaused()) return;
        if (simulation == null) simulation = new LocalWindSimulation();
        if (LocalEmitterTags.refresh(level)) {
            WindLeafSpawner.reset();
            WindFoliageColorCache.clear();
        }
        simulation.tick(level);
        boolean disabled = WindDimensionSettings.mode(level) == WindDimensionSettings.Mode.DISABLED;
        if (summary == null || tickCounter % 20 == 0) summary = "Local | " + simulation.debugSummary(level);
        ClientWindState.acceptLocal(simulation.snapshot(tickCounter), level.dimension().location().toString(), simulation.cloudDrift(), disabled, summary);
        if (ClientWindState.dimensionWindDisabled())'''); s=s.replace('            com.macatmovie.livingwind.compat.CreateAtmosphericsWindCompat.clientTick(level);','').replace('        com.macatmovie.livingwind.compat.CreateAtmosphericsWindCompat.clientTick(level);',''); s=re.sub(r'            if \(ClientWindConfig.SABLE_SUBLEVEL_SHELTER.get\(\)\) \{[\s\S]*?\n            \}', '',s); start=s.index('            // Gliders use'); end=s.index('            AmbientWindParticles.tick',start); s=s[:start]+s[end:]; s=s.replace('            ClientWindState.tick();\n','            ClientWindState.tick();\n            tickCounter++;\n'); modified[k]=s
# Client command access: only the current initialized world may be controlled.
replace('client/ClientWindEvents.java','    private ClientWindEvents() {}',"""    private ClientWindEvents() {}

    static LocalWindSimulation activeSimulation(ClientLevel level) {
        return level != null && previousLevel == level && Minecraft.getInstance().player != null ? simulation : null;
    }

    static void invalidateDebugSummary() { summary = null; }""")
# registry-free spawning and local emitter tag lookup
for k in ['client/AmbientWindParticles.java','client/WindLeafSpawner.java','client/WindStreakSpawner.java']:
 s=modified[k]; s=s.replace('import com.macatmovie.livingwind.registry.ModParticles;\n',''); s=re.sub(r'level\.addParticle\(ModParticles\.([A-Z_]+)\.get\(\),',lambda m:'LocalWindParticles.spawn(level, LocalWindParticles.Kind.'+m.group(1)+',',s); modified[k]=s
for k in ['client/AmbientWindParticles.java','client/WindLeafSpawner.java','client/WindFoliageColorCache.java']:
 modified[k]=re.sub(r'state\.is\((WindBlockTags\.[A-Z_]+)\)',r'LocalEmitterTags.matches(state, \1)',modified[k])
replace('client/WindAudioManager.java','level.getBlockState(sampled).is(WindBlockTags.LEAF_EMITTERS)','LocalEmitterTags.matches(level.getBlockState(sampled), WindBlockTags.LEAF_EMITTERS)')
replace('client/ParticleWindFilter.java','var type = BuiltInRegistries.PARTICLE_TYPE.get(id);\n        return type != null && BuiltInRegistries.PARTICLE_TYPE.wrapAsHolder(type).is(WIND_IMMUNE_TAG);','return LocalEmitterTags.immune(id);')
replace('client/WindDebugHud.java','[synced]','[local]')
# Keep custom search/picker/config screens; remove only unreachable gameplay UI.
k='client/gui/LivingWindConfigurationSectionScreen.java'; s=modified[k]
s=re.sub(r'        if \(context\.keylist\(\)\.isEmpty\(\) && "entityWind"\.equals\(key\)\) \{[\s\S]*?\n        \}', '', s)
s=re.sub(r'        if \(context\.keylist\(\)\.isEmpty\(\) && "exposure"\.equals\(key\)\) \{[\s\S]*?\n        \}', '', s)
s=re.sub(r'        if \(com\.macatmovie\.livingwind\.wind\.EntityWindPresentation\.weatherBlock\(key\)\) \{[\s\S]*?\n        \}', '', s)
s=re.sub(r'        if \(source\.get\(\) instanceof com\.macatmovie\.livingwind\.wind\.GroundedWindMode mode\) \{[\s\S]*?\n        \}', '', s)
for name in ['entityBlacklist','entityMultipliers','projectileBlacklist','serverShelterBlockOverrides']:
 s=re.sub(r'        if \("'+name+r'"\.equals\(key\) && context\.keylist\(\)\.contains\("entityWind"\)\) \{[\s\S]*?\n        \}', '', s)
modified[k]=s
k='client/gui/ShelterBlockOverrideScreen.java'; s=modified[k]; s=s.replace('(serverRules ? com.macatmovie.livingwind.config.WindConfig.SERVER_SHELTER_BLOCK_OVERRIDES.get() : ClientWindConfig.SHELTER_BLOCK_OVERRIDES.get())','ClientWindConfig.SHELTER_BLOCK_OVERRIDES.get()'); s=re.sub(r'        if \(serverRules\) \{[\s\S]*?\n        \} else \{([\s\S]*?)\n        \}',lambda m:m.group(1),s); modified[k]=s
replace('client/gui/LeafTypeMappingScreen.java','block.defaultBlockState().is(WindBlockTags.LEAF_EMITTERS)','com.macatmovie.livingwind.client.LocalEmitterTags.matches(block.defaultBlockState(), WindBlockTags.LEAF_EMITTERS)')
replace('client/gui/ParticlePickerScreen.java','        allParticles.sort(Comparator.naturalOrder());','        for (var kind : com.macatmovie.livingwind.client.LocalWindParticles.Kind.values()) if (!allParticles.contains(kind.id().toString())) allParticles.add(kind.id().toString());\n        allParticles.sort(Comparator.naturalOrder());')
replace('client/DefaultEntryVisibility.java','BuiltInRegistries.PARTICLE_TYPE.containsKey(id)','(BuiltInRegistries.PARTICLE_TYPE.containsKey(id) || LocalWindParticles.isNative(id))')
# restore broadleaf family only for Client Edition: current v1.4.2 never invokes WIND_LEAF provider for canopy broadleaf.
# Intentionally preserve original as-is; this correction is localized to prototype.
replace('client/WindLeafSpawner.java','            } else if (kind == Kind.GRASS) {','            } else if (kind == Kind.CANOPY) {\n                LocalWindParticles.spawn(level, LocalWindParticles.Kind.WIND_LEAF, x, y, z, red, green, blue);\n            } else if (kind == Kind.GRASS) {')
# Session lifecycle: refresh particles before any emission, avoid repeated clearing when disabled.
replace('client/ClientWindEvents.java','        simulation.tick(level);','        if (tickCounter % 20 == 0) ParticleWindFilter.refresh();\n        simulation.tick(level);')
replace('client/ClientWindEvents.java','        if (tickCounter % 20 == 1) ParticleWindFilter.refresh();','')

# Remove unused server imports from the client-only adaptations.
for k in ['wind/WindDimensionSettings.java','wind/WindDimensionBlacklist.java']:
 modified[k]=re.sub(r'^import net\.minecraft\.server\.level\.ServerLevel;\n','',modified[k],flags=re.M)
# actual initializers are edition-specific authored files, not generated patches
for k in ['LivingWind.java','LivingWindClient.java']: del modified[k]; selected.remove(k)
# print dependency scan
for k,s in modified.items():
 for name in re.findall(r'\b(?:import\s+)?com\.macatmovie\.livingwind\.([\w.]+)',s):
  path=name.replace('.','/')+'.java'
  if path not in modified and path not in renamed.values() and path not in ['LivingWind.java','LivingWindClient.java']:
   # static member references are not class deps
   parts=name.split('.'); candidate=next(('/'.join(parts[:i])+'.java' for i in range(len(parts),0,-1) if '/'.join(parts[:i])+'.java' in src),None)
   if candidate and candidate not in modified: print('DEP',k,candidate)
# store exact source transforms with hash guard; generated copy of untouched originals
manifest=[]
import hashlib
for k in sorted(modified):
 a=src[k]; b=modified[k]; # line-based hunks with line coordinates, digest verified by Gradle before patch
 aa=a.splitlines(keepends=True); bb=b.splitlines(keepends=True)
 edits=[{'start':i,'end':j,'text':''.join(bb[u:v])} for op,i,j,u,v in difflib.SequenceMatcher(None,aa,bb,autojunk=False).get_opcodes() if op!='equal']
 source=str(allfiles[k].relative_to(root)).replace('\\','/')
 manifest.append({'source':source,'output':pkg+renamed.get(k,k),'sha256':hashlib.sha256(a.encode()).hexdigest() if edits else None,'edits':edits})
(dst/'edition-sources.json').write_text(json.dumps(manifest,indent=2)+'\n')
res=dst/'src/main/resources'; res.mkdir(parents=True,exist_ok=True); (res/'livingwind_client.mixins.json').write_text(json.dumps(mix,indent=2)+'\n')
# temporary generated files for auditing only, not delivered
import sys
if '--stage' in sys.argv:
 stage=dst/'build/audit-generated'; shutil.rmtree(stage,ignore_errors=True)
 for k,s in modified.items():
  p=stage/renamed.get(k,k); p.parent.mkdir(parents=True,exist_ok=True); p.write_text(s)
print('selected',len(modified),'mixins',len(mix['client']))
