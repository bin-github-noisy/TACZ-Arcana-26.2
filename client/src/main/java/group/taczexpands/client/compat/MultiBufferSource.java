package group.taczexpands.client.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

public interface MultiBufferSource {
    ThreadLocal<BufferSource> ACTIVE = new ThreadLocal<>();

    VertexConsumer getBuffer(RenderType renderType);

    static BufferSource immediate() {
        return Objects.requireNonNull(ACTIVE.get(), "Tacz buffer requested outside a render submission");
    }

    static BufferSource activeOrNull() {
        return ACTIVE.get();
    }

    static SubmitNodeCollector currentCollector() {
        return Objects.requireNonNull(ACTIVE.get(), "Tacz collector requested outside a render submission").collector;
    }

    static void withCollector(SubmitNodeCollector collector, Runnable renderCall) {
        withCollector(collector, () -> {
            renderCall.run();
            return null;
        });
    }

    static <T> T withCollector(SubmitNodeCollector collector, Supplier<T> renderCall) {
        BufferSource previous = ACTIVE.get();
        ACTIVE.set(new BufferSource(collector));
        try {
            return renderCall.get();
        } finally {
            if (previous == null) {
                ACTIVE.remove();
            } else {
                ACTIVE.set(previous);
            }
        }
    }

    final class BufferSource implements MultiBufferSource {
        private final SubmitNodeCollector collector;
        private final Map<RenderType, DeferredVertexConsumer> consumers = new IdentityHashMap<>();

        public BufferSource(SubmitNodeCollector collector) {
            this.collector = collector;
        }

        @Override
        public VertexConsumer getBuffer(RenderType renderType) {
            return this.consumers.computeIfAbsent(renderType, this::createConsumer);
        }

        private DeferredVertexConsumer createConsumer(RenderType renderType) {
            DeferredVertexConsumer consumer = new DeferredVertexConsumer();
            this.collector.submitCustomGeometry(new PoseStack(), renderType, (pose, target) -> consumer.replay(target));
            return consumer;
        }

        public void endBatch() {
            this.consumers.clear();
        }

        public void endBatch(RenderType renderType) {
            this.consumers.remove(renderType);
        }
    }

    final class DeferredVertexConsumer implements VertexConsumer {
        private final List<Vertex> vertices = new ArrayList<>();
        private Vertex current;

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            this.finishVertex();
            this.current = new Vertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            Vertex vertex = this.requireCurrent();
            vertex.color = (a & 255) << 24 | (r & 255) << 16 | (g & 255) << 8 | b & 255;
            vertex.hasColor = true;
            return this;
        }

        @Override
        public VertexConsumer setColor(int color) {
            Vertex vertex = this.requireCurrent();
            vertex.color = color;
            vertex.hasColor = true;
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            Vertex vertex = this.requireCurrent();
            vertex.u = u;
            vertex.v = v;
            vertex.hasUv = true;
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            Vertex vertex = this.requireCurrent();
            vertex.uv1u = u;
            vertex.uv1v = v;
            vertex.hasUv1 = true;
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            Vertex vertex = this.requireCurrent();
            vertex.uv2u = u;
            vertex.uv2v = v;
            vertex.hasUv2 = true;
            return this;
        }

        @Override
        public VertexConsumer setUv3(float u, float v) {
            Vertex vertex = this.requireCurrent();
            vertex.uv3u = u;
            vertex.uv3v = v;
            vertex.hasUv3 = true;
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            Vertex vertex = this.requireCurrent();
            vertex.normalX = x;
            vertex.normalY = y;
            vertex.normalZ = z;
            vertex.hasNormal = true;
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            Vertex vertex = this.requireCurrent();
            vertex.lineWidth = width;
            vertex.hasLineWidth = true;
            return this;
        }

        private Vertex requireCurrent() {
            return Objects.requireNonNull(this.current, "Vertex attributes supplied before a position");
        }

        private void finishVertex() {
            if (this.current != null) {
                this.vertices.add(this.current);
                this.current = null;
            }
        }

        private void replay(VertexConsumer target) {
            this.finishVertex();
            for (Vertex vertex : this.vertices) {
                target.addVertex(vertex.x, vertex.y, vertex.z);
                if (vertex.hasColor) {
                    target.setColor(vertex.color);
                }
                if (vertex.hasUv) {
                    target.setUv(vertex.u, vertex.v);
                }
                if (vertex.hasUv1) {
                    target.setUv1(vertex.uv1u, vertex.uv1v);
                }
                if (vertex.hasUv2) {
                    target.setUv2(vertex.uv2u, vertex.uv2v);
                }
                if (vertex.hasUv3) {
                    target.setUv3(vertex.uv3u, vertex.uv3v);
                }
                if (vertex.hasNormal) {
                    target.setNormal(vertex.normalX, vertex.normalY, vertex.normalZ);
                }
                if (vertex.hasLineWidth) {
                    target.setLineWidth(vertex.lineWidth);
                }
            }
        }

        private static final class Vertex {
            private final float x;
            private final float y;
            private final float z;
            private int color;
            private float u;
            private float v;
            private int uv1u;
            private int uv1v;
            private int uv2u;
            private int uv2v;
            private float uv3u;
            private float uv3v;
            private float normalX;
            private float normalY;
            private float normalZ;
            private float lineWidth;
            private boolean hasColor;
            private boolean hasUv;
            private boolean hasUv1;
            private boolean hasUv2;
            private boolean hasUv3;
            private boolean hasNormal;
            private boolean hasLineWidth;

            private Vertex(float x, float y, float z) {
                this.x = x;
                this.y = y;
                this.z = z;
            }
        }
    }
}