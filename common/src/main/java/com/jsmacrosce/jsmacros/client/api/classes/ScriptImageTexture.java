package com.jsmacrosce.jsmacros.client.api.classes;

import com.jsmacrosce.jsmacros.client.JsMacrosClient;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

import java.awt.image.BufferedImage;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Semaphore;

//? if >=26.4 {
/*import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.texture.TextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
*///?} else {
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.jetbrains.annotations.Nullable;
//?}

/**
 * Owns the game texture behind one {@link CustomImage}. Minecraft 26.4 replaced
 * {@code DynamicTexture} with reload-aware texture providers, so registration and uploads differ
 * per target. Keeping that difference here leaves {@link CustomImage} with one code path.
 * <p>
 * Registration and uploads run inline on the client thread. From a thread joined to the client,
 * they are queued and the caller does not wait. From any other thread, the caller waits for them.
 */
abstract class ScriptImageTexture {
    protected final ResourceLocation id;
    protected final int width;
    protected final int height;

    ScriptImageTexture(BufferedImage image, ResourceLocation id) {
        this.id = id;
        this.width = image.getWidth();
        this.height = image.getHeight();
    }

    static ScriptImageTexture create(BufferedImage image, ResourceLocation id) {
        //? if >=26.4 {
        /*ScriptImageTexture texture = new ProviderTexture(image, id);
        *///?} else {
        ScriptImageTexture texture = new DynamicTextureWrapper(image, id);
        //?}
        onClientThread(texture::registerTexture);
        texture.upload(image);
        return texture;
    }

    /** Snapshots the image on the calling thread, then writes it on the client thread. */
    final void upload(BufferedImage image) {
        int[] pixels = readPixels(image);
        onClientThread(() -> writePixels(pixels));
    }

    private static int[] readPixels(BufferedImage image) {
        int width = image.getWidth();
        return image.getRGB(0, 0, width, image.getHeight(), null, 0, width);
    }

    private static void onClientThread(Runnable task) {
        Minecraft client = Minecraft.getInstance();
        if (client.isSameThread()) {
            task.run();
            return;
        }
        if (JsMacrosClient.clientCore.profile.checkJoinedThreadStack()) {
            client.execute(task);
            return;
        }
        Semaphore done = new Semaphore(0);
        Throwable[] failure = {null};
        client.execute(() -> {
            try {
                task.run();
            } catch (Throwable t) {
                failure[0] = t;
            } finally {
                done.release();
            }
        });
        try {
            done.acquire();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            JsMacrosClient.clientCore.profile.logError(e);
            return;
        }
        if (failure[0] != null) {
            throw new CompletionException(failure[0]);
        }
    }

    protected abstract void registerTexture();

    protected abstract void writePixels(int[] pixels);

    //? if >=26.4 {
    /*private static final class ProviderTexture extends ScriptImageTexture implements TextureProvider<ProviderTexture.Reload, TextureResources> {
        private int[] uploadedPixels;
        private @Nullable TextureResources current;

        private ProviderTexture(BufferedImage image, ResourceLocation id) {
            super(image, id);
            uploadedPixels = readPixels(image);
        }

        @Override
        protected void registerTexture() {
            var manager = Minecraft.getInstance().getTextureManager();
            manager.registerProvider(id, this);
            manager.getTexture(id);
        }

        @Override
        protected void writePixels(int[] pixels) {
            if (current == null) {
                uploadedPixels = pixels;
                return;
            }
            try (NativeImage nativeImage = nativePixels(pixels)) {
                nativeImage.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), current.texture());
            }
            uploadedPixels = pixels;
        }

        private NativeImage nativePixels(int[] pixels) {
            NativeImage nativeImage = new NativeImage(width, height, false);
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    nativeImage.setPixel(x, y, pixels[y * width + x]);
                }
            }
            return nativeImage;
        }

        @Override
        public Reload prepareState(ResourceManager manager, ResourceLocation id) {
            return Reload.INSTANCE;
        }

        @Override
        public Reload missingState() {
            return Reload.INSTANCE;
        }

        @Override
        public TextureResources createTexture(Reload reload, ResourceLocation id) {
            try (NativeImage nativeImage = nativePixels(uploadedPixels)) {
                current = TextureResources.from2dImage(id::toString, nativeImage);
                return current;
            }
        }

        @Override
        public void dumpContents(ResourceLocation id, Path path, TextureResources texture) {
            texture.dumpContents(id, path);
        }

        @Override
        public void releaseTexture(TextureResources texture) {
            if (current == texture) current = null;
            texture.close();
        }

        // Reload runs on a worker first; use the last upload when Minecraft recreates the GPU texture.
        private enum Reload implements TextureProvider.IntermediaryResources {
            INSTANCE;

            @Override
            public void close() {
            }
        }
    }
    *///?} else {
    private static final class DynamicTextureWrapper extends ScriptImageTexture {
        private @Nullable DynamicTexture texture;
        private int[] pendingPixels;

        private DynamicTextureWrapper(BufferedImage image, ResourceLocation id) {
            super(image, id);
        }

        @Override
        protected void registerTexture() {
            texture = new DynamicTexture(id.toString(), width, height, true);
            Minecraft.getInstance().getTextureManager().register(id, texture);
            if (pendingPixels != null) {
                writePixels(pendingPixels);
                pendingPixels = null;
            }
        }

        @Override
        protected void writePixels(int[] pixels) {
            if (texture == null) {
                pendingPixels = pixels;
                return;
            }
            NativeImage nativeImage = texture.getPixels();
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    nativeImage.setPixel(x, y, pixels[y * width + x]);
                }
            }
            texture.upload();
        }
    }
    //?}
}
