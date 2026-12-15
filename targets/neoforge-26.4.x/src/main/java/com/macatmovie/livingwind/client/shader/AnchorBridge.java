package com.macatmovie.livingwind.client.shader;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.util.function.Supplier;

/** Only discover Iris on EP shader preparation. Never use a raw GL name on RenderPearl. */
public final class AnchorBridge {
    private AnchorBridge() {}
    public interface Hook {}
    private static final String IRIS = "net.irisshaders.iris.";
    private static final String NAME = "livingWindAnchors";
    private static Method has, add;
    private static Object binding;
    private static boolean disabled, logged;
    private static GpuTexture texture;
    private static GpuTextureView view;
    private static int width;

    private static Class<?> iris(String name) throws ClassNotFoundException {
        return Class.forName(IRIS + name, false, AnchorBridge.class.getClassLoader());
    }

    public static boolean supported() {
        if (disabled) return false;
        if (binding != null) return true;
        try {
            Class<?> program = iris("samplers.ProgramSamplers");
            if (!Hook.class.isAssignableFrom(program) || program.getMethod("finish").getReturnType()!=void.class)
                throw new IllegalStateException("Iris finish hook missing");
            Class<?> type = iris("gl.sampler.SamplerHolder$TextureBinding");
            Class<?> desc = iris("gl.sampler.GlSampler$Description");
            has = program.getMethod("hasSampler", String.class);
            add = program.getMethod("addTextureSampler", type, boolean.class, String[].class);
            if (has.getReturnType()!=boolean.class || add.getReturnType()!=boolean.class)
                throw new IllegalStateException("Unknown Iris sampler methods");
            Object nearest = desc.getConstructor(boolean.class,boolean.class,boolean.class,boolean.class,boolean.class)
                .newInstance(false,false,false,false,true);
            Object sampler = iris("gl.sampler.GlSampler").getConstructor(desc).newInstance(nearest);
            binding = type.getConstructor(Object.class,Supplier.class,Supplier.class)
                .newInstance(NAME,(Supplier<GpuTextureView>)AnchorBridge::getView,(Supplier<Object>)()->sampler);
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            fail(ex);
            return false;
        }
    }

    static void fail(Throwable ex) {
        if (!disabled) System.err.println("[Living Wind] EP spatial anchors unavailable. Using legacy motion on shader load: "+ex);
        disabled = true;
    }

    public static void bind(Object program) {
        if (binding == null) return;
        try {
            if (!Boolean.TRUE.equals(has.invoke(program,NAME))) return;
            if (view == null) AnchorAtlas.prepareView();
            if (!Boolean.TRUE.equals(add.invoke(program,binding,false,new String[]{NAME})))
                throw new IllegalStateException("Iris rejected anchor binding");
            AnchorAtlas.bound();
            if (!logged) {
                logged = true;
                System.out.println("[Living Wind] Iris registered livingWindAnchors (RenderPearl)");
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            fail(ex);
        }
    }

    private static GpuTextureView getView() {
        // Called inside an active render pass. Never issue commands here.
        return view;
    }

    static boolean allocated() { return view != null; }

    static void allocate(int w,int h) {
        var device = RenderSystem.getDevice();
        if (texture == null || width != w) {
            // COPY_DST | TEXTURE_BINDING, one layer and one mip.
            var next = device.createTexture(NAME,5,GpuFormat.RGBA8_UNORM,w,h,1,1);
            GpuTextureView nextView;
            try { nextView = device.createTextureView(next); }
            catch (RuntimeException | Error error) { next.close(); throw error; }
            if (view != null) view.close();
            if (texture != null) texture.close();
            texture = next;
            view = nextView;
            width = w;
        }
    }

    // Only called by the client tick, outside rendering.
    static void upload(int w,int h,int side,int slot,ByteBuffer data) {
        if (slot < 0) allocate(w,h);
        var encoder = RenderSystem.getDevice().createCommandEncoder();
        if (slot < 0) encoder.writeToTexture(texture,ByteBuffer.allocateDirect(w*h*4),0,0,0,0,w,h);
        else encoder.writeToTexture(texture,data,0,0,(slot%(side*side))*16,(slot/(side*side))*257,16,257);
    }
}
