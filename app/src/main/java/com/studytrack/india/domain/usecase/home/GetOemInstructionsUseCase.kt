package com.studytrack.india.domain.usecase.home

import com.studytrack.india.core.data.OemInstructionsCatalog
import com.studytrack.india.core.model.OemBrand
import com.studytrack.india.core.model.OemInstruction
import com.studytrack.india.core.util.OemDetection
import javax.inject.Inject

/**
 * Returns the OemInstruction matching the current device's brand,
 * or the UNKNOWN fallback if no entry exists.
 *
 * Stateless — wraps two pure utilities.
 */
class GetOemInstructionsUseCase @Inject constructor() {
    operator fun invoke(): OemInstruction {
        val brand = OemDetection.detect()
        return OemInstructionsCatalog.INSTRUCTIONS[brand]
            ?: OemInstructionsCatalog.INSTRUCTIONS.getValue(OemBrand.UNKNOWN)
    }
}
