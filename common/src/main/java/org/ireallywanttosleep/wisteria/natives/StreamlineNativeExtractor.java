/*
 * Super Resolution
 * Copyright (c) 2026. 187J3X1-114514
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.ireallywanttosleep.wisteria.natives;

import org.ireallywanttosleep.wisteria.Wisteria;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public final class StreamlineNativeExtractor {
    private static final String RESOURCE_ROOT = "/streamline/";

    private StreamlineNativeExtractor() {
    }

    public static Path extract(Path targetDirectory) {
        List<Entry> entries = readIndex();
        if (entries.isEmpty()) {
            return null;
        }
        try {
            Files.createDirectories(targetDirectory);
            for (Entry entry : entries) {
                Path target = targetDirectory.resolve(entry.name);
                if (Files.isRegularFile(target)) {
                    continue;
                }
                try (InputStream source = open(entry.name)) {
                    if (source == null) {
                        Wisteria.LOGGER.error("Streamline library {} is listed but missing from the jar", entry.name);
                        return null;
                    }
                    Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (IOException failure) {
            Wisteria.LOGGER.error("Failed to extract the Streamline runtime into {}", targetDirectory, failure);
            return null;
        }
        Wisteria.LOGGER.info("Streamline runtime available at {}", targetDirectory);
        return targetDirectory;
    }

    private static List<Entry> readIndex() {
        List<Entry> entries = new ArrayList<>();
        try (InputStream index = open("index.txt")) {
            if (index == null) {
                Wisteria.LOGGER.info("No Streamline runtime in this build; Streamline backends stay unavailable");
                return List.of();
            }
            for (String line : new String(index.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                int separator = trimmed.lastIndexOf(' ');
                entries.add(new Entry(trimmed.substring(0, separator)));
            }
        } catch (IOException | RuntimeException failure) {
            Wisteria.LOGGER.error("Failed to read the Streamline runtime index", failure);
            return List.of();
        }
        return entries;
    }

    private static InputStream open(String name) {
        return StreamlineNativeExtractor.class.getResourceAsStream(RESOURCE_ROOT + name);
    }

    private record Entry(String name) {
    }
}
