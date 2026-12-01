package com.drivedeck.tubedeck

/**
 * Owns logical MyTube navigation history independently from WebView's internal history.
 *
 * Video /watch URLs handled by the native player are deliberately not inserted here. This keeps
 * Android Back deterministic and prevents Browser -> Player -> Browser -> same Player loops.
 */
internal data class NavigationEntry(
    val screen: ActiveScreen,
    val browserUrl: String? = null
)

internal class NavigationCoordinator(initial: NavigationEntry) {
    private val backStack = ArrayDeque<NavigationEntry>()
    private val forwardStack = ArrayDeque<NavigationEntry>()
    private var utilityReturn: NavigationEntry? = null

    var current: NavigationEntry = initial
        private set

    fun navigate(entry: NavigationEntry): NavigationEntry {
        if (entry == current) return current
        if (isUtility(entry.screen)) {
            if (utilityReturn == null) utilityReturn = current
            current = entry
            return current
        }
        if (entry.screen == ActiveScreen.PLAYER && utilityReturn != null &&
            (current.screen == ActiveScreen.DOWNLOADS || current.screen == ActiveScreen.OFFLINE_VAULT)) {
            backStack.add(utilityReturn!!)
            backStack.add(current)
            utilityReturn = null
            current = entry
            forwardStack.clear()
            trim(backStack)
            return current
        }
        utilityReturn?.let { current = it }
        utilityReturn = null
        if (entry.screen == ActiveScreen.HOME || entry.screen == ActiveScreen.MIXES) {
            reset(entry)
            return current
        }
        if (entry == current) return current
        backStack.add(current)
        current = entry
        forwardStack.clear()
        trim(backStack)
        return current
    }

    /**
     * Updates the current route without creating a new Back stop.
     * Used for passive browser URL synchronization after a page commits.
     */
    fun replace(entry: NavigationEntry): NavigationEntry {
        current = entry
        return current
    }

    fun back(): NavigationEntry? {
        utilityReturn?.let {
            utilityReturn = null
            current = it
            return it
        }
        if (current.screen == ActiveScreen.MIXES) {
            reset(NavigationEntry(ActiveScreen.HOME))
            return current
        }
        val previous = backStack.removeLastOrNull() ?: return null
        forwardStack.add(current)
        current = previous
        trim(forwardStack)
        return current
    }

    fun forward(): NavigationEntry? {
        val next = forwardStack.removeLastOrNull() ?: return null
        backStack.add(current)
        current = next
        trim(backStack)
        return current
    }

    fun canGoBack(): Boolean = utilityReturn != null || current.screen == ActiveScreen.MIXES || backStack.isNotEmpty()
    fun canGoForward(): Boolean = forwardStack.isNotEmpty()

    fun reset(entry: NavigationEntry) {
        utilityReturn = null
        backStack.clear()
        forwardStack.clear()
        current = entry
    }

    private fun isUtility(screen: ActiveScreen): Boolean =
        screen == ActiveScreen.SETTINGS || screen == ActiveScreen.DOWNLOADS || screen == ActiveScreen.OFFLINE_VAULT

    private fun trim(stack: ArrayDeque<NavigationEntry>) {
        while (stack.size > MAX_HISTORY) stack.removeFirst()
    }

    private companion object {
        const val MAX_HISTORY = 80
    }
}

