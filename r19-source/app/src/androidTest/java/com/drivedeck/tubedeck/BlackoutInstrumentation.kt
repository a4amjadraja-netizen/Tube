@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package com.drivedeck.tubedeck

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.view.MotionEvent
import android.view.InputDevice
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityNodeInfo
import androidx.annotation.OptIn
import androidx.media3.common.Player
import androidx.media3.ui.PlayerView
import com.drivedeck.tubedeck.data.model.OfflineMedia
import com.drivedeck.tubedeck.data.model.PlaybackContinuationMode
import com.drivedeck.tubedeck.data.model.PlayerMode
import com.drivedeck.tubedeck.data.model.PlaylistItem
import com.drivedeck.tubedeck.data.repository.TubeDeckRepository
import java.io.File

/** Real target-APK tests, excluded from production. No test entry points are added to the app. */
class BlackoutInstrumentation : Instrumentation() {
    private var phase = "transitions"
    private val maskDescription = "Screen blank. Tap to restore video"
    private val repository get() = TubeDeckRepository.get(targetContext)

    override fun onCreate(arguments: Bundle?) {
        super.onCreate(arguments)
        phase = arguments?.getString("phase") ?: phase
        start()
    }

    override fun onStart() {
        try {
            if (phase == "visual") {
                seedHomeFeedFixtures()
                verifyNovaWorkspaceStorage()
                verifyThemeMatrix()
                finish(Activity.RESULT_OK, Bundle().apply { putString("stream", "\nVISUAL_SMOKE_PASSED\n") })
                return
            }
            val fixture = File(targetContext.filesDir, "blackout-fixture.mp4")
            context.assets.open("blackout-fixture.mp4").use { input -> fixture.outputStream().use { output -> input.copyTo(output) } }
            if (phase == "watch-visual") {
                verifyWatchMatrix(fixture)
                finish(Activity.RESULT_OK, Bundle().apply { putString("stream", "\nWATCH_VISUAL_PASSED\n") })
                return
            }
            if (phase == "restart") verifyProcessRestart(fixture) else verifyTransitions(fixture)
            val report = Bundle().apply { putString("stream", "\nBLACKOUT_TESTS_PASSED: $phase\n") }
            finish(Activity.RESULT_OK, report)
        } catch (error: Throwable) {
            // Capture foreground/window ownership at the actual failure, not after
            // the emulator has shut down. Report it even when screenshot checks fail.
            val details = runCatching { failureDiagnostics() }.getOrElse { it.toString() }
            android.util.Log.e("MyTubeBlackout", "Blackout check failed:\\n$details", error)
            finish(Activity.RESULT_CANCELED, Bundle().apply {
                putString("shortMsg", error.stackTraceToString() + "\\nWindow diagnostics:\\n" + details)
            })
        }
    }

    /** Seed stable home cards before MainActivity starts so first-frame captures do not depend on live feed latency. */
    private fun seedHomeFeedFixtures() {
        val preferences = targetContext.getSharedPreferences("tubedeck_prefs", android.content.Context.MODE_PRIVATE)
        val telephony = targetContext.getSystemService(android.content.Context.TELEPHONY_SERVICE) as? android.telephony.TelephonyManager
        val region = com.drivedeck.tubedeck.data.repository.HomeFeedPolicy.country(
            runCatching { telephony?.networkCountryIso }.getOrNull(),
            runCatching { telephony?.simCountryIso }.getOrNull(),
            java.util.Locale.getDefault().country
        )
        val now = System.currentTimeMillis()
        fun encode(items: List<Pair<String, String>>): String {
            val array = org.json.JSONArray()
            items.forEachIndexed { index, (videoId, title) ->
                array.put(org.json.JSONObject().apply {
                    put("videoId", videoId)
                    put("title", title)
                    put("url", "https://www.youtube.com/watch?v=$videoId")
                    put("thumbnailUrl", "https://i.ytimg.com/vi/$videoId/hqdefault.jpg")
                    put("channelTitle", "MyTube QA")
                    put("durationText", "04:32")
                    put("viewCount", 1200L + index)
                    put("watchedAt", 0L)
                })
            }
            return array.toString()
        }
        val relevant = encode(listOf(
            "jNQXAC9IVRw" to "R19 deterministic recommended fixture 01",
            "M7lc1UVf-VE" to "R19 deterministic recommended fixture 02",
            "dQw4w9WgXcQ" to "R19 deterministic recommended fixture 03",
            "9bZkp7q19f0" to "R19 deterministic recommended fixture 04",
            "kJQP7kiw5Fk" to "R19 deterministic recommended fixture 05",
            "3JZ_D3ELwOQ" to "R19 deterministic recommended fixture 06",
            "fJ9rUzIMcZQ" to "R19 deterministic recommended fixture 07",
            "OPf0YbXqDm0" to "R19 deterministic recommended fixture 08"
        ))
        val trending = encode(listOf(
            "L_jWHffIx5E" to "R19 deterministic trending fixture 01",
            "CevxZvSJLk8" to "R19 deterministic trending fixture 02",
            "2Vv-BfVoq4g" to "R19 deterministic trending fixture 03",
            "YQHsXMglC9A" to "R19 deterministic trending fixture 04",
            "JGwWNGJdvx8" to "R19 deterministic trending fixture 05",
            "e-ORhEE9VVg" to "R19 deterministic trending fixture 06",
            "hT_nvWreIhg" to "R19 deterministic trending fixture 07",
            "60ItHLz5WEA" to "R19 deterministic trending fixture 08"
        ))
        preferences.edit()
            .putString("watch_history_json", "[]")
            .putString("recent_searches_json", "[]")
            .putString("home_suggestions_json", relevant)
            .putString("home_suggestions_seed", "::::$region::anon")
            .putLong("home_suggestions_updated", now)
            .putString("home_trending_" + region, trending)
            .putLong("home_trending_" + region + "_updated", now)
            .putString("home_trending_region", region)
            .apply()
        checkpoint("deterministic home feed fixtures seeded")
    }

    /** Emulator-only smoke evidence: actual app windows, not fabricated concept images.
     * This checks rendering and navigation; it is not a reference-image parity test. */
    private fun verifyNovaWorkspaceStorage() {
        val store = com.drivedeck.tubedeck.data.repository.NovaLibrary.get(targetContext)
        val topic = "NOVA CI " + System.nanoTime()
        val key = "nova-ci-" + System.nanoTime()
        val video = com.drivedeck.tubedeck.data.model.HomeVideo(key, "NOVA CI", "https://www.youtube.com/watch?v=abcdefghijk", "")
        var noteId: String? = null
        try {
            onMain {
                store.pin(topic)
                store.pin(topic.uppercase())
                check(store.state.value.topics.count { it.equals(topic, true) } == 1)
                store.toggleLater(video)
                check(store.state.value.later.any { it.videoId == key })
                store.saveNote(null, key, "NOVA CI", 1234L, "First note")
                val note = store.state.value.notes.first { it.videoKey == key }
                noteId = note.id
                store.saveNote(note.id, key, "NOVA CI", 5678L, "Edited note")
                val edited = store.state.value.notes.single { it.videoKey == key }
                check(edited.id == note.id && edited.positionMs == 5678L && edited.text == "Edited note")
                val saved = targetContext.getSharedPreferences("nova_personal_workspace", android.content.Context.MODE_PRIVATE)
                check(saved.getString("topics","")!!.contains(topic))
                check(saved.getString("later","")!!.contains(key))
                check(saved.getString("notes","")!!.contains("Edited note"))
            }
            checkpoint("NOVA pin, watch later and note storage passed")
        } finally {
            onMain {
                store.unpin(topic)
                if (store.state.value.later.any { it.videoId == key }) store.toggleLater(video)
                noteId?.let { store.deleteNote(it) }
            }
        }
    }

