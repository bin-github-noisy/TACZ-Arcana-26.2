package group.taczexpands.client.render.paint;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import group.taczexpands.client.paint.PaintPbr;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.client.Minecraft;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import net.minecraft.resources.Identifier;
import java.util.concurrent.Executor;

/** Stable material identity backed by a private resident that owns its GPU texture. */
final class PaintTexture extends AbstractTexture {
    static final Executor COMPOSITOR = Executors.newFixedThreadPool(2, task -> {
        Thread thread = new Thread(task, "Arcana Paint Composer");
        thread.setDaemon(true);
        return thread;
    });
    private PaintInput input;
    private PaintResidentTexture resident;
    private boolean closed;
    private boolean dirty = true;
    private boolean preparePbr;
    private boolean blur;
    private boolean mipmap;
    private CompletableFuture<Prepared> preparation;
    private long touched = -1;
    private long bytes;

    PaintTexture(PaintInput input) {
        this.input = input;
    }

    private void sync() {
        RenderSystem.assertOnRenderThread();
        if (closed) {
            AbstractTexture missing = Minecraft.getInstance().getTextureManager()
                    .getTexture(MissingTextureAtlasSprite.getLocation());
            bindTo(missing);
            return;
        }
        touched = PaintBudget.frame();
        if (preparation == null && (dirty || resident == null)) {
            PaintInput next = input;
            boolean pbr = preparePbr;
            preparePbr = false;
            preparation = CompletableFuture.supplyAsync(() -> prepareMaterial(next, pbr), COMPOSITOR);
            dirty = false;
        }
        installPrepared();
        AbstractTexture source = resident != null ? resident
                : Minecraft.getInstance().getTextureManager().getTexture(input.surface().original());
        bindTo(source);
    }

    private void bindTo(AbstractTexture source) {
        this.texture = source.getTexture();
        this.textureView = source.getTextureView();
        this.sampler = source.getSampler();
    }

    @Override public GpuTexture getTexture() {
        sync();
        return super.getTexture();
    }

    @Override public GpuTextureView getTextureView() {
        sync();
        return super.getTextureView();
    }

    @Override public GpuSampler getSampler() {
        sync();
        return super.getSampler();
    }

    void installPrepared() {
        RenderSystem.assertOnRenderThread();
        if (!closed && preparation != null && preparation.isDone()) {
            Prepared pixels = preparation.join();
            preparation = null;
            try (pixels) {
                PaintResidentTexture next = new PaintResidentTexture(pixels, pixels.patternPbr() ? null : this::requestPbr);
                next.setFilter(blur, mipmap);
                if (resident != null) resident.close();
                resident = next;
                bytes = (long) input.width() * input.height() * 4 * pixels.maps();
            }
        }
    }

    private void requestPbr() {
        if (!closed && input.hasPatternPbr()) {
            preparePbr = true;
            dirty = true;
        }
    }

    private static NativeImage prepare(PaintInput input) {
        return pixels(input, input.compose());
    }

    private static NativeImage pixels(PaintInput input, int[] result) {
        if (result == null) return null;
        NativeImage pixels = new NativeImage(input.width(), input.height(), false);
        boolean complete = false;
        try {
            int[] index = {0};
            for (int y = 0; y < pixels.getHeight(); y++) {
                for (int x = 0; x < pixels.getWidth(); x++) {
                    pixels.setPixelABGR(x, y, PaintResources.swapRedBlue(result[index[0]++]));
                }
            }
            complete = true;
            return pixels;
        } finally {
            if (!complete) pixels.close();
        }
    }

    record Prepared(NativeImage color, NativeImage normal, NativeImage specular, PaintPbr.Sources pbr, boolean patternPbr)
            implements AutoCloseable {
        int maps() { return 1 + (normal == null ? 0 : 1) + (specular == null ? 0 : 1); }
        @Override public void close() {
            color.close();
            if (normal != null) normal.close();
            if (specular != null) specular.close();
        }
    }

    private static Prepared prepareMaterial(PaintInput input, boolean pbr) {
        NativeImage color = prepare(input), normal = null, specular = null;
        boolean complete = false;
        try {
            if (pbr) {
                normal = pixels(input, input.composePbr(true));
                specular = pixels(input, input.composePbr(false));
            }
            Prepared result = new Prepared(color, normal, specular, input.pbr(), pbr);
            complete = true;
            return result;
        } finally {
            if (!complete) {
                color.close();
                if (normal != null) normal.close();
                if (specular != null) specular.close();
            }
        }
    }

    private void discardPreparation() {
        if (preparation != null) {
            preparation.thenAccept(Prepared::close);
            preparation = null;
        }
    }

    void update(PaintInput next) {
        if (closed || input.equals(next)) return;
        discardPreparation();
        input = next;
        preparePbr = false;
        dirty = true;
    }

    PaintInput input() { return input; }

    long touched() {
        return touched;
    }

    void touch() {
        touched = PaintBudget.frame();
    }

    long bytes() {
        return resident == null ? 0 : bytes;
    }

    void releaseResident() {
        discardPreparation();
        preparePbr = false;
        dirty = true;
        if (resident != null) {
            resident.close();
            resident = null;
        }
        bytes = 0;
    }

    void releaseId() {
        if (RenderSystem.isOnRenderThread()) releaseResident();
        else RenderSystem.queueFencedTask(this::releaseResident);
    }

    void setFilter(boolean blur, boolean mipmap) {
        this.blur = blur;
        this.mipmap = mipmap;
        if (resident != null) resident.setFilter(blur, mipmap);
    }

    @Override public void close() {
        if (closed) return;
        closed = true;
        texture = null;
        textureView = null;
        releaseId();
        input = null;
    }
}