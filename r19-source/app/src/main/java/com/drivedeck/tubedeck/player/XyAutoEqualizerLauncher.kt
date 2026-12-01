package com.drivedeck.tubedeck.player

import android.app.ActivityOptions
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.graphics.Rect
import android.os.Build
import android.provider.Settings

/**
 * Finds and opens ONLY OEM car sound settings. No app-side audio effects,
 * no shell/ADB, no accessibility service, no root or QUERY_ALL_PACKAGES.
 * Android forbids third-party launch of non-exported/signature-protected panels.
 */
internal object XyAutoEqualizerLauncher {
    private const val PREFS = "mytube_xyauto_sound"
    private const val COMPONENT_KEY = "system_equalizer_component"
    private const val CAR_COMPONENT_KEY = "car_settings_component"

    data class Panel(
        val label: String,
        val component: String,
        val score: Int,
        val directSoundPanel: Boolean
    )

    fun configuredComponent(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(COMPONENT_KEY, "").orEmpty()

    fun configure(context: Context, component: String) {
        val candidate = component.trim()
        require(candidate.isEmpty() || ComponentName.unflattenFromString(candidate) != null) {
            "Invalid Android settings component"
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(COMPONENT_KEY, candidate).apply()
    }

    private fun likelyVendor(packageName: String, appLabel: String): Boolean {
        val pkg = packageName.lowercase()
        val app = appLabel.lowercase()
        if (pkg == "com.android.settings" || pkg.startsWith("com.google.android")) return false
        val vendorNames = listOf("xyauto", "xygala", "xy-auto", "acloud", "autochips",
            "carsetting", "car.settings", "carsettings", "car_setting", "8227", "dsp")
        return vendorNames.any { it in pkg || it in app } ||
            listOf("car settings", "vehicle settings", "car setting", "car audio", "sound settings")
                .any { app.contains(it) }
    }

    private fun candidateScore(activity: ActivityInfo, label: String, appLabel: String): Int {
        val name = label.lowercase()
        val cls = activity.name.lowercase()
        val pkg = activity.packageName.lowercase()
        val app = appLabel.lowercase()
        val sound = listOf("sound setting", "equalizer", "equaliser", "audio setting",
            "audio effects", "dsp setting", "sound effect", "sound control")
        val directName = sound.any { it in name } ||
            listOf("soundactivity", "soundsetting", "equalizer", "equaliser", "eqactivity",
                "dspactivity", "audiosetting").any { it in cls } ||
            name == "eq" || name == "dsp" || name == "sound"
        val car = listOf("car setting", "vehicle setting", "xyauto setting",
            "car configuration").any { it in name || it in app } ||
            listOf("carsetting", "car_setting").any { it in cls }
        if (!directName && !car) return -1
        if (listOf("recorder", "voice", "radio", "video", "music player").any {
                it in name || it in cls
            }) return -1
        val vendor = likelyVendor(pkg, app)
        if (!vendor) return -1
        var score = 0
        if (directName) score += 100
        if (car) score += 38
        if ("equalizer" in name || "equaliser" in name) score += 40
        if ("sound setting" in name) score += 35
        if ("dsp" in name) score += 26
        if (listOf("soundsetting", "soundactivity", "eqactivity", "equalizer", "dspactivity")
                .any { it in cls }) score += 32
        if (listOf("xyauto", "xygala", "carsettings").any { it in pkg }) score += 14
        if (activity.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM != 0)
            score += 6
        return score
    }

    private fun isDirect(activity: ActivityInfo, label: String): Boolean {
        val title = label.lowercase()
        val name = activity.name.lowercase()
        return listOf("equalizer", "equaliser", "sound setting", "audio setting", "dsp", "sound")
            .any { it in title } ||
            listOf("soundactivity", "soundsetting", "eqactivity", "equalizer", "dspactivity")
                .any { it in name }
    }

    /** On-device discovery across public OEM launchers and their exported sub-activities. */
    fun discover(context: Context): List<Panel> {
        val pm = context.packageManager
        val intents = listOf(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_INFO),
            Intent(Settings.ACTION_SOUND_SETTINGS),
            Intent("android.media.action.DISPLAY_AUDIO_EFFECT_CONTROL_PANEL")
        )
        val results = LinkedHashMap<String, Panel>()
        val visibleVendorPackages = LinkedHashSet<String>()

        fun register(info: ActivityInfo?, nameHint: String? = null,
            fromPackageScan: Boolean = false) {
            if (info == null || !info.exported || !info.enabled) return
            val appLabel = runCatching {
                pm.getApplicationLabel(info.applicationInfo).toString()
            }.getOrDefault("")
            val label = nameHint?.takeIf { it.isNotBlank() }
                ?: runCatching { info.loadLabel(pm)?.toString() }.getOrNull().orEmpty()
                    .ifBlank { appLabel }
            // An OEM's other exported Activities sometimes inherit the label
            // "Car Settings" even though they are NOT settings entry screens.
            // When inspecting such a package, require class-name evidence.
            if (fromPackageScan && label.equals(appLabel, ignoreCase = true) &&
                listOf("sound", "equaliz", "dsp", "eqactivity", "carsetting")
                    .none { it in info.name.lowercase() }) return
            val score = candidateScore(info, label, appLabel)
            if (score < 0) return
            val flattened = ComponentName(info.packageName, info.name).flattenToShortString()
            val candidate = Panel(label.ifBlank { "XY AUTO Car Settings" }, flattened,
                score, isDirect(info, label))
            val existing = results[flattened]
            if (existing == null || candidate.score > existing.score) results[flattened] = candidate
            visibleVendorPackages.add(info.packageName)
        }

        @Suppress("DEPRECATION")
        for (intent in intents) {
            val matches = runCatching { pm.queryIntentActivities(intent, 0) }.getOrDefault(emptyList())
            for (match in matches) {
                val info = match.activityInfo ?: continue
                val applicationLabel = runCatching {
                    pm.getApplicationLabel(info.applicationInfo).toString()
                }.getOrDefault("")
                if (likelyVendor(info.packageName, applicationLabel)) {
                    visibleVendorPackages.add(info.packageName)
                }
                register(info, runCatching { match.loadLabel(pm)?.toString() }.getOrNull())
            }
        }
        // OEM sound controls may expose an exported sub-activity without a
        // launcher icon. Android permits inspecting activities of visible packages;
        // this is never an attempt to launch non-exported/private components.
        @Suppress("DEPRECATION")
        for (pkg in visibleVendorPackages) {
            val activities = runCatching {
                pm.getPackageInfo(pkg, PackageManager.GET_ACTIVITIES).activities.orEmpty()
            }.getOrDefault(emptyArray())
            for (info in activities) register(info, fromPackageScan = true)
        }
        return results.values.sortedWith(compareByDescending<Panel> { it.score }
            .thenBy { it.label.lowercase() }).take(16)
    }

    /**
     * Manual backup when a firmware's launcher has an unfamiliar name.
     * Enumerates only Android-visible, exported Activities; on Android 11+
     * MAIN/LAUNCHER is explicitly declared in manifest queries. It never
     * accesses hidden Activities or uses ADB, root, or a replacement EQ.
     * Setting includeAllLaunchers is an explicit user action in the chooser.
     */
    fun manualCandidates(context: Context, includeAllLaunchers: Boolean = false): List<Panel> {
        val pm = context.packageManager
        val candidates = LinkedHashMap<String, Panel>()
        discover(context).forEach { candidates[it.component] = it }
        val intents = listOf(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_INFO),
            Intent(Settings.ACTION_SOUND_SETTINGS)
        )
        @Suppress("DEPRECATION")
        for (intent in intents) {
            val matches = runCatching { pm.queryIntentActivities(intent, 0) }
                .getOrDefault(emptyList())
            for (match in matches) {
                val info = match.activityInfo ?: continue
                if (!info.exported || !info.enabled) continue
                val appName = runCatching {
                    pm.getApplicationLabel(info.applicationInfo).toString()
                }.getOrDefault("")
                val label = runCatching { match.loadLabel(pm)?.toString() }
                    .getOrNull().orEmpty().ifBlank { appName }
                val pkg = info.packageName.lowercase()
                val labelSearch = "$label $appName ${info.name}".lowercase()
                val settingsWords = listOf("setting", "sound", "audio", "car", "vehicle",
                    "8227", "dsp", "equaliz", "equalis", "eq")
                val likely = likelyVendor(info.packageName, appName) ||
                    settingsWords.any { labelSearch.contains(it) } ||
                    pkg == "com.android.settings"
                if (!includeAllLaunchers && !likely) continue
                val flattened = ComponentName(info.packageName, info.name).flattenToShortString()
                if (flattened in candidates) continue
                val isDirect = isDirect(info, label)
                val score = when {
                    isDirect -> 95
                    likelyVendor(info.packageName, appName) -> 45
                    likely -> 28
                    else -> 0
                }
                candidates[flattened] = Panel(
                    label = appName.takeIf { it.isNotBlank() && !it.equals(label, true) }
                        ?.let { "$label ($it)" } ?: label.ifBlank { info.name },
                    component = flattened,
                    score = score,
                    directSoundPanel = isDirect
                )
            }
        }
        return candidates.values.sortedWith(compareByDescending<Panel> { it.score }
            .thenBy { it.label.lowercase() }).take(if (includeAllLaunchers) 250 else 60)
    }