    private fun verifyThemeMatrix() {
        val names = listOf("YouTube Classic", "YouTube Desktop", "SmartTube TV", "Cinema", "Glass Midnight",
            "AMOLED Infinity", "Material Expressive", "DriveDeck Automotive Pro", "Netflix Spotlight", "Plex Library", "Kodi Media Hub", "Apple TV Showcase", "VLC Minimal", "Spotify Discovery", "NOVA-Lite", "NOVA-Balanced", "NOVA-Premium", "NOVA-Custom", "AXIS-Lite", "AXIS-Balanced", "AXIS-Premium", "AURA-Lite", "AURA-Balanced", "AURA-Premium")
        val original = repository.settings.value
        val output = File(checkNotNull(targetContext.getExternalFilesDir(null)), "r19-visual").apply { mkdirs() }
        val monitor = addMonitor(MainActivity::class.java.name, null, false)
        val activity = try {
            targetContext.startActivity(Intent(targetContext,MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            checkNotNull(waitForMonitorWithTimeout(monitor,25_000L)) { "MainActivity launch timed out" }
        } finally { removeMonitor(monitor) }
        await("deterministic home feed fixtures", 20_000L) {
            repository.homeSuggestions.value.size >= 8 && repository.homeTrending.value.size >= 8
        }
        val detailsOutput=File(checkNotNull(targetContext.getExternalFilesDir(null)), "r22-details").apply { mkdirs() }
        fun capture(name: String, directory:File=output) {
            await("application window $name", 20_000L) {
                uiAutomation.rootInActiveWindow?.packageName?.toString() == targetContext.packageName
            }
            SystemClock.sleep(850L)
            val bitmap = checkNotNull(uiAutomation.takeScreenshot()) { "No screenshot: $name" }
            try {
                check(bitmap.width > 200 && bitmap.height > 200)
                File(directory,"$name.png").outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG,100,it)) }
            } finally { bitmap.recycle() }
        }
        try {
            for (name in names) {
                val mode = when { name.startsWith("NOVA-") -> "NOVA"; name.startsWith("AXIS-") -> "AXIS"; name.startsWith("AURA-") -> "AURA"; else -> "Standard" }
                val isNova = mode == "NOVA"
                val intensity = if(name=="NOVA-Custom") "Premium" else name.substringAfter("-","Balanced")
                val profile = com.drivedeck.tubedeck.ui.theme.DeckThemeCatalog.get(if(mode!="Standard") original.appearancePreset else name)
                onMain {
                    repository.updateSettings(repository.settings.value.copy(
                        interfaceMode = mode, novaIntensity = if(isNova) intensity else "Balanced",
                        axisIntensity = if(mode=="AXIS") intensity else "Balanced", auraIntensity = if(mode=="AURA") intensity else "Balanced",
                        novaAccentArgb = if(name=="NOVA-Custom") 0xFFD8ABFFL else 0xFFCBF56BL,
                        novaBackgroundArgb = if(name=="NOVA-Custom") 0xFF1B1429L else 0xFF111713L,
                        appearancePreset = if(mode!="Standard") original.appearancePreset else profile.name, themeAccentArgb = profile.accentArgb,
                        themeBackgroundArgb = profile.backgroundArgb, themeTextArgb = profile.textArgb,
                        themeAppearanceMode = "Preset", desktopYoutubeUiEnabled = false,
                        themeMotionEnabled = true, xyAutoCompatibilityMode = false, lowResourceMode = false))
                }
                await("saved theme $name") { val saved = repository.settings.value; saved.interfaceMode == mode && when(mode) { "NOVA" -> saved.novaIntensity == intensity; "AXIS" -> saved.axisIntensity == intensity; "AURA" -> saved.auraIntensity == intensity; else -> saved.appearancePreset == profile.name } }
                for ((orientation,label) in listOf(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT to "portrait",
                    ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE to "landscape")) {
                    onMain { activity.requestedOrientation = orientation }
                    await("orientation $label", 15_000L) {
                        onMain { val cfg = activity.resources.configuration.orientation
                            cfg == if (label == "portrait") android.content.res.Configuration.ORIENTATION_PORTRAIT
                            else android.content.res.Configuration.ORIENTATION_LANDSCAPE }
                    }
                    capture(name.replace(' ','-')+"-"+label)
                    checkpoint("captured $name $label")
                    if(mode=="Standard" || name.endsWith("-Balanced")) {
                        val canonical=if(mode=="Standard")name else mode
                        val settingsTitle=com.drivedeck.tubedeck.ui.theme.InterfaceDetails.of(canonical).settingsTitle
                        val libraryTitle=if(mode=="NOVA")"N / Transfer studio" else com.drivedeck.tubedeck.ui.theme.StandardIdentities.of(canonical).library
                        navigateVisible("settings")
                        await("settings header $name $label") { matchingNode("Screen: "+settingsTitle)!=null }
                        capture(canonical.replace(' ','-')+"-"+label+"-settings",detailsOutput)
                        navigateVisible("downloads")
                        await("downloads header $name $label") { matchingNode("Screen: "+libraryTitle)!=null }
                        capture(canonical.replace(' ','-')+"-"+label+"-downloads",detailsOutput)
                        navigateVisible("home")
                        SystemClock.sleep(500L)
                    }
                }
            }
        } finally { onMain { repository.updateSettings(original); activity.finish() } }
    }

    /** Exercise actual native playback in each interface and both orientations. */
    private fun verifyWatchMatrix(fixture: File) {
        val original = repository.settings.value
        val output = File(checkNotNull(targetContext.getExternalFilesDir(null)), "r21-watch").apply { mkdirs() }
        val names = com.drivedeck.tubedeck.ui.theme.DeckThemeCatalog.presets.map { it.name } + listOf("NOVA", "AXIS", "AURA")
        val originalAccelerometerRotation = runCatching { shellOutput("settings get system accelerometer_rotation").toInt() }.getOrDefault(1)
        val originalUserRotation = runCatching { shellOutput("settings get system user_rotation").toInt() }.getOrDefault(0)
        try {
            // PlayerScreen owns orientation while playback is visible. Keep its sensor policy
            // enabled and rotate the emulator's locked user rotation; directly forcing the
            // Activity orientation races PlayerScreen's LaunchedEffect and produces sideways
            // landscape evidence even though the instrumentation reports a successful capture.
            shellOutput("settings put system accelerometer_rotation 0")
            for (name in names) {
                val independent = name in listOf("NOVA", "AXIS", "AURA")
                val profile = com.drivedeck.tubedeck.ui.theme.DeckThemeCatalog.get(if(independent) original.appearancePreset else name)
                onMain {
                    repository.updateSettings(repository.settings.value.copy(
                        interfaceMode=if(independent) name else "Standard",
                        appearancePreset=profile.name, themeAccentArgb=profile.accentArgb,
                        themeBackgroundArgb=profile.backgroundArgb, themeTextArgb=profile.textArgb,
                        themeAppearanceMode="Preset", desktopYoutubeUiEnabled=false,
                        autoRotatePlayback=true, xyAutoCompatibilityMode=false, lowResourceMode=false,
                        novaIntensity="Balanced",axisIntensity="Balanced",auraIntensity="Balanced"))
                }
                val activity = launchNative(fixture, "Theme player fixture — "+name, followSystemRotation = true)
                try {
                    await("native player ready $name", 25_000L) { onMain { player(activity)?.duration?.let { it>1000L } == true } }
                    for ((userRotation,label) in listOf(0 to "portrait", 1 to "landscape")) {
                        onMain { player(activity)?.pause() }
                        shellOutput("settings put system user_rotation $userRotation")
                        var stableSince = -1L
                        await("stable player orientation $name $label", 15_000L) {
                            onMain {
                                val expected = if (label == "portrait") android.content.res.Configuration.ORIENTATION_PORTRAIT
                                    else android.content.res.Configuration.ORIENTATION_LANDSCAPE
                                val configMatches = activity.resources.configuration.orientation == expected
                                val displayRotation = activity.display?.rotation
                                val rotationMatches = if (label == "portrait") displayRotation == 0 || displayRotation == 2
                                    else displayRotation == 1 || displayRotation == 3
                                val decor = activity.window.decorView
                                val boundsMatch = decor.width > 0 && decor.height > 0 &&
                                    if (label == "portrait") decor.height > decor.width else decor.width > decor.height
                                val sensorPolicyActive = activity.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_SENSOR
                                val matches = configMatches && rotationMatches && boundsMatch && sensorPolicyActive
                                if (matches) {
                                    if (stableSince < 0L) stableSince = SystemClock.uptimeMillis()
                                    SystemClock.uptimeMillis() - stableSince >= 350L
                                } else {
                                    stableSince = -1L
                                    false
                                }
                            }
                        }
                        if(node("Black screen, continue audio")==null) {
                            val center=screenCenter()
                            tap(center.first,center.second)
                        }
                        awaitNode("Black screen, continue audio")
                        val bitmap=checkNotNull(uiAutomation.takeScreenshot())
                        try {
                            val imageOrientationMatches = if (label == "portrait") bitmap.height > bitmap.width else bitmap.width > bitmap.height
                            check(imageOrientationMatches) {
                                "Screenshot buffer orientation mismatch for $name $label: ${bitmap.width}x${bitmap.height}"
                            }
                            File(output,name.replace(' ','-')+"-"+label+".png").outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG,100,it)) }
                        } finally { bitmap.recycle() }
                        checkpoint("native player captured $name $label with stable display rotation")
                    }
                } finally { onMain { activity.finish() } }
            }
        } finally {
            runCatching { shellOutput("settings put system user_rotation $originalUserRotation") }
            runCatching { shellOutput("settings put system accelerometer_rotation $originalAccelerometerRotation") }
            onMain { repository.updateSettings(original) }
        }
    }

    private fun matchingNode(description:String):AccessibilityNodeInfo? {
        fun find(n:AccessibilityNodeInfo):AccessibilityNodeInfo? {
            if(n.isVisibleToUser && n.contentDescription?.toString()?.contains(description)==true)return n
            for(i in 0 until n.childCount)n.getChild(i)?.let{find(it)}?.let{return it}
            return null
        }
        return uiAutomation.rootInActiveWindow?.let(::find)
    }
    private fun navigateVisible(destination:String) {
        val description="Navigate to "+destination
        await(description) { matchingNode(description)!=null }
        val n=checkNotNull(matchingNode(description))
        val rect=Rect().also(n::getBoundsInScreen)
        check(!rect.isEmpty){"Navigation target hidden: "+destination}
        tap(rect.centerX(),rect.centerY())
    }

    private fun checkpoint(stage: String) {
        android.util.Log.i("MyTubeBlackout", "CHECKPOINT phase=$phase stage=$stage")
        sendStatus(0, Bundle().apply { putString("stream", "\nBLACKOUT_CHECKPOINT: $phase — $stage\n") })
    }

    private fun verifyTransitions(fixture: File) {
        check(!repository.screenBlackoutEnabled.value) { "Expected a clear display before the eye button test" }
        checkpoint("launch native player")
        val activity = launchNative(fixture, "Blackout first video")
        await("native player ready") { onMain { player(activity)?.duration?.let { it > 1_000L } == true } }
        val eye = awaitNode("Black screen, continue audio")
        checkpoint("activate blackout eye control")
        tap(eye.centerX(), eye.centerY())
        awaitMask()
        assertBlackPixels()
        checkpoint("opaque blackout screenshot confirmed")
        val center = screenCenter()
        press(center.first, center.second, 900L)
        awaitMask()
        check(onMain { player(activity)?.playWhenReady } == true) { "Long press affected playback" }
        checkpoint("long press consumed; launch manually selected video")
        // The same callback used when a user selects another video must retain the mask.
        val replacement = OfflineMedia("blackout-manual", "Blackout manually selected video", "", "", Uri.fromFile(fixture).toString())
        onMain { invoke(activity, "launchRelatedPlayer", arrayOf(OfflineMedia::class.java), arrayOf(replacement)) }
        await("manually selected video") { onMain { currentMedia(activity).id == "blackout-manual" } }
        awaitMask()
        assertBlackPixels()

        checkpoint("manual video replacement retained blackout")
        // Configure a real playlist continuation, then let Media3 emit STATE_ENDED.
        onMain {
            repository.updateSettings(repository.settings.value.copy(playbackContinuationMode = PlaybackContinuationMode.AUTO_NEXT))
            invoke(activity, "setActivePlaylistId", arrayOf(String::class.java), arrayOf("PL_BLACKOUT_FIXTURE"))
            invoke(activity, "setActivePlaylistItems", arrayOf(List::class.java), arrayOf(listOf(
                PlaylistItem("aqz-KE-bpKQ", "First playlist video"),
                PlaylistItem("jNQXAC9IVRw", "Automatically selected next video")
            )))
            invoke(activity, "setActivePlaylistIndex", arrayOf(Int::class.javaPrimitiveType!!), arrayOf(0))
        }
        SystemClock.sleep(500L)
        await("replacement player ready") { onMain { player(activity)?.duration?.let { it > 1_000L } == true } }
        onMain {
            val p = checkNotNull(player(activity))
            p.seekTo((p.duration - 250L).coerceAtLeast(0L))
            p.play()
        }
        checkpoint("waiting for actual Media3 automatic-next transition")
        await("automatic next video", 20_000L) { onMain { currentMedia(activity).videoId == "jNQXAC9IVRw" } }
        awaitMask()
        assertBlackPixels()
        check(repository.screenBlackoutEnabled.value)
        checkpoint("native Activity finishing before Web host")
        onMain { activity.finish() }
        await("native Activity closing", 10_000L) { activity.isFinishing || activity.isDestroyed }
        SystemClock.sleep(250L)

        checkpoint("automatic-next kept blackout; launch Web host")
        // Switching presentation hosts cannot clear a preference owned by the app window.
        onMain { repository.updateSettings(repository.settings.value.copy(playerMode = PlayerMode.WEB)) }
        // startActivitySync() waits for the UI thread to become idle, which can
        // hang indefinitely when the WebView/Compose host continuously schedules
        // work. Observe the actual Activity launch with a bounded monitor instead.
        // A missing or blocked Web host must still FAIL the regression.
        val webIntent = Intent(targetContext, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse("https://www.youtube.com/watch?v=aqz-KE-bpKQ")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val webMonitor = addMonitor(MainActivity::class.java.name, null, false)
        val web = try {
            targetContext.startActivity(webIntent)
            checkNotNull(waitForMonitorWithTimeout(webMonitor, 20_000L)) {
                "Timed out waiting for Web host MainActivity to launch (20 seconds)"
            }
        } finally {
            removeMonitor(webMonitor)
        }
        checkpoint("Web host Activity launch observed")
        awaitMask()
        assertBlackPixels()
        checkpoint("Web host retained blackout")
        onMain {
            repository.updateSettings(repository.settings.value.copy(playerMode = PlayerMode.NATIVE))
            web.finish()
        }
        await("Web Activity closing", 10_000L) { web.isFinishing || web.isDestroyed }
        SystemClock.sleep(250L)
        check(repository.screenBlackoutEnabled.value) { "Activity replacement cleared blackout" }
        // Leave the preference set; the next instrumentation invocation starts a fresh process.
        sendStatus(0, Bundle().apply { putString("stream", "PASS: eye button; long press ignored; manual selection; actual automatic next; Web host; activity replacement; opaque black pixels.\n") })
    }

    private fun verifyProcessRestart(fixture: File) {
        check(repository.screenBlackoutEnabled.value) { "Blackout was lost after process restart" }
        checkpoint("verify blackout restored after force-stop")
        val activity = launchNative(fixture, "Blackout restored after process restart")
        awaitMask()
        assertBlackPixels()
        await("restored player ready") { onMain { player(activity)?.duration?.let { it > 1_000L } == true } }
        onMain { player(activity)?.seekTo(0L); player(activity)?.play() }
        val center = screenCenter()
        tap(center.first, center.second)
        await("immediate single-tap restore") { !repository.screenBlackoutEnabled.value && node(maskDescription) == null }
        check(onMain { player(activity)?.playWhenReady } == true) { "Unlock tap leaked into play/pause" }
        onMain { activity.finish() }
        sendStatus(0, Bundle().apply { putString("stream", "PASS: process restart retains blackout; single tap instantly restores without pausing playback.\n") })
    }

    private fun launchNative(
        fixture: File,
        title: String,
        followSystemRotation: Boolean = false
    ): NativePlayerActivity {
        val session = onMain {
            repository.updateSettings(repository.settings.value.copy(autoRotatePlayback = followSystemRotation))
            val registry = Class.forName("com.drivedeck.tubedeck.player.PlaybackSessionRegistry")
            registry.getMethod("open").invoke(registry.getField("INSTANCE").get(null)) as String
        }
        val activity = startActivitySync(Intent(targetContext, NativePlayerActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(NativePlayerActivity.EXTRA_SESSION_ID, session)
            putExtra(NativePlayerActivity.EXTRA_MEDIA_ID, title)
            putExtra(NativePlayerActivity.EXTRA_TITLE, title)
            putExtra(NativePlayerActivity.EXTRA_MEDIA_URI, Uri.fromFile(fixture).toString())
        }) as NativePlayerActivity
        if (!followSystemRotation) {
            onMain { activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
        }
        return activity
    }

    private fun shellOutput(command: String): String {
        val descriptor = uiAutomation.executeShellCommand(command)
        return android.os.ParcelFileDescriptor.AutoCloseInputStream(descriptor).bufferedReader().use { it.readText().trim() }
    }

    private fun currentMedia(activity: Activity) = invoke(activity, "getCurrentMedia", emptyArray(), emptyArray()) as OfflineMedia

    private fun invoke(activity: Activity, name: String, types: Array<Class<*>>, values: Array<Any?>): Any? =
        activity.javaClass.getDeclaredMethod(name, *types).apply { isAccessible = true }.invoke(activity, *values)

    private fun player(activity: Activity): Player? {
        fun find(view: View): Player? {
            if (view is PlayerView) return view.player
            if (view is ViewGroup) for (i in 0 until view.childCount) find(view.getChildAt(i))?.let { return it }
            return null
        }
        return find(activity.window.decorView)
    }

    private fun node(description: String): AccessibilityNodeInfo? {
        fun find(n: AccessibilityNodeInfo): AccessibilityNodeInfo? {
            if (n.contentDescription?.toString() == description) return n
            for (i in 0 until n.childCount) n.getChild(i)?.let { find(it) }?.let { return it }
            return null
        }
        return uiAutomation.rootInActiveWindow?.let(::find)
    }

    private fun awaitNode(description: String): Rect {
        var result: Rect? = null
        await(description) { node(description)?.let { n -> result = Rect().also(n::getBoundsInScreen) }; result != null }
        return checkNotNull(result)
    }

    private fun awaitMask() {
        // Immersive bar transitions occasionally make the Compose accessibility
        // window temporarily unavailable on the API 34 emulator. Validate the
        // actual screen pixels as well as the persistent blackout state instead.
        await("blackout preference") { repository.screenBlackoutEnabled.value }
        // The Android compositor may briefly switch from landscape to portrait
        // buffers after a host transition. One black sample is NOT proof that
        // the mask stays black, so require a sustained interval of opaque pixels.
        // A truly uncovered video or Web host still fails after the bounded wait.
        val deadline = SystemClock.uptimeMillis() + 15_000L
        var stableSince = -1L
        while (SystemClock.uptimeMillis() < deadline) {
            if (runCatching { assertBlackPixels() }.isSuccess) {
                val now = SystemClock.uptimeMillis()
                if (stableSince < 0L) stableSince = now
                if (now - stableSince >= 1_500L) return
            } else {
                stableSince = -1L
            }
            SystemClock.sleep(120L)
        }
        // Retain precise failing pixel information if the video is still visible.
        assertBlackPixels()
        error("Blackout did not remain continuously black for 1.5 seconds")
    }

    private fun screenCenter(): Pair<Int, Int> {
        // The overlay has already passed awaitMask() and the opaque-black screenshot
        // assertion. System-bar transitions on Android 14 can briefly clear the active
        // accessibility window; derive touch coordinates from the actual display rather
        // than requiring a second accessibility lookup while that window is changing.
        val screenshot = checkNotNull(uiAutomation.takeScreenshot())
        return try {
            screenshot.width / 2 to screenshot.height / 2
        } finally {
            screenshot.recycle()
        }
    }

    private fun assertBlackPixels() {
        SystemClock.sleep(150L)
        val raw = checkNotNull(uiAutomation.takeScreenshot())
        val bitmap = if (raw.config == Bitmap.Config.HARDWARE) {
            checkNotNull(raw.copy(Bitmap.Config.ARGB_8888, false)).also { raw.recycle() }
        } else raw
        try {
            for (x in listOf(bitmap.width / 4, bitmap.width / 2, 3 * bitmap.width / 4)) {
                for (y in listOf(bitmap.height / 4, bitmap.height / 2, 3 * bitmap.height / 4)) {
                    val pixel = bitmap.getPixel(x, y)
                    check(Color.red(pixel) < 8 && Color.green(pixel) < 8 && Color.blue(pixel) < 8) {
                        "Non-black frame at $x,$y: ARGB=0x${Integer.toHexString(pixel)}; " +
                            "blackoutEnabled=${repository.screenBlackoutEnabled.value}; " +
                            "maskAccessibilityVisible=${node(maskDescription) != null}"
                    }
                }
            }
        } finally {
            bitmap.recycle()
        }
    }

    private fun failureDiagnostics(): String {
        val visiblePackage = uiAutomation.rootInActiveWindow?.packageName ?: "<none>"
        val commands = listOf(
            "dumpsys activity activities",
            "dumpsys window windows"
        )
        val pattern = Regex(
            "ResumedActivity|topResumedActivity|mResumedActivity|mCurrentFocus|" +
                "mFocusedApp|NativePlayerActivity|MainActivity|Playback Blackout|mHasSurface|mAttrs="
        )
        val result = commands.joinToString("\\n") { command ->
            val lines = uiAutomation.executeShellCommand(command).use { descriptor ->
                java.io.FileInputStream(descriptor.fileDescriptor).bufferedReader().use { reader ->
                    reader.lineSequence().filter { pattern.containsMatchIn(it) }
                        .take(40).joinToString("\\n")
                }
            }
            "$command:\\n$lines"
        }
        return "activeAccessibilityPackage=$visiblePackage; blackoutEnabled=" +
            "${repository.screenBlackoutEnabled.value}\\n$result"
    }

    private fun tap(x: Int, y: Int) = press(x, y, 35L)
    private fun press(x: Int, y: Int, holdMs: Long) {
        val down = SystemClock.uptimeMillis()
        val event = MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, x.toFloat(), y.toFloat(), 0)
        event.source = InputDevice.SOURCE_TOUCHSCREEN
        check(uiAutomation.injectInputEvent(event, true)); event.recycle()
        SystemClock.sleep(holdMs)
        val up = MotionEvent.obtain(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, x.toFloat(), y.toFloat(), 0)
        up.source = InputDevice.SOURCE_TOUCHSCREEN
        check(uiAutomation.injectInputEvent(up, true)); up.recycle()
    }

    private fun await(label: String, timeout: Long = 12_000L, test: () -> Boolean) {
        val deadline = SystemClock.uptimeMillis() + timeout
        while (SystemClock.uptimeMillis() < deadline) {
            if (test()) return
            SystemClock.sleep(80L)
        }
        error("Timed out waiting for $label")
    }

    private fun <T> onMain(block: () -> T): T {
        var value: T? = null
        var failure: Throwable? = null
        runOnMainSync { try { value = block() } catch (error: Throwable) { failure = error } }
        failure?.let { throw it }
        @Suppress("UNCHECKED_CAST") return value as T
    }
}
