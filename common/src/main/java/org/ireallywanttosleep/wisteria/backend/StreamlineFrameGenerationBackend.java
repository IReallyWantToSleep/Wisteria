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

import io.homo.superresolution.api.registry.framegeneration.ExternalFrameGenerationDispatchInput;
import io.homo.superresolution.api.registry.framegeneration.ExternalFrameGenerationDispatchResult;
import io.homo.superresolution.api.registry.framegeneration.FrameGenerationExecutionModel;
import io.homo.superresolution.api.registry.framegeneration.FrameGenerationProvider;
import io.homo.superresolution.api.registry.lowlatency.LowLatencyGroups;
import io.homo.superresolution.common.config.SuperResolutionConfig;
import io.homo.superresolution.common.framegeneration.FrameGenerationMode;
import io.homo.superresolution.common.lowlatency.nv.NVIDIAReflexMode;
import io.homo.superresolution.common.presentation.capture.FrameResources;


public final class StreamlineFrameGenerationBackend implements FrameGenerationProvider {

    @Override
    public FrameGenerationExecutionModel executionModel() {
        return FrameGenerationExecutionModel.EXTERNAL_INTERPOSER;
    }

    @Override
    public void initialize() {
        StreamlineFrameGenerationAdapter.initialize();
    }

    @Override
    public void shutdown() {
        StreamlineFrameGenerationAdapter.shutdown();
    }

    @Override
    public boolean isAvailable() {
        return StreamlineFrameGenerationAdapter.isAvailable();
    }

    @Override
    public int supportedGeneratedFrameCount() {
        return StreamlineFrameGenerationAdapter.supportedGeneratedFrameCount();
    }

    @Override
    public int presentationManagedGeneratedFrameCount(FrameGenerationMode mode) {
        return 0;
    }

    @Override
    public boolean isDependenciesSatisfied() {
        return LowLatencyGroups.NV_REFLEX.getId().equals(SuperResolutionConfig.getLowLatencyMode())
                && SuperResolutionConfig.getNVIDIAReflexMode() != NVIDIAReflexMode.OFF;
    }

    @Override
    public ExternalFrameGenerationDispatchResult prepareExternalFrame(
            ExternalFrameGenerationDispatchInput input
    ) {
        return StreamlineFrameGenerationAdapter.prepareExternalFrame(input);
    }

    @Override
    public void finishExternalFrame(
            FrameResources frameResources,
            ExternalFrameGenerationDispatchResult result
    ) {
        StreamlineFrameGenerationAdapter.finishExternalFrame(frameResources, result);
    }

    @Override
    public void disable() {
        StreamlineFrameGenerationAdapter.disable();
    }
}
