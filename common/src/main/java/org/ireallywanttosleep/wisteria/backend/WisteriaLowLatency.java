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

import io.homo.superresolution.api.SuperResolutionAPI;
import io.homo.superresolution.api.event.LowLatencyRegisterEvent;
import io.homo.superresolution.api.registry.lowlatency.LowLatencyDescription;
import io.homo.superresolution.api.registry.lowlatency.LowLatencyGroups;
import io.homo.superresolution.api.registry.lowlatency.LowLatencyRegistry;
import io.homo.superresolution.api.utils.Requirement;
import io.homo.superresolution.common.presentation.PresentationBackendManager;
import io.homo.superresolution.common.presentation.api.PresentationBackendType;
import io.homo.superresolution.core.streamline.Streamline;
import net.minecraft.network.chat.Component;
import org.ireallywanttosleep.wisteria.Wisteria;


public final class WisteriaLowLatency {
    public static final String REFLEX_STREAMLINE_ID = "wisteria:reflex_streamline";

    private WisteriaLowLatency() {
    }

    public static void register() {
        SuperResolutionAPI.EVENT_BUS.addListener(LowLatencyRegisterEvent.class, event -> {
            LowLatencyRegistry.register(
                    LowLatencyDescription.builder()
                            .id(REFLEX_STREAMLINE_ID)
                            .displayName(Component.literal("Streamline Reflex"))
                            .group(LowLatencyGroups.NV_REFLEX)
                            .priority(200)
                            .requirement(Requirement.nothing().isTrue(
                                    () -> PresentationBackendManager.isPresentationBackendAvailable(PresentationBackendType.VULKAN)
                                            && Streamline.isSupportedPlatform()
                                            && Streamline.isNativeAvailable()
                                            && Streamline.isInitialized()
                            ))
                            .providerFactory(StreamlineReflexProvider::new)
                            .build()
            );
            Wisteria.LOGGER.info("Registered low latency backend {}", REFLEX_STREAMLINE_ID);
        });
    }
}
