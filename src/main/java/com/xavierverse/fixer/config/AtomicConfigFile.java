package com.xavierverse.fixer.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

/** 只允許同目錄原子替換，沒有刪除原檔後重寫的降級路徑。 */
final class AtomicConfigFile {
    @FunctionalInterface
    interface Replace {
        void move(Path temp, Path target) throws IOException;
    }

    private final Path path;
    private final Replace replace;

    AtomicConfigFile(Path path) {
        this(path, (temp, target) -> Files.move(temp, target,
                StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING));
    }

    AtomicConfigFile(Path path, Replace replace) {
        this.path = path.toAbsolutePath();
        this.replace = replace;
    }

    Path path() {
        return path;
    }

    String read() throws IOException {
        if (Files.isSymbolicLink(path)) {
            throw new IOException("Refusing to replace a symbolic link: " + path);
        }
        return Files.readString(path);
    }

    /** expected 為 null 只適用於初次建立。避免覆蓋管理員尚未重載的修改。 */
    void write(String expected, String content) throws IOException {
        Path directory = Files.createDirectories(path.getParent());
        Path temp = Files.createTempFile(directory, path.getFileName() + ".", ".tmp");
        try {
            Files.writeString(temp, content);
            String current;
            try {
                current = read();
            } catch (NoSuchFileException missing) {
                current = null;
            }
            if (!Objects.equals(expected, current)) {
                throw new IOException("Configuration changed on disk. Reload before saving.");
            }
            replace.move(temp, path);
        } catch (IOException | RuntimeException failure) {
            try {
                Files.deleteIfExists(temp);
            } catch (IOException cleanup) {
                failure.addSuppressed(cleanup);
            }
            throw failure;
        }
    }
}
