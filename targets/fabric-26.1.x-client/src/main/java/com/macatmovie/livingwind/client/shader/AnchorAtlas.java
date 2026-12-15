package com.macatmovie.livingwind.client.shader;

import java.lang.reflect.Method;
import com.macatmovie.livingwind.config.ClientWindConfig;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.function.IntSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL15C;
import org.lwjgl.opengl.GL21C;

/** One render-thread-owned ring of four sections vertically. Each 16x257 tile starts
 * with its absolute section address. Stale tiles never match a different section. */
public final class AnchorAtlas {
    private AnchorAtlas() {}
    private static final int H = 1028, BYTES = 16*257*4;
    private static int side = 6, W = 16*36;
    private static int index(int x, int z) {
        return Math.floorMod(x,side) + side*Math.floorMod(z,side);
    }
    private static int slot(int x,int y,int z) { return index(x,z) + (y&3)*side*side; }
    private static final class Column {
        int x,y,z,checked,born;
        boolean known,loaded,dirty;
        boolean matches(int a,int b,int c) { return known && x==a && y==b && z==c; }
    }
    private final Column[] columns = new Column[side*side];
    private int clock, lastX, lastZ, travel, fade;
    private double aheadX,aheadZ,pace;
    private long epoch = System.nanoTime();
    private float elapsed() { return Math.min(16000000f, (System.nanoTime()-epoch)*2.0e-8f); }

    public static void changed(BlockPos pos) {
        AnchorAtlas a = cache;
        if (a == null) return;
        int x=pos.getX(), z=pos.getZ();
        a.invalidate(x>>4,z>>4);
        if ((x&15)==0 || (x&15)==15) a.invalidate((x>>4)+((x&15)==0?-1:1), z>>4);
        if ((z&15)==0 || (z&15)==15) a.invalidate(x>>4,(z>>4)+((z&15)==0?-1:1));
    }
    private void invalidate(int x,int z) {
        Column c=columns[index(x,z)];
        if (c!=null && c.known && c.x==x && c.z==z) c.dirty=true;
    }
    private static int texture;
    private static long lastSample;
    private static boolean registered, warned;
    private static AnchorAtlas cache;
    private ClientLevel world;
    private final byte[][] tiles = new byte[4*side*side][];
    private byte[] scratch = new byte[BYTES];
    private final ByteBuffer transfer = ByteBuffer.allocateDirect(BYTES);
    private final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
    private int sections;
    private static final Direction[] SIDES = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

    // Never claim a fixed texture unit. Only the optional Iris builder owns unit allocation.
    public static void bind(Object builder) {
        try {
            Class<?> type = builder.getClass();
            String name = "livingWindAnchors";
            Method has = type.getMethod("hasSampler", String.class);
            if (!Boolean.TRUE.equals(has.invoke(builder, name))) return;
            Method add = type.getMethod("addDynamicSampler", IntSupplier.class, String[].class);
            Object ok = add.invoke(builder, (IntSupplier)AnchorAtlas::id, new String[]{name});
            if (Boolean.FALSE.equals(ok)) return;
            registered = true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            if (!warned) System.err.println("[Living Wind] Optional sampler unavailable: " + error);
            warned = true;
        }
    }

    public static double ready() {
        lastSample = System.nanoTime();
        return registered && texture != 0 && cache != null && cache.world != null ? 1f + cache.elapsed() : 0;
    }

    private static int id() {
        if (texture == 0) {
            texture = GL11C.glGenTextures();
            write(-1, null);
        }
        return texture;
    }

    // Preserve all unpack state touched by other texture uploaders, including PBO use.
    private static void write(int slot, ByteBuffer data) {
        int old = GL11C.glGetInteger(GL11C.GL_TEXTURE_BINDING_2D);
        int row = GL11C.glGetInteger(GL11C.GL_UNPACK_ROW_LENGTH);
        int sx = GL11C.glGetInteger(GL11C.GL_UNPACK_SKIP_PIXELS);
        int sy = GL11C.glGetInteger(GL11C.GL_UNPACK_SKIP_ROWS);
        int pbo = GL11C.glGetInteger(GL21C.GL_PIXEL_UNPACK_BUFFER_BINDING);
        int target = GL11C.GL_TEXTURE_2D;
        try {
            if (pbo != 0) GL15C.glBindBuffer(GL21C.GL_PIXEL_UNPACK_BUFFER, 0);
            GL11C.glPixelStorei(GL11C.GL_UNPACK_ROW_LENGTH, 0);
            GL11C.glPixelStorei(GL11C.GL_UNPACK_SKIP_PIXELS, 0);
            GL11C.glPixelStorei(GL11C.GL_UNPACK_SKIP_ROWS, 0);
            GL11C.glBindTexture(target, texture);
            if (slot < 0) {
                GL11C.glTexParameteri(target, GL11C.GL_TEXTURE_MIN_FILTER, GL11C.GL_NEAREST);
                GL11C.glTexParameteri(target, GL11C.GL_TEXTURE_MAG_FILTER, GL11C.GL_NEAREST);
                GL11C.glTexImage2D(target, 0, GL11C.GL_RGBA8, W, H, 0, GL11C.GL_RGBA,
                        GL11C.GL_UNSIGNED_BYTE, ByteBuffer.allocateDirect(W*H*4));
            } else GL11C.glTexSubImage2D(target, 0, (slot%(side*side))*16, (slot/(side*side))*257,
                    16, 257, GL11C.GL_RGBA, GL11C.GL_UNSIGNED_BYTE, data);
        } finally {
            GL11C.glBindTexture(target, old);
            GL11C.glPixelStorei(GL11C.GL_UNPACK_ROW_LENGTH, row);
            GL11C.glPixelStorei(GL11C.GL_UNPACK_SKIP_PIXELS, sx);
            GL11C.glPixelStorei(GL11C.GL_UNPACK_SKIP_ROWS, sy);
            if (pbo != 0) GL15C.glBindBuffer(GL21C.GL_PIXEL_UNPACK_BUFFER, pbo);
        }
    }

