package com.kevan.hangry.domain.calculation

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Which Health Connect drinks count as a day's water: only what other apps recorded. Hangry no
 * longer logs water, but installs that did still have its records there, so those are skipped.
 */
object WaterIntake {

    /** Prefix of the clientRecordId on every HydrationRecord Hangry used to write. */
    const val CLIENT_ID_PREFIX = "hangry-water-"

    /** One HydrationRecord as read from Health Connect. */
    data class Drink(val time: Instant, val source: String, val ml: Double, val clientRecordId: String?)

    /** Hangry's own write: by package, or by our client id (survives a package rename/restore). */
    fun isOwn(drink: Drink, ownPackage: String): Boolean =
        drink.source == ownPackage || drink.clientRecordId?.startsWith(CLIENT_ID_PREFIX) == true

    /**
     * Liters per day from other apps only. Hangry's own records are dropped, and so is any other app's mirror of one of them - same volume within a
     * couple of minutes. A drink another app mirrored is counted once, like meals; two identical
     * glasses from the same app are both kept.
     */
    fun externalDailyLiters(
        drinks: List<Drink>,
        ownPackage: String,
        zone: ZoneId,
        start: LocalDate,
        end: LocalDate
    ): Map<LocalDate, Double> {
        val (own, others) = drinks.partition { isOwn(it, ownPackage) }
        val notMirrors = others.filterNot { d -> own.any { sameDrink(it, d) } }
        val distinct = HealthDedup.dropCrossAppCopies(notMirrors.map {
            HealthDedup.Point(it, it.time, it.source, it.ml.roundToInt().toString())
        })
        return distinct
            .groupBy { it.time.atZone(zone).toLocalDate() }
            .filterKeys { !it.isBefore(start) && !it.isAfter(end) }
            .mapValues { (_, day) -> day.sumOf { it.ml } / 1000.0 }
            .filterValues { it > 0 }
    }

    private fun sameDrink(a: Drink, b: Drink): Boolean =
        a.ml.roundToInt() == b.ml.roundToInt() &&
            abs(Duration.between(a.time, b.time).toMillis()) <= HealthDedup.SAME_APP_TOLERANCE.toMillis()
}
