package com.inza.twoh.command.agent.local;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Server weights are optional. Never download, extract or replace a user's files. */
public final class ModelFiles {
    private static volatile Path directory;

    private ModelFiles() {}

    /** Called before the interpreter is first initialized, including on integrated servers. */
    public static void useServerDirectory(Path path) {
        directory = path;
    }

    static InputStream open(String resource) throws IOException {
        Path folder = directory;
        if (folder == null) {
            // Standalone evaluation tools may supply a private classpath of trial weights.
            folder = Paths.get("config", "twoh-agent", "models");
            if (!Files.exists(folder)) {
                InputStream trial = ModelFiles.class.getResourceAsStream(resource);
                if (trial != null) return trial;
            }
        }
        Path file = folder.resolve(resource.substring(resource.lastIndexOf('/') + 1));
        if (!Files.isRegularFile(file)) throw new IOException("Install optional TWOH model: " + file.toAbsolutePath());
        return Files.newInputStream(file);
    }
}
