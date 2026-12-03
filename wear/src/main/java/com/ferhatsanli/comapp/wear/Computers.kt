package com.ferhatsanli.comapp.wear

/** A computer paired on the phone, as `users/{uid}/devices/{id}` lists it. */
internal data class Computer(val id: String, val name: String)

internal object Computers {
    /**
     * Turns the `devices` children (id -> name, the name may be missing) into the watch list:
     * a missing or blank name falls back to the id, and the list is sorted by name.
     */
    fun fromEntries(entries: Map<String, String?>): List<Computer> =
        entries.map { (id, name) -> Computer(id, name?.trim().takeUnless { it.isNullOrEmpty() } ?: id) }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
}
