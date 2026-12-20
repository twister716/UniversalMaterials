package io.github.twister716.unimats.api.material;

import io.github.twister716.unimats.UniMats;
import io.github.twister716.unimats.platform.Platform;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class MaterialGroup {
    private static final Map<ResourceLocation, MaterialGroup> REGISTRY = new LinkedHashMap<>();
    private static final int DEFAULT_COLOR = 0xDBDBDB;
    private static final int DEFAULT_TEXT_COLOR = 0x404040;

    private final ResourceLocation id;
    @Nullable
    private final String modId;
    @Nullable
    private ResourceLocation banner;
    private int gradientStart = DEFAULT_COLOR;
    private int gradientEnd = DEFAULT_COLOR;
    @Nullable
    private ResourceLocation icon;
    private int textColor = DEFAULT_TEXT_COLOR;
    @Nullable
    private Integer textShadowColor;
    private boolean cosmic;
    private boolean rainbowText;

    private MaterialGroup(ResourceLocation id, @Nullable String modId) {
        this.id = id;
        this.modId = modId;
    }

    /**
     * Creates a group whose header is translated from "group.&lt;namespace&gt;.&lt;path&gt;".
     */
    public static MaterialGroup create(ResourceLocation id) {
        return register(new MaterialGroup(id, null));
    }

    /**
     * Returns the group for materials specific to a mod. Its header shows the mod's display name,
     * unless "group.&lt;namespace&gt;.&lt;path&gt;" is translated.
     */
    public static MaterialGroup ofMod(String modId) {
        ResourceLocation id = UniMats.id(modId);
        MaterialGroup existing = REGISTRY.get(id);
        return existing != null ? existing : register(new MaterialGroup(id, modId));
    }

    private static MaterialGroup register(MaterialGroup group) {
        if (REGISTRY.containsKey(group.id)) {
            throw new IllegalArgumentException("Material group already exists: " + group.id);
        }
        REGISTRY.put(group.id, group);
        return group;
    }

    public static Optional<MaterialGroup> get(ResourceLocation id) {
        return Optional.ofNullable(REGISTRY.get(id));
    }

    public static Collection<MaterialGroup> all() {
        return Collections.unmodifiableCollection(REGISTRY.values());
    }

    public ResourceLocation getId() {
        return id;
    }

    /**
     * Translation key of the optional one-line description shown when hovering the header.
     */
    public String getDescriptionKey() {
        return "group." + id.getNamespace() + "." + id.getPath() + ".desc";
    }

    /**
     * Draws the creative tab header with this texture (162x18) instead of the default bar.
     */
    public MaterialGroup withBanner(ResourceLocation texture) {
        this.banner = texture;
        return this;
    }

    /**
     * Draws the default header bar as a horizontal gradient between two RGB colors.
     */
    public MaterialGroup withGradient(int start, int end) {
        this.gradientStart = start;
        this.gradientEnd = end;
        return this;
    }

    /**
     * Shows this item at the left of the creative tab header.
     */
    public MaterialGroup withIcon(String item) {
        this.icon = UniMats.parse(item);
        return this;
    }

    /**
     * Sets the header text color without a shadow.
     */
    public MaterialGroup withTextColor(int color) {
        this.textColor = color;
        this.textShadowColor = null;
        return this;
    }

    /**
     * Sets the header text color and draws a 1px shadow in the given color.
     */
    public MaterialGroup withTextColor(int color, int shadowColor) {
        this.textColor = color;
        this.textShadowColor = shadowColor;
        return this;
    }

    /**
     * Fades the header from the gradient start color into the animated background color of Avaritia's cosmic items.
     */
    public MaterialGroup withCosmicBanner() {
        this.cosmic = true;
        return this;
    }

    /**
     * Draws the header text in animated rainbow colors.
     */
    public MaterialGroup withRainbowText() {
        this.rainbowText = true;
        return this;
    }

    public boolean hasCosmicBanner() {
        return cosmic;
    }

    public boolean hasRainbowText() {
        return rainbowText;
    }

    public boolean isModGroup() {
        return modId != null;
    }

    public Optional<String> getModId() {
        return Optional.ofNullable(modId);
    }

    public Optional<ResourceLocation> getIcon() {
        return Optional.ofNullable(icon);
    }

    public int getTextColor() {
        return textColor;
    }

    public Optional<Integer> getTextShadowColor() {
        return Optional.ofNullable(textShadowColor);
    }

    public int getGradientStart() {
        return gradientStart;
    }

    public int getGradientEnd() {
        return gradientEnd;
    }

    public Optional<ResourceLocation> getBanner() {
        return Optional.ofNullable(banner);
    }

    public Component getDisplayName() {
        if (modId != null) {
            String key = "group." + id.getNamespace() + "." + id.getPath();
            return Language.getInstance().has(key)
                    ? Component.translatable(key)
                    : Component.literal(Platform.INSTANCE.getModDisplayName(modId).orElse(modId));
        }
        return Component.translatable("group." + id.getNamespace() + "." + id.getPath());
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
