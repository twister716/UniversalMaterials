package io.github.twister716.unimats.platform;

import java.nio.file.Path;

public record ModSource(String modId, String displayName, Path root) {
}
