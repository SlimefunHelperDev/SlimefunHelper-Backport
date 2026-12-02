package me.matl114.mixins.hack;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import me.matl114.hacks.modules.render.SkyRender;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.util.ARGB;
import org.joml.Matrix4f;
import org.joml.Vector4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(SkyRenderer.class)
public abstract class SkyRenderingMixin {
    @Shadow
    public abstract void renderEndSky();

    @Unique
    private static final int skyRender$FACE_COUNT = 6;

    @Unique
    private GpuBuffer skyRender$backgroundVertices;

    @Unique
    private AbstractTexture skyRender$loadedBackgroundTexture;

    @Unique
    private int skyRender$backgroundWidth;

    @Unique
    private int skyRender$backgroundHeight;

    @ModifyExpressionValue(
            method = "renderEndSky",
            at =
                    @At(
                            value = "FIELD",
                            target =
                                    "Lnet/minecraft/client/renderer/SkyRenderer;endSkyTexture:Lnet/minecraft/client/renderer/texture/AbstractTexture;"))
    private AbstractTexture skyRender$backgroundTexture(AbstractTexture original) {
        return skyRender$loadedBackgroundTexture != null ? skyRender$loadedBackgroundTexture : original;
    }

    @ModifyArg(
            method = "renderEndSky",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/mojang/blaze3d/systems/RenderPass;setVertexBuffer(ILcom/mojang/blaze3d/buffers/GpuBuffer;)V"),
            index = 1)
    private GpuBuffer skyRender$selectBackgroundVertices(GpuBuffer original) {
        return skyRender$loadedBackgroundTexture != null && skyRender$backgroundVertices != null
                ? skyRender$backgroundVertices
                : original;
    }

    @ModifyArg(
            method = "renderEndSky",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/renderer/DynamicUniforms;writeTransform(Lorg/joml/Matrix4fc;Lorg/joml/Vector4fc;Lorg/joml/Vector3fc;Lorg/joml/Matrix4fc;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"),
            index = 1)
    private Vector4fc tintEndSky(Vector4fc original) {
        var module = SkyRender.INSTANCE;
        return module != null && module.hasCustomColor()
                ? ARGB.vector4fFromARGB32(module.color.get().withAlpha(255))
                : original;
    }

    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void updateCustomSky(
            ClientLevel world, float tickProgress, Camera camera, SkyRenderState state, CallbackInfo ci) {
        var module = SkyRender.INSTANCE;
        var background = module != null ? module.getBackground() : null;
        skyRender$loadedBackgroundTexture =
                background != null ? Minecraft.getInstance().getTextureManager().getTexture(background) : null;
        if (skyRender$loadedBackgroundTexture != null) {
            var texture = skyRender$loadedBackgroundTexture.getTexture();
            if (texture != null) {
                int width = texture.getWidth(0);
                int height = texture.getHeight(0);
                if (width > 0
                        && height > 0
                        && (skyRender$backgroundVertices == null
                                || width != skyRender$backgroundWidth
                                || height != skyRender$backgroundHeight)) {
                    if (skyRender$backgroundVertices != null) {
                        skyRender$backgroundVertices.close();
                    }
                    skyRender$backgroundVertices = skyRender$createBackgroundVertices(width, height);
                    skyRender$backgroundWidth = width;
                    skyRender$backgroundHeight = height;
                }
            }
        }
        if (module == null) return;
        if (module.hasCustomColor()) {
            state.skyColor = module.color.get().withAlpha(255);
        }
        if (module.hasCustomColor() || skyRender$loadedBackgroundTexture != null) {
            state.sunriseAndSunsetColor = 0;
            state.shouldRenderDarkDisc = false;
        }
    }

    @Inject(method = "renderSkyDisc", at = @At("TAIL"))
    private void renderCustomBackground(int color, CallbackInfo ci) {
        if (skyRender$loadedBackgroundTexture != null) {
            renderEndSky();
        }
    }

    @Unique
    private GpuBuffer skyRender$createBackgroundVertices(int textureWidth, int textureHeight) {
        boolean sixTileAtlas = textureWidth % 3 == 0 && textureHeight % 2 == 0 && textureWidth / 3 == textureHeight / 2;
        try (var allocator = ByteBufferBuilder.exactlySized(
                skyRender$FACE_COUNT * 4 * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize())) {
            var builder = new BufferBuilder(allocator, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            for (int face = 0; face < skyRender$FACE_COUNT; face++) {
                int tile =
                        switch (face) {
                            case 0 -> 4; // North
                            case 1 -> 5; // West
                            case 2 -> 2; // South
                            case 3 -> 3; // East
                            case 4 -> 1; // Top
                            case 5 -> 0; // Bottom
                            default -> throw new IllegalStateException("Unexpected sky face: " + face);
                        };
                float minU = sixTileAtlas ? (tile % 3) / 3.0f : 0.0f;
                float maxU = sixTileAtlas ? minU + 1.0f / 3.0f : 1.0f;
                float minV = sixTileAtlas ? (tile / 3) / 2.0f : 0.0f;
                float maxV = sixTileAtlas ? minV + 0.5f : 1.0f;
                var matrix = new Matrix4f();
                switch (face) {
                    case 1 -> matrix.rotationY((float) (Math.PI / 2));
                    case 2 -> matrix.rotationY((float) Math.PI);
                    case 3 -> matrix.rotationY((float) (-Math.PI / 2));
                    case 4 -> matrix.rotationX((float) (Math.PI / 2));
                    case 5 -> matrix.rotationX((float) (-Math.PI / 2));
                }
                builder.addVertex(matrix, -100, 100, -100).setUv(minU, minV).setColor(-1);
                builder.addVertex(matrix, -100, -100, -100).setUv(minU, maxV).setColor(-1);
                builder.addVertex(matrix, 100, -100, -100).setUv(maxU, maxV).setColor(-1);
                builder.addVertex(matrix, 100, 100, -100).setUv(maxU, minV).setColor(-1);
            }
            try (var built = builder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(() -> "SkyRender background", 32, built.vertexBuffer());
            }
        }
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void closeCustomBackground(CallbackInfo ci) {
        skyRender$loadedBackgroundTexture = null;
        if (skyRender$backgroundVertices != null) {
            skyRender$backgroundVertices.close();
            skyRender$backgroundVertices = null;
        }
        skyRender$backgroundWidth = 0;
        skyRender$backgroundHeight = 0;
    }
}
