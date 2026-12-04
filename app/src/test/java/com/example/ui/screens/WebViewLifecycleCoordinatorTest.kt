package com.example.ui.screens

import android.os.Handler
import android.os.Looper
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WebViewLifecycleCoordinatorTest {

    private class FakeLifecycleOwner : LifecycleOwner {
        val registry = LifecycleRegistry(this)
        override val lifecycle: Lifecycle
            get() = registry
    }

    private class FakeWebViewTarget : WebViewLifecycleTarget {
        var resumeCount = 0
        var resumeTimersCount = 0
        var pauseCount = 0
        var pauseTimersCount = 0
        var destroyCount = 0
        val evaluatedScripts = mutableListOf<String>()
        val pendingJsCallbacks = mutableListOf<((String?) -> Unit)?>()

        override fun onResumeWebView() {
            resumeCount++
        }

        override fun resumeTimers() {
            resumeTimersCount++
        }

        override fun onPauseWebView() {
            pauseCount++
        }

        override fun pauseTimers() {
            pauseTimersCount++
        }

        override fun evaluateJavascript(script: String, callback: ((String?) -> Unit)?) {
            evaluatedScripts.add(script)
            pendingJsCallbacks.add(callback)
        }

        override fun destroyWebView() {
            destroyCount++
        }
    }

    private lateinit var owner: FakeLifecycleOwner
    private lateinit var target: FakeWebViewTarget
    private var clearedCount = 0
    private lateinit var coordinator: WebViewLifecycleCoordinator

    @Before
    fun setUp() {
        owner = FakeLifecycleOwner()
        owner.registry.currentState = Lifecycle.State.RESUMED
        target = FakeWebViewTarget()
        clearedCount = 0
        coordinator = WebViewLifecycleCoordinator(
            mainHandler = Handler(Looper.getMainLooper()),
            pauseTimeoutMs = 250L,
            onTargetCleared = { clearedCount++ }
        )
        coordinator.attach(target)
    }

    @Test
    fun `normal pause completes via JS callback once and cancels timeout`() {
        owner.registry.currentState = Lifecycle.State.STARTED
        coordinator.onPause(owner)

        assertEquals(0, target.pauseCount)
        assertEquals(1, target.pendingJsCallbacks.size)

        target.pendingJsCallbacks[0]?.invoke(null)
        assertEquals(1, target.pauseCount)
        assertEquals(1, target.pauseTimersCount)

        shadowOf(Looper.getMainLooper()).idleFor(500, TimeUnit.MILLISECONDS)
        assertEquals(1, target.pauseCount)
        assertEquals(1, target.pauseTimersCount)
    }

    @Test
    fun `stalled JS callback triggers timeout fallback once and ignores late JS callback`() {
        owner.registry.currentState = Lifecycle.State.STARTED
        coordinator.onPause(owner)

        assertEquals(0, target.pauseCount)
        shadowOf(Looper.getMainLooper()).idleFor(250, TimeUnit.MILLISECONDS)

        assertEquals(1, target.pauseCount)
        assertEquals(1, target.pauseTimersCount)

        target.pendingJsCallbacks[0]?.invoke(null)
        assertEquals(1, target.pauseCount)
        assertEquals(1, target.pauseTimersCount)
    }

    @Test
    fun `fast foreground background foreground cancels fallback and ignores stale JS callback`() {
        owner.registry.currentState = Lifecycle.State.STARTED
        coordinator.onPause(owner)

        owner.registry.currentState = Lifecycle.State.RESUMED
        coordinator.onResume(owner)

        assertEquals(1, target.resumeCount)
        assertEquals(1, target.resumeTimersCount)
        assertEquals(0, target.pauseCount)

        // Late JS callback from generation 1 + passing timeout window must not pause WebView
        target.pendingJsCallbacks[0]?.invoke(null)
        shadowOf(Looper.getMainLooper()).idleFor(500, TimeUnit.MILLISECONDS)

        assertEquals(0, target.pauseCount)
        assertEquals(0, target.pauseTimersCount)
    }

    @Test
    fun `rapid pause resume pause isolates generation 1 callback from generation 3`() {
        owner.registry.currentState = Lifecycle.State.STARTED
        coordinator.onPause(owner) // gen 1

        owner.registry.currentState = Lifecycle.State.RESUMED
        coordinator.onResume(owner) // gen 2

        owner.registry.currentState = Lifecycle.State.STARTED
        coordinator.onPause(owner) // gen 3

        // Stale gen 1 JS callback arrives first -> must be ignored, gen 3 timeout must remain intact
        target.pendingJsCallbacks[0]?.invoke(null)
        assertEquals(0, target.pauseCount)

        // Gen 3 JS callback arrives -> pauses once cleanly
        target.pendingJsCallbacks.last()?.invoke(null)
        assertEquals(1, target.pauseCount)
        assertEquals(1, target.pauseTimersCount)
    }

    @Test
    fun `destroy is idempotent across ON_DESTROY and onRelease and cancels pending callbacks`() {
        owner.registry.currentState = Lifecycle.State.STARTED
        coordinator.onPause(owner)

        owner.registry.currentState = Lifecycle.State.DESTROYED
        coordinator.destroy()
        coordinator.destroy() // simulate AndroidView.onRelease after ON_DESTROY

        assertEquals(1, target.destroyCount)
        assertEquals(1, clearedCount)

        // Pending JS callback & timeout after destroy must do nothing
        target.pendingJsCallbacks[0]?.invoke(null)
        shadowOf(Looper.getMainLooper()).idleFor(500, TimeUnit.MILLISECONDS)

        assertEquals(0, target.pauseCount)
        assertEquals(1, target.destroyCount)
        assertTrue(target.evaluatedScripts.isNotEmpty())
    }
}
