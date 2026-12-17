package io.github.twister716.unimats.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonReader;
import io.github.twister716.unimats.UniMats;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;

/**
 * Reads and writes config files in JSON5, so they can carry "//" comments.
 */
final class CommentedJson {
    private static final Gson COMPACT = new GsonBuilder().disableHtmlEscaping().create();
    private static final String INDENT = "  ";

    private CommentedJson() {
    }

    /**
     * The ".json5" file for the given name, renaming an older ".json" file of the same name if there is one.
     */
    static Path path(Path directory, String name) {
        Path path = directory.resolve(name + ".json5");
        Path legacy = directory.resolve(name + ".json");
        if (!Files.exists(path) && Files.exists(legacy)) {
            try {
                Files.move(legacy, path);
            } catch (IOException e) {
                UniMats.LOGGER.warn("Failed to rename {} to {}", legacy, path, e);
            }
        }
        return path;
    }

    /**
     * Reads the config file, or returns empty when it does not exist yet.
     */
    static <T> Optional<T> load(Gson gson, Path path, Class<T> type) throws IOException {
        if (!Files.exists(path)) {
            return Optional.empty();
        }
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return Optional.ofNullable(read(gson, reader, type));
        }
    }

    static void save(Gson gson, Path path, Object value, Map<String, String> comments) {
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                write(gson, value, comments, writer);
            }
        } catch (IOException e) {
            UniMats.LOGGER.error("Failed to write {}", path, e);
        }
    }

    static <T> T read(Gson gson, Reader reader, Class<T> type) {
        JsonReader json = new JsonReader(reader);
        json.setLenient(true);
        return gson.fromJson(json, type);
    }

    /**
     * Writes the value as indented JSON, putting the comment for a key path such as "unification.loot" above that key.
     */
    static void write(Gson gson, Object value, Map<String, String> comments, Writer writer) throws IOException {
        StringBuilder out = new StringBuilder();
        element(gson.toJsonTree(value), "", 0, comments, out);
        out.append('\n');
        writer.write(out.toString());
    }

    private static void element(JsonElement element, String path, int depth, Map<String, String> comments, StringBuilder out) {
        if (element instanceof JsonObject object) {
            if (object.size() == 0) {
                out.append("{}");
                return;
            }
            out.append("{\n");
            Iterator<Map.Entry<String, JsonElement>> entries = object.entrySet().iterator();
            while (entries.hasNext()) {
                Map.Entry<String, JsonElement> entry = entries.next();
                String child = path.isEmpty() ? entry.getKey() : path + "." + entry.getKey();
                String comment = comments.get(child);
                if (comment != null) {
                    for (String line : comment.split("\n")) {
                        indent(depth + 1, out).append("// ").append(line).append('\n');
                    }
                }
                indent(depth + 1, out).append(COMPACT.toJson(entry.getKey())).append(": ");
                element(entry.getValue(), child, depth + 1, comments, out);
                out.append(entries.hasNext() ? ",\n" : "\n");
            }
            indent(depth, out).append('}');
        } else if (element instanceof JsonArray array) {
            if (array.size() == 0) {
                out.append("[]");
                return;
            }
            out.append("[\n");
            for (int i = 0; i < array.size(); i++) {
                indent(depth + 1, out);
                element(array.get(i), path, depth + 1, comments, out);
                out.append(i < array.size() - 1 ? ",\n" : "\n");
            }
            indent(depth, out).append(']');
        } else {
            out.append(COMPACT.toJson(element));
        }
    }

    private static StringBuilder indent(int depth, StringBuilder out) {
        return out.append(INDENT.repeat(depth));
    }
}
