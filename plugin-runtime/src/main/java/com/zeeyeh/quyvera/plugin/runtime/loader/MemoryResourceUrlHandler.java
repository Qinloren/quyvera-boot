package com.zeeyeh.quyvera.plugin.runtime.loader;

import com.zeeyeh.quyvera.plugin.runtime.archive.MemoryJarArchive;
import com.zeeyeh.quyvera.plugin.runtime.constant.MemoryJarConstants;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.*;
import java.util.Objects;
import java.util.UUID;

/**
 * 插件内存资源URL处理器。
 * @author Qinloren
 * @date 2026/12/30 17:28
 */
public final class MemoryResourceUrlHandler extends URLStreamHandler {

    private final MemoryJarArchive archive;
    private final String resourceName;
    private final String resourcePath;

    private MemoryResourceUrlHandler(MemoryJarArchive archive, String resourceName, String resourcePath) {
        this.archive = Objects.requireNonNull(archive);
        this.resourceName = Objects.requireNonNull(resourceName);
        this.resourcePath = Objects.requireNonNull(resourcePath);
    }

    /**
     * 创建指定内存资源对应的URL。
     */
    public static URL create(UUID archiveId, MemoryJarArchive archive, String resourceName) {
        try {
            URI uri = new URI(MemoryJarConstants.RESOURCE_PROTOCOL, null, "/" + archiveId + "/" + resourceName, null);
            return URL.of(uri, new MemoryResourceUrlHandler(archive, resourceName, uri.getRawPath()));
        } catch (URISyntaxException | MalformedURLException e) {
            throw new IllegalArgumentException("创建插件内存资源URL失败", e);
        }
    }

    @Override
    protected URLConnection openConnection(URL url) throws IOException {
        if (!resourcePath.equals(url.getPath())) {
            throw new FileNotFoundException("不支持的插件内存资源路径：" + url.getPath());
        }
        return new MemoryResourceConnection(url, archive, resourceName);
    }

    /**
     * 内存资源连接。
     */
    private static final class MemoryResourceConnection extends URLConnection {
        private final MemoryJarArchive archive;
        private final String resourceName;

        private MemoryResourceConnection(URL url, MemoryJarArchive archive, String resourceName) {
            super(url);
            this.archive = archive;
            this.resourceName = resourceName;
            setUseCaches(false);
        }

        @Override
        public void connect() throws IOException {
            try {
                if (!archive.contains(resourceName)) {
                    throw notFound();
                }
                connected = true;
            } catch (IllegalStateException e) {
                throw new IOException("插件内存归档已经释放", e);
            }
        }

        @Override
        public InputStream getInputStream() throws IOException {
            connect();
            try {
                InputStream input = archive.openResource(resourceName);
                if (input == null) {
                    throw notFound();
                }
                return input;
            } catch (IllegalStateException e) {
                throw new IOException("插件内存归档已经释放", e);
            }
        }
        private FileNotFoundException notFound() {
            return new FileNotFoundException("插件内存资源不存在：" + resourceName);
        }
    }
}