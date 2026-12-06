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

package org.ireallywanttosleep.wisteria.backend;

import io.homo.superresolution.common.config.SuperResolutionConfig;
import io.homo.superresolution.common.framegeneration.FrameGenerationDescriptions;
import io.homo.superresolution.core.streamline.Streamline;

public enum DlssFgBackend {
    AUTO(
            FrameGenerationDescriptions.BACKEND_AUTO_ID,
            "wisteria.screen.config.special.dlss_fg.backend.auto"
    ),
    STREAMLINE(
            WisteriaFrameGeneration.STREAMLINE_ID,
            "wisteria.screen.config.special.dlss_fg.backend.streamline"
    ),
    NVNGX(
            WisteriaFrameGeneration.NGX_ID,
            "wisteria.screen.config.special.dlss_fg.backend.ngx"
    );

    private final String configId;
    private final String translationKey;

    DlssFgBackend(String configId, String translationKey) {
        this.configId = configId;
        this.translationKey = translationKey;
    }

    public String configId() {
        return configId;
    }

    public String translationKey() {
        return translationKey;
    }

    public boolean isAvailable() {
        return this != STREAMLINE
                || (Streamline.isSupportedPlatform() && Streamline.isNativeAvailable());
    }

    public static DlssFgBackend fromConfig() {
        String configured = SuperResolutionConfig.getFrameGenerationBackend();
        for (DlssFgBackend backend : values()) {
            if (backend.configId.equals(configured)) {
                return backend;
            }
        }
        return AUTO;
    }

    public static void save(DlssFgBackend backend) {
        SuperResolutionConfig.setFrameGenerationBackend(backend.configId);
    }
}
