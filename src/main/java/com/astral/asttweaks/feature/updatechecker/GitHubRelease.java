package com.astral.asttweaks.feature.updatechecker;

import net.fabricmc.loader.api.FabricLoader;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * POJO matching the relevant subset of a GitHub release returned by
 * GET /repos/{owner}/{repo}/releases.
 */
public class GitHubRelease {
    /**
     * Releases for different Minecraft versions share one repository, so a release
     * only counts for this build if it ships a jar whose file name contains this
     * marker (e.g. "mc26.1" for ast-tweaks-1.2.0+mc26.1.2.jar).
     */
    public static final String GAME_VERSION_MARKER = computeGameVersionMarker();
    // "mc26.1" must not match "mc26.10"
    private static final Pattern MARKER_PATTERN = Pattern.compile(Pattern.quote(GAME_VERSION_MARKER) + "(?![0-9])");
    // 1.21.1 / 1.21.4 / 1.21.11 のように同じ系列の jar が複数あるので、完全一致する jar を先に探す
    private static final Pattern EXACT_MARKER_PATTERN = Pattern.compile(Pattern.quote("mc" + minecraftVersion()) + "(?![0-9])");

    private String tag_name;
    private String name;
    private String body;
    private String html_url;
    private boolean prerelease;
    private boolean draft;
    private List<Asset> assets;

    public String getTagName() {
        return tag_name;
    }

    public String getName() {
        return name;
    }

    public String getBody() {
        return body;
    }

    public String getHtmlUrl() {
        return html_url;
    }

    public boolean isPrerelease() {
        return prerelease;
    }

    public boolean isDraft() {
        return draft;
    }

    public List<Asset> getAssets() {
        return assets;
    }

    public Optional<Asset> findJarAsset() {
        List<Asset> exact = findJarAssets(EXACT_MARKER_PATTERN);
        if (!exact.isEmpty()) {
            return Optional.of(exact.get(0));
        }
        // 系列で 1 つしか jar が無いときだけ、パッチ番号違いの jar を使う
        List<Asset> series = findJarAssets(MARKER_PATTERN);
        return series.size() == 1 ? Optional.of(series.get(0)) : Optional.empty();
    }

    private List<Asset> findJarAssets(Pattern marker) {
        if (assets == null) {
            return List.of();
        }
        return assets.stream()
                .filter(a -> a.getName() != null)
                .filter(a -> {
                    String n = a.getName().toLowerCase(Locale.ROOT);
                    return n.endsWith(".jar")
                            && marker.matcher(n).find()
                            && !n.contains("-sources") && !n.contains("-dev") && !n.contains("-javadoc");
                })
                .toList();
    }

    private static String minecraftVersion() {
        return FabricLoader.getInstance()
                .getModContainer("minecraft")
                .map(c -> c.getMetadata().getVersion().getFriendlyString())
                .orElse("26.1")
                .toLowerCase(Locale.ROOT);
    }

    private static String computeGameVersionMarker() {
        String mcVersion = minecraftVersion();
        String[] parts = mcVersion.split("\\.");
        String majorMinor = parts.length >= 2 ? parts[0] + "." + parts[1] : mcVersion;
        return "mc" + majorMinor.toLowerCase(Locale.ROOT);
    }

    /**
     * Strip a leading 'v' or 'V' from the tag, returning the version number portion.
     */
    public String getVersionNumber() {
        if (tag_name == null) return null;
        return tag_name.replaceFirst("^[vV]", "").trim();
    }

    public static class Asset {
        private String name;
        private long size;
        private String browser_download_url;
        private String content_type;

        public String getName() {
            return name;
        }

        public long getSize() {
            return size;
        }

        public String getBrowserDownloadUrl() {
            return browser_download_url;
        }

        public String getContentType() {
            return content_type;
        }
    }
}