    /** A remembered choice is allowed only if Android still exports it. */
    private fun savedIsLaunchable(context: Context, component: ComponentName): Boolean {
        val pm = context.packageManager
        @Suppress("DEPRECATION")
        val info = runCatching { pm.getActivityInfo(component, 0) }.getOrNull()
            ?: return false
        return info.exported && info.enabled
    }

    // Backward-compatible discovery interface for source diagnostics.
    fun possiblePanels(context: Context): List<Pair<String, String>> =
        manualCandidates(context).map { it.label to it.component }

    private fun open(context: Context, target: ComponentName): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).setComponent(target)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val options = if (Build.VERSION.SDK_INT >= 24 &&
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_FREEFORM_WINDOW_MANAGEMENT)) {
            val metrics = context.resources.displayMetrics
            val width = metrics.widthPixels.coerceAtLeast(400)
            val height = metrics.heightPixels.coerceAtLeast(300)
            val bounds = Rect(width / 7, height / 9, width * 6 / 7, height * 8 / 9)
            ActivityOptions.makeBasic().setLaunchBounds(bounds).toBundle()
        } else null
        return runCatching { context.startActivity(intent, options); true }.getOrDefault(false)
    }

    /**
     * Attempts remembered OEM activity first. On firmware updates rescan;
     * auto-select ONLY when the ranking is unambiguous. Otherwise show an
     * in-app chooser rather than guess which vehicle screen to launch.
     */
    fun launch(context: Context): Boolean {
        val saved = configuredComponent(context)
        val candidates = discover(context)
        // Re-validate a saved component after firmware/app updates. Never
        // launch an arbitrary package from stale or externally edited prefs.
        val chosen = ComponentName.unflattenFromString(saved)
        if (chosen != null && savedIsLaunchable(context, chosen) &&
            open(context, chosen)) return true
        if (saved.isNotBlank()) configure(context, "")
        if (candidates.isEmpty()) return false
        val first = candidates.first()
        val second = candidates.getOrNull(1)
        val clearWinner = first.directSoundPanel &&
            (second == null || first.score - second.score >= 32)
        val onlyOne = candidates.size == 1
        if (!clearWinner && !onlyOne) return false
        val component = ComponentName.unflattenFromString(first.component) ?: return false
        if (open(context, component)) {
            configure(context, first.component)
            return true
        }
        // Sound panel may be exported but permission protected. A single
        // recognized OEM Car Settings launcher is the safe fallback.
        if (first.directSoundPanel) {
            val carSettings = candidates.filterNot { it.directSoundPanel }.singleOrNull()
            val carComponent = carSettings?.let {
                ComponentName.unflattenFromString(it.component)
            }
            if (carSettings != null && carComponent != null && open(context, carComponent)) {
                configure(context, carSettings.component)
                return true
            }
        }
        return false
    }

    /** Launches the vehicle's Car Settings app, distinct from the remembered EQ link. */
    fun configuredCarSettings(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(CAR_COMPONENT_KEY, "").orEmpty()

    fun configureCarSettings(context: Context, component: String) {
        require(component.isEmpty() || ComponentName.unflattenFromString(component) != null)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(CAR_COMPONENT_KEY, component).apply()
    }

    fun launchCarSettings(context: Context): Boolean {
        val pinned = configuredCarSettings(context)
        val remembered = ComponentName.unflattenFromString(pinned)
        if (remembered != null && savedIsLaunchable(context, remembered) &&
            open(context, remembered)) return true
        if (pinned.isNotBlank()) configureCarSettings(context, "")
        val apps = manualCandidates(context, includeAllLaunchers = true)
        val candidates = apps.filter { panel ->
            val name = (panel.label + " " + panel.component).lowercase()
            listOf("car setting", "carsetting", "car_settings", "car.settings",
                "vehicle setting", "xyauto setting", "xy auto setting").any { it in name }
        }.sortedWith(compareBy<Panel> { it.directSoundPanel }.thenByDescending { it.score })
        for (panel in candidates) {
            val component = ComponentName.unflattenFromString(panel.component) ?: continue
            if (savedIsLaunchable(context, component) && open(context, component)) {
                configureCarSettings(context, panel.component)
                return true
            }
        }
        return false
    }

    /** Manual Car Settings link never overrides the manually linked EQ shortcut. */
    fun launchChosenCarSettings(context: Context, component: String): Boolean {
        val entry = manualCandidates(context, includeAllLaunchers = true)
            .firstOrNull { it.component == component } ?: return false
        val target = ComponentName.unflattenFromString(entry.component) ?: return false
        return open(context, target).also { if (it) configureCarSettings(context, entry.component) }
    }

    /** Called only when user deliberately picks a candidate in on-device UI. */
    fun launchChosen(context: Context, component: String): Boolean {
        val entry = manualCandidates(context, includeAllLaunchers = true)
            .firstOrNull { it.component == component } ?: return false
        val target = ComponentName.unflattenFromString(entry.component) ?: return false
        return open(context, target).also { if (it) configure(context, entry.component) }
    }
}