    public static void tick() {
        if (lastSample == 0 && cache == null) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null || System.nanoTime() - lastSample > 3000000000L) {
            if (cache != null) {
                cache = null;
                if (texture != 0) write(-1, null);
            }
            lastSample = 0;
            return;
        }
        if (!registered || texture == 0) {
            if (!warned) System.err.println("[Living Wind] Shader requested anchors but no texture bound. Using fallback.");
            warned = true;
            return;
        }
        int requested=ClientWindConfig.SPATIAL_DISTANCE.get().blocks / 8;
        int transition=ClientWindConfig.SPATIAL_FADE.get();
        if (cache == null || cache.world != mc.level || side!=requested || cache.fade!=transition) {
            boolean reset=cache!=null || side!=requested;
            side=requested;
            W=16*side*side;
            if (reset) write(-1,null);
            cache = new AnchorAtlas();
            cache.world = mc.level;
            cache.fade=transition;
            for (int i=0;i<cache.columns.length;i++) cache.columns[i]=new Column();
        }
        cache.update(BlockPos.containing(mc.gameRenderer.getMainCamera().position()));
    }

    private void update(BlockPos eye) {
        long start = System.nanoTime();
        int dx=eye.getX()-lastX, dz=eye.getZ()-lastZ;
        if (clock>0 && ClientWindConfig.SPATIAL_TRAVEL.get()) {
            double speed=Math.hypot(dx,dz);
            pace=0.70*pace + 0.30*Math.min(4.0,speed);
            if (speed>0) {
                aheadX=dx/speed; aheadZ=dz/speed;
                travel=pace>=0.48 ? 8 : Math.max(3,travel-1);
            } else if (travel>0) travel--;
        } else {
            travel=0;
            pace=0;
        }
        lastX=eye.getX(); lastZ=eye.getZ(); clock++;
        int cx=((lastX+8)>>4)-side/2, cy=((eye.getY()+8)>>4)-2, cz=((lastZ+8)>>4)-side/2;
        var budget=ClientWindConfig.SPATIAL_BUDGET.get();
        int available=budget.sections * (travel>=4 ? 2 : 1);
        sections=0;
        // A column is indivisible: publish every layer before returning to rendering.
        // Soft limits are checked between columns, never between connected segments.
        for(int batch=0;batch<Math.min(12,available*2);batch++) {
            double best=Double.POSITIVE_INFINITY;
            int bx=0,bz=0;
            Column next=null;
            for(int z=cz;z<cz+side;z++) for(int x=cx;x<cx+side;x++) {
                Column c=columns[index(x,z)];
                boolean fresh=!c.matches(x,cy,z);
                int age=clock-c.checked;
                if (!fresh && !c.dirty && age<(c.loaded ? 80 : 6)) continue;
                if (!fresh && !c.dirty && !c.loaded && !world.getChunkSource().hasChunk(x,z)) {
                    c.checked=clock;
                    continue;
                }
                double rx=x*16+8-lastX, rz=z*16+8-lastZ;
                double cost=rx*rx+rz*rz;
                if (travel>0) cost-=14*(rx*aheadX+rz*aheadZ);
                if (!fresh && !c.dirty) cost+=c.loaded ? 30000-age*24 : 10000-age*16;
                if (cost<best) { best=cost; bx=x; bz=z; next=c; }
            }
            if(next==null) break;
            boolean loaded=world.getChunkSource().hasChunk(bx,bz);
            if(!next.known || next.x!=bx || next.z!=bz || !next.loaded) next.born=(int)elapsed();
            next.x=bx; next.y=cy; next.z=bz; next.loaded=loaded;
            next.checked=clock; next.dirty=false; next.known=true;
            for(int y=cy;y<cy+4;y++) refresh(bx,y,bz,next.born);
            if (sections>=available || System.nanoTime()-start>=budget.micros*1000L) break;
        }
    }
    private void refresh(int x,int y,int z,int born) {
        int slot=slot(x,y,z);
        LevelChunkSection section = null;
        if (y*16 >= world.getMinY() && y*16 < world.getMinY()+world.getHeight() && world.getChunkSource().hasChunk(x,z)) {
            var chunk = world.getChunkSource().getChunk(x,z,net.minecraft.world.level.chunk.status.ChunkStatus.FULL,false);
            if (chunk != null) section = chunk.getSections()[y - (world.getMinY() >> 4)];
        }
        boolean scan = section != null && !section.hasOnlyAir() && section.maybeHas(s -> kind(s)!=0);
        if (!scan && tiles[slot]==null) return;
        Arrays.fill(scratch,(byte)0);
        if (scan) {
            sections++;
            key(0,x); key(4,y); key(8,z); key(12,born); scratch[15]=(byte)fade;
            for (int dz=0;dz<16;dz++) for (int dx=0;dx<16;dx++)
                column(section, x*16+dx, y*16, z*16+dz);
        }
        if (!Arrays.equals(tiles[slot],scratch)) {
            transfer.clear(); transfer.put(scratch); transfer.flip();
            write(slot,transfer);
            byte[] old = tiles[slot];
            tiles[slot] = scan ? scratch : null;
            if (scan) scratch = old == null ? new byte[BYTES] : old;
        }

    }

    private void key(int i,int value) {
        scratch[i]=(byte)value; scratch[i+1]=(byte)(value>>8);
        scratch[i+2]=(byte)(value>>16); scratch[i+3]=91;
    }
    private static int kind(BlockState s) {
        if (s.is(Blocks.SUGAR_CANE)) return 1;
        if (s.is(Blocks.BAMBOO)) return 2;
        if (s.is(Blocks.CAVE_VINES) || s.is(Blocks.CAVE_VINES_PLANT)) return 3;
        if (s.is(Blocks.WEEPING_VINES) || s.is(Blocks.WEEPING_VINES_PLANT)) return 4;
        if (s.is(Blocks.TWISTING_VINES) || s.is(Blocks.TWISTING_VINES_PLANT)) return 5;
        if (s.is(Blocks.VINE)) return 6;
        if (s.is(Blocks.LANTERN) && s.getValue(BlockStateProperties.HANGING)) return 9;
        return 0;
    }

    private BlockState at(int x,int y,int z) { return world.getBlockState(cursor.set(x,y,z)); }
    private int backing(int x,int y,int z) {
        for (Direction side : SIDES) {
            int bx=x+side.getStepX(), bz=z+side.getStepZ();
            if (!world.getChunkSource().hasChunk(bx>>4,bz>>4)) continue;
            BlockState b=at(bx,y,bz);
            if (b.is(BlockTags.LEAVES)) return 7;
            if (b.isFaceSturdy(world,cursor,side.getOpposite())) return 8;
        }
        return 0;
    }

    // A cheap column test for plant anchors. Ignore the canopy and thin supports.
    // Probe neighbouring columns below a roof so one supporting block cannot mute a vine.
    private boolean open(int x, int y, int z) {
        if (!world.getChunkSource().hasChunk(x>>4,z>>4)) return false;
        int roof=world.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z);
        if (roof<=y) return true;
        for (int h=y;h<Math.min(y+12,roof);h++) {
            BlockState b=at(x,h,z);
            if (b.isAir() || b.is(BlockTags.FENCES) || b.is(Blocks.IRON_CHAIN) || kind(b)!=0) continue;
            if (com.macatmovie.livingwind.client.ShelterBlockOverrides.blocksWind(world,cursor,b,true)) return false;
        }
        return roof<=y+12;
    }

    private int exposure(int x,int y,int z) {
        if (open(x,y,z)) return 255;
        int clear=0;
        for (Direction side:SIDES)
            if (open(x+side.getStepX(),y,z+side.getStepZ())) clear++;
        return clear*60;
    }

    private void column(LevelChunkSection section,int x,int base,int z) {
        int dx=x&15, dz=z&15;
        for (int y=0;y<16;) {
            int type=kind(section.getBlockState(dx,y,dz));
            if (type==0) { y++; continue; }
            int first=y++;
            while (y<16 && type!=9 && kind(section.getBlockState(dx,y,dz))==type) y++;
            boolean rising=type==1 || type==2 || type==5;
            int anchor=base+(rising ? first : y-1);
            int dir=rising ? -1 : 1;
            int end=anchor;
            if (type!=9) {
                while (Math.abs(end-anchor)<64 && kind(at(x,end+dir,z))==type) end+=dir;
                if (Math.abs(end-anchor)>=64) continue;
            }
            int hold=end;
            int air=exposure(x,end+1,z);
            for (int i=y-1;i>=first;i--) {
                int code=type;
                if (type==6) {
                    if (i==y-1) {
                        for (int h=base+i+1;h<=end;h++) if (backing(x,h,z)!=0) { hold=h-1; break; }
                    }
                    int support=backing(x,base+i,z);
                    if (support!=0) { code=support; hold=base+i-1; }
                }
                int dist=code==7 || code==8 ? 0 : Math.abs(base+i-hold);
                int p=64+4*(dx+16*(dz+16*i));
                scratch[p]=(byte)code; scratch[p+1]=(byte)dist;
                scratch[p+2]=(byte)air;
                scratch[p+3]=(byte)255;
            }
        }
    }
}
