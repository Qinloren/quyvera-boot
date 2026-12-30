package com.zeeyeh.quyvera.plugin.runtime.discovery;

import com.zeeyeh.quyvera.plugin.runtime.metadata.PluginManifest;
import com.zeeyeh.quyvera.plugin.runtime.metadata.PluginManifestReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 只扫描受管目录 plugins/<id>/<id>.jar，不执行其中的代码.
 * @author Qinloren
 * @date 2026/12/30 13:10
 */
public final class PluginScanner {
    /** 受管插件JAR及解析出的元数据. */
    public record Candidate(Path jar, PluginManifest manifest) {
    }

    private final PluginManifestReader reader;
    public PluginScanner(PluginManifestReader reader) {
        this.reader = Objects.requireNonNull(reader);
    }

    public List<Candidate> scan(Path root) throws IOException {
        List<Candidate> result = new ArrayList<>();
        try (var dirs = Files.list(root)) {
            for (Path dir : dirs.sorted().toList()) {
                if (!Files.isDirectory(dir, LinkOption.NOFOLLOW_LINKS)) {
                    continue;
                }
                String id = dir.getFileName().toString();
                Path jar = dir.resolve(id + ".jar");
                if (!Files.exists(jar, LinkOption.NOFOLLOW_LINKS)) {
                    continue;
                }
                PluginManifest.validateId(id);
                if (!Files.isRegularFile(jar, LinkOption.NOFOLLOW_LINKS)) {
                    throw new IOException("插件JAR不是普通文件: " + jar);
                }
                PluginManifest manifest = reader.read(jar);
                if (!id.equals(manifest.pluginMeta().id())) {
                    throw new IllegalArgumentException("插件目录与ID不一致: " + dir);
                }
                result.add(new Candidate(jar, manifest));
            }
        }
        return List.copyOf(result);
    }
}
