package group.taczexpands.client.coremod;

import com.mojang.logging.LogUtils;
import group.taczexpands.client.compat.RendererCapabilities;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

public final class TACZExpandsClientMixinPlugin implements IMixinConfigPlugin {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String SBM_TARGET_CLASS =
            "com.github.mcmodderanchor.simplebedrockmodel.v1.client.handler.FirstPersonRenderHandler";
    private static final String SBM_LEGACY_MIXIN =
            "group.taczexpands.client.mixin.accessor.sbm.LegacyFirstPersonRenderHandlerInvoker";
    private static final String SBM_MODERN_MIXIN =
            "group.taczexpands.client.mixin.accessor.sbm.ModernFirstPersonRenderHandlerInvoker";
    private static volatile SbmLayout sbmLayout = SbmLayout.NOT_DETECTED;

    public static SbmLayout getSbmLayout() {
        return TACZExpandsClientMixinPlugin.detectSbmLayout();
    }

    private static synchronized SbmLayout detectSbmLayout() {
        if (sbmLayout != SbmLayout.NOT_DETECTED) {
            return sbmLayout;
        }
        try {
            ClassNode classNode = readSbmClassNode();
            if (classNode == null) {
                sbmLayout = SbmLayout.UNAVAILABLE;
                LOGGER.info("SimpleBedrockModel first-person renderer is not present");
                return sbmLayout;
            }
            boolean hasLegacyMethod =
                    classNode.methods.stream()
                            .anyMatch(
                                    method ->
                                            method.name.equals("onItemChangedInSameSlot")
                                                    && method.desc.equals(
                                                            "(Lnet/minecraft/world/item/ItemStack;)V"));
            boolean hasModernResetMethod =
                    classNode.methods.stream()
                            .anyMatch(
                                    method ->
                                            method.name.equals("reset")
                                                    && method.desc.equals("()V"));
            boolean hasModernUpdateMethod =
                    classNode.methods.stream()
                            .anyMatch(
                                    method ->
                                            method.name.equals("onClientTick")
                                                    && (method.desc.contains("class_310")
                                                            || method.desc.contains("client/Minecraft")));
            sbmLayout =
                    hasLegacyMethod
                            ? SbmLayout.LEGACY
                            : (hasModernResetMethod && hasModernUpdateMethod
                                    ? SbmLayout.MODERN
                                    : SbmLayout.UNSUPPORTED);
        } catch (IOException exception) {
            sbmLayout = SbmLayout.UNAVAILABLE;
            LOGGER.error(
                    "Unable to inspect SimpleBedrockModel first-person renderer",
                    (Throwable) exception);
        } catch (LinkageError | RuntimeException exception) {
            sbmLayout = SbmLayout.UNAVAILABLE;
            LOGGER.error("Failed to inspect SimpleBedrockModel first-person renderer", exception);
        }
        if (sbmLayout == SbmLayout.LEGACY || sbmLayout == SbmLayout.MODERN) {
            LOGGER.info("Detected SimpleBedrockModel first-person layout: {}", (Object) sbmLayout);
        } else if (sbmLayout == SbmLayout.UNSUPPORTED) {
            LOGGER.error("Unsupported SimpleBedrockModel first-person renderer layout");
        }
        return sbmLayout;
    }

    private static ClassNode readSbmClassNode() throws IOException {
        String resourcePath = SBM_TARGET_CLASS.replace('.', '/') + ".class";
        for (ModContainer mod : FabricLoader.getInstance().getAllMods()) {
            for (Path root : mod.getRootPaths()) {
                Path classFile = root.resolve(resourcePath);
                if (!Files.isRegularFile(classFile)) {
                    continue;
                }
                try (InputStream input = Files.newInputStream(classFile)) {
                    ClassNode classNode = new ClassNode();
                    new ClassReader(input)
                            .accept(classNode, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                    return classNode;
                }
            }
        }
        return null;
    }

    public void onLoad(String mixinPackage) {}

    public String getRefMapperConfig() {
        return null;
    }

    private boolean supportsSbmMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.equals(SBM_LEGACY_MIXIN)) {
            return TACZExpandsClientMixinPlugin.detectSbmLayout() == SbmLayout.LEGACY;
        }
        if (mixinClassName.equals(SBM_MODERN_MIXIN)) {
            return TACZExpandsClientMixinPlugin.detectSbmLayout() == SbmLayout.MODERN;
        }
        return true;
    }

    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    public List<String> getMixins() {
        return null;
    }

    public void preApply(
            String targetClassName,
            ClassNode targetClass,
            String mixinClassName,
            IMixinInfo mixinInfo) {}

    public void postApply(
            String targetClassName,
            ClassNode targetClass,
            String mixinClassName,
            IMixinInfo mixinInfo) {}

    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.startsWith("group.taczexpands.client.mixin.compat.iris.")) {
            var capabilities = RendererCapabilities.current();
            if (mixinClassName.endsWith("MixinSurfaceTerrainBindings")
                    || mixinClassName.endsWith("MixinSurfaceTerrainRenderer"))
                return capabilities.terrainBindings();
            return capabilities.irisViews();
        }
        return supportsSbmMixin(targetClassName, mixinClassName);
    }

    public static enum SbmLayout {
        NOT_DETECTED,
        LEGACY,
        MODERN,
        UNSUPPORTED,
        UNAVAILABLE;
    }
}