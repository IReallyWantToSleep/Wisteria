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

import io.homo.superresolution.api.registry.framegeneration.FrameGenerationDispatchInput;
import io.homo.superresolution.api.registry.framegeneration.FrameGenerationDispatchResult;
import io.homo.superresolution.api.registry.framegeneration.FrameGenerationExecutionModel;
import io.homo.superresolution.api.registry.framegeneration.FrameGenerationProvider;
import io.homo.superresolution.api.registry.lowlatency.LowLatencyGroups;
import io.homo.superresolution.common.config.SuperResolutionConfig;
import io.homo.superresolution.common.framegeneration.FrameGenerationMode;
import io.homo.superresolution.common.lowlatency.nv.NVIDIAReflexMode;

public final class NgxFrameGenerationBackend implements FrameGenerationProvider {

    @Override
    public FrameGenerationExecutionModel executionModel() {
        return FrameGenerationExecutionModel.APPLICATION_MANAGED_ASYNC;
    }

    @Override
    public void initialize() {
        NgxFrameGenerationAdapter.initialize();
    }

    @Override
    public void shutdownOnFrameGenerationThread() {
        NgxFrameGenerationAdapter.shutdownOnFrameGenerationThread();
    }

    @Override
    public void shutdown() {
        NgxFrameGenerationAdapter.shutdown();
    }

    @Override
    public boolean isAvailable() {
        return NgxFrameGenerationAdapter.isAvailable();
    }

    @Override
    public int supportedGeneratedFrameCount() {
        return NgxFrameGenerationAdapter.supportedGeneratedFrameCount();
    }

    @Override
    public int presentationManagedGeneratedFrameCount(FrameGenerationMode mode) {
        // NGX hands the interpolated frames back for the swapchain to present.
        return Math.min(
                mode.generatedFrameCount(),
                supportedGeneratedFrameCount()
        );
    }

    @Override
    public boolean isDependenciesSatisfied() {
        return LowLatencyGroups.NV_REFLEX.getId().equals(SuperResolutionConfig.getLowLatencyMode())
                && SuperResolutionConfig.getNVIDIAReflexMode() != NVIDIAReflexMode.OFF;
    }

    @Override
    public FrameGenerationDispatchResult dispatchAsync(
            FrameGenerationDispatchInput input
    ) {
        return NgxFrameGenerationAdapter.dispatchAsync(input);
    }

    @Override
    public void disable() {
        NgxFrameGenerationAdapter.disable();
    }
}
