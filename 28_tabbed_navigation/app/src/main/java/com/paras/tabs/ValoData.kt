package com.paras.tabs

/**
 * One tab = one Role.
 *
 * The tabs are built FROM this enum: Role.entries gives [DUELIST, INITIATOR, CONTROLLER, SENTINEL].
 * So the tab order, the number of tabs (pageCount) and the page content all come from one place.
 * Add a 5th role here and the app gets a 5th tab and a 5th page. Nothing else changes.
 *
 *   tab index 0  <->  page 0  <->  Role.entries[0] = DUELIST
 *   tab index 1  <->  page 1  <->  Role.entries[1] = INITIATOR
 *   ...
 *
 * That "index <-> page <-> role" link is the whole idea of tabbed navigation:
 * a tab is just a button that says "show page N".
 */
enum class Role(val title: String, val tagline: String) {
    DUELIST("Duelists", "Entry fraggers. They take the first fight."),
    INITIATOR("Initiators", "They gather info and set up the team's push."),
    CONTROLLER("Controllers", "Smokes and walls. They cut the map into pieces."),
    SENTINEL("Sentinels", "Defensive experts. They lock down a site and watch flanks."),
}

/** key = the keyboard key the ability is on: C, Q, E or X (ultimate). */
data class Ability(val key: String, val name: String)

data class Agent(
    val id: String,
    val name: String,
    val role: Role,
    val origin: String,
    val abilities: List<Ability>,
)

/**
 * The app's "database": a plain list in code, like in 26_navigation.
 * Because the data is always there, the detail screen only needs the agent's id.
 */
object ValoData {
    val agents = listOf(
        // ---------------- DUELISTS ----------------
        Agent("jett", "Jett", Role.DUELIST, "South Korea", abilities("Cloudburst", "Updraft", "Tailwind", "Blade Storm")),
        Agent("phoenix", "Phoenix", Role.DUELIST, "United Kingdom", abilities("Blaze", "Curveball", "Hot Hands", "Run It Back")),
        Agent("reyna", "Reyna", Role.DUELIST, "Mexico", abilities("Leer", "Devour", "Dismiss", "Empress")),
        // ---------------- INITIATORS --------------
        Agent("sova", "Sova", Role.INITIATOR, "Russia", abilities("Owl Drone", "Shock Bolt", "Recon Bolt", "Hunter's Fury")),
        Agent("skye", "Skye", Role.INITIATOR, "Australia", abilities("Regrowth", "Trailblazer", "Guiding Light", "Seekers")),
        Agent("breach", "Breach", Role.INITIATOR, "Sweden", abilities("Aftershock", "Flashpoint", "Fault Line", "Rolling Thunder")),
        // ---------------- CONTROLLERS -------------
        Agent("brimstone", "Brimstone", Role.CONTROLLER, "USA", abilities("Stim Beacon", "Incendiary", "Sky Smoke", "Orbital Strike")),
        Agent("omen", "Omen", Role.CONTROLLER, "Unknown", abilities("Shrouded Step", "Paranoia", "Dark Cover", "From the Shadows")),
        Agent("viper", "Viper", Role.CONTROLLER, "USA", abilities("Snake Bite", "Poison Cloud", "Toxic Screen", "Viper's Pit")),
        // ---------------- SENTINELS ---------------
        Agent("sage", "Sage", Role.SENTINEL, "China", abilities("Barrier Orb", "Slow Orb", "Healing Orb", "Resurrection")),
        Agent("killjoy", "Killjoy", Role.SENTINEL, "Germany", abilities("Nanoswarm", "Alarmbot", "Turret", "Lockdown")),
        Agent("cypher", "Cypher", Role.SENTINEL, "Morocco", abilities("Trapwire", "Cyber Cage", "Spycam", "Neural Theft")),
    )

    /** What one PAGE shows: only the agents of that page's role. */
    fun agentsFor(role: Role): List<Agent> = agents.filter { it.role == role }

    /** Ids only come from our own list, so first { } is safe here. */
    fun agent(id: String): Agent = agents.first { it.id == id }

    private fun abilities(c: String, q: String, e: String, x: String) = listOf(
        Ability("C", c), Ability("Q", q), Ability("E", e), Ability("X", x),
    )
}
