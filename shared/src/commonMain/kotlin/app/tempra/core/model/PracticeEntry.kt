package app.tempra.core.model

import kotlinx.datetime.LocalDate

/** One row of the practice log: `fecha,actividad,estado,detalle`. */
data class PracticeEntry(
    val date: LocalDate,
    val activity: String,
    /** Null means "sin dato". */
    val status: Status?,
    val detail: String,
)
