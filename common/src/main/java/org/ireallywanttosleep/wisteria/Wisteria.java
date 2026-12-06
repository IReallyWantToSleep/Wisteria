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

package org.ireallywanttosleep.wisteria;

import io.homo.superresolution.api.StreamlineDistribution;
import io.homo.superresolution.core.SuperResolutionConstants;
import org.ireallywanttosleep.wisteria.backend.WisteriaFrameGeneration;
import org.ireallywanttosleep.wisteria.backend.WisteriaLowLatency;
import org.ireallywanttosleep.wisteria.natives.StreamlineNativeExtractor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

/**
 * Shared entry point. Wisteria is the frame-generation companion to Super Resolution: it
 * owns the DLSS-G backends, the Streamline-based Reflex backend and the Streamline runtime
 * itself, and registers them with SR's provider APIs, while SR keeps the presentation
 * pipeline (swapchain, present pacing, present-id/Reflex coupling).
 * <p>
 * The integration is API-only — Wisteria deliberately declares no mixins. Everything it
 * needs is reached through SR's {@code FrameGeneration} / {@code LowLatency} registries,
 * so SR's internals stay free to change.
 */
public final class Wisteria {
    public static final String MOD_ID = "wisteria";
    public static final Logger LOGGER = LoggerFactory.getLogger("Wisteria");

    private static boolean initialized;

    private Wisteria() {
    }

    public static synchronized void init(Path gameDirectory) {
        if (initialized) {
            return;
        }
        initialized = true;
        StreamlineDistribution.provide(
                () -> StreamlineNativeExtractor.extract(
                        SuperResolutionConstants.NATIVE_LIBRARIES_DIR.getPath()
                )
        );
        WisteriaFrameGeneration.register();
        WisteriaLowLatency.register();
    }
}
