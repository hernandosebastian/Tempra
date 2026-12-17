package app.tempra.core.model

/**
 * Practice status for one activity on one day. Mirrors the paper sheet:
 * ● full, ▲ bien, X nada, — no tenía, "no hago más". See PLAN.md section 5.
 * "Sin dato" (unknown) is represented as a null status, never as a value here.
 */
enum class Status(val csv: String) {
    /** Learned or advanced something new. */
    Full("full"),

    /** Practiced what was already known, nothing new. */
    Good("bien"),

    /** Did not practice. */
    None("nada"),

    /** The activity was not scheduled that day. Csv token to be confirmed. */
    NotScheduled("no_tenia"),

    /** The activity was dropped. Csv token to be confirmed. */
    Retired("no_hago_mas"),
    ;

    companion object {
        fun fromCsv(value: String): Status? = entries.firstOrNull { it.csv == value.trim().lowercase() }
    }
}
