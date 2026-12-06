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
import io.homo.superresolution.api.event.FrameGenerationRegisterEvent;
import io.homo.superresolution.api.registry.framegeneration.FrameGenerationDescription;
import io.homo.superresolution.api.registry.framegeneration.FrameGenerationExecutionModel;
import io.homo.superresolution.api.registry.framegeneration.FrameGenerationGroups;
import io.homo.superresolution.api.registry.framegeneration.FrameGenerationRegistry;
import io.homo.superresolution.api.registry.lowlatency.LowLatencyBinding;
import io.homo.superresolution.api.utils.Requirement;
import io.homo.superresolution.common.config.ConfigSpecType;
import io.homo.superresolution.common.config.special.SpecialConfigDescription;
import io.homo.superresolution.common.lowlatency.LowLatencyDescriptions;
import io.homo.superresolution.core.streamline.Streamline;
import net.minecraft.network.chat.Component;
import org.ireallywanttosleep.wisteria.Wisteria;

import java.util.Optional;

public final class WisteriaFrameGeneration {
    /** DLSS-G through the Streamline interposer, which presents the generated frames itself. */
    public static final String STREAMLINE_ID = "wisteria:streamline";
    /** Cross-platform raw NVNGX DLSS-G, the backend that makes frame generation work on Linux. */
    public static final String NGX_ID = "wisteria:ngx";

    private WisteriaFrameGeneration() {
    }

    private static SpecialConfigDescription<DlssFgBackend> dlssFgBackendOption() {
        return SpecialConfigDescription.of(
                        "dlss_fg_backend",
                        ConfigSpecType.ENUM,
                        DlssFgBackend.AUTO
                )
                .setName(Component.translatable("wisteria.screen.config.special.dlss_fg.backend.name"))
                .setTooltip(Component.translatable("wisteria.screen.config.special.dlss_fg.backend.tooltip"))
                .setClazz(DlssFgBackend.class)
                .setValueNameSupplier(backend ->
                        Optional.of(Component.translatable(backend.translationKey())))
                .setValueSupplier(DlssFgBackend::fromConfig)
                .setItemEnableRequirement(DlssFgBackend::isAvailable)
                .setSaveConsumer(DlssFgBackend::save)
                .setRequiresRestartGame(true);
    }

    public static void register() {
        SuperResolutionAPI.EVENT_BUS.addListener(FrameGenerationRegisterEvent.class, event -> {
            FrameGenerationRegistry.register(
                    FrameGenerationDescription.builder()
                            .id(NGX_ID)
                            .displayName(Component.literal("NVNGX"))
                            .group(FrameGenerationGroups.DLSS_FG)
                            .priority(100)
                            .executionModel(FrameGenerationExecutionModel.APPLICATION_MANAGED_ASYNC)
                            .lowLatencyBinding(LowLatencyBinding.requires(LowLatencyDescriptions.REFLEX_VK_BACKEND_ID))
                            .addOptionDescription(dlssFgBackendOption())
                            .providerFactory(NgxFrameGenerationBackend::new)
                            .build()
            );

            FrameGenerationRegistry.register(
                    FrameGenerationDescription.builder()
                            .id(STREAMLINE_ID)
                            .displayName(Component.literal("Streamline"))
                            .group(FrameGenerationGroups.DLSS_FG)
                            .priority(200)
                            .executionModel(FrameGenerationExecutionModel.EXTERNAL_INTERPOSER)
                            .requirement(Requirement.nothing().isTrue(
                                    () -> Streamline.isSupportedPlatform()
                                            && Streamline.isNativeAvailable()
                                            && Streamline.isInitialized()
                            ))
                            .lowLatencyBinding(LowLatencyBinding.requires(WisteriaLowLatency.REFLEX_STREAMLINE_ID))
                            .addOptionDescription(dlssFgBackendOption())
                            .providerFactory(StreamlineFrameGenerationBackend::new)
                            .build()
            );
            Wisteria.LOGGER.info("Registered frame generation backends {} and {}", STREAMLINE_ID, NGX_ID);
        });
    }
}
