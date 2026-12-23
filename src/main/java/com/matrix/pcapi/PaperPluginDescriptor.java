package com.matrix.pcapi;

import java.nio.file.Path;

public record PaperPluginDescriptor(
        String jarName,
        String detectedType,
        Path jarPath,
        boolean shimActive
) {}
