package com.hyperopt.config;

import com.hyperopt.HyperOptMod;
import net.minecraftforge.common.config.Config;

@Config(modid = HyperOptMod.MODID)
public class HyperOptConfig {

    @Config.Comment("OptiFine Fast Math: fast sin/cos lookup table (16 KB, fits in L1 cache)")
    public static boolean fastMath = true;

    @Config.Comment("Dynamic FPS: cap FPS when Minecraft window is unfocused or minimized")
    public static boolean dynamicFps = true;

    @Config.RangeInt(min = 1, max = 60)
    @Config.Comment("FPS limit when unfocused")
    public static int unfocusedFps = 10;

    @Config.Comment("Cull Leaves: hide inner leaf faces touching other leaves")
    public static boolean cullLeaves = true;

    @Config.Comment("Entity Culling: skip rendering entities behind walls and beyond max distance")
    public static boolean entityCulling = true;

    @Config.RangeInt(min = 16, max = 256)
    @Config.Comment("Maximum entity render distance in blocks")
    public static int maxEntityRenderDistance = 64;

    @Config.Comment("BlockEntity Culling: skip rendering tile entities behind walls and beyond max distance")
    public static boolean tileEntityCulling = true;

    @Config.RangeInt(min = 16, max = 256)
    @Config.Comment("Maximum BlockEntity render distance in blocks")
    public static int maxTileEntityRenderDistance = 48;

    @Config.Comment("Particle Culling: drop distant particles and cap maximum active particles")
    public static boolean particleCulling = true;

    @Config.RangeInt(min = 8, max = 128)
    @Config.Comment("Maximum particle spawn distance in blocks")
    public static int maxParticleDistance = 32;

    @Config.RangeInt(min = 100, max = 16384)
    @Config.Comment("Maximum active particles at once")
    public static int maxParticles = 1500;

    @Config.Comment("Lithium-style: throttle AI ticks for distant mobs")
    public static boolean throttleDistantAI = true;

    @Config.RangeDouble(min = 16.0, max = 128.0)
    @Config.Comment("Distance from players within which mob AI ticks at full speed")
    public static double aiFullTickDistance = 32.0;

    @Config.RangeInt(min = 2, max = 20)
    @Config.Comment("Tick interval for distant mob AI (1 out of N ticks)")
    public static int distantAiTickInterval = 4;

    @Config.Comment("Nothirium-style: cull corner chunks outside spherical fog radius")
    public static boolean sphericalChunkCulling = true;

    @Config.Comment("Nothirium-style: force-enable VBO when supported by GPU")
    public static boolean forceVbo = true;

    @Config.Comment("Nothirium-style: increase chunk builder worker threads on multi-core CPUs")
    public static boolean boostChunkBuilderThreads = true;

    @Config.Comment("FoamFix/OptiFine-style: update only visible animated textures")
    public static boolean smartAnimations = true;

    @Config.Comment("Alfheim/Phosphor-style: zero-allocation BFS lighting with chunk caching")
    public static boolean fastLighting = true;

    @Config.Comment("FoamFix-style: deduplicate BakedQuad vertex arrays to reduce RAM usage")
    public static boolean deduplicateModels = true;

    @Config.Comment("FermiumASM/FoamFix-style: intern ResourceLocation namespace & path strings")
    public static boolean internResourceLocations = true;
}
