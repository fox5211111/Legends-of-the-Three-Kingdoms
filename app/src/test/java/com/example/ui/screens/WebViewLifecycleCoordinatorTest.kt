package com.example.ui.screens

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.WebView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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

    private class FakeWebViewTarget(
        var pageUrl: String? = "https://www.sanguosha.com/"
    ) : WebViewLifecycleTarget {
        var resumeCount = 0
        var resumeTimersCount = 0
        var pauseCount = 0
        var pauseTimersCount = 0
        var destroyCount = 0
        var lastDestroyReason: DestroyReason? = null
        val destroyReasons = mutableListOf<DestroyReason>()
        val loadedUrls = mutableListOf<String>()
        var reloadCount = 0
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

        override fun loadUrl(url: String) {
            pageUrl = url
            loadedUrls.add(url)
        }

        override fun reload() {
            reloadCount++
        }

        override fun currentUrl(): String? = pageUrl

        override fun destroyWebView(reason: DestroyReason) {
            destroyCount++
            lastDestroyReason = reason
            destroyReasons.add(reason)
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
        coordinator.destroy(DestroyReason.NORMAL)
        coordinator.destroy(DestroyReason.NORMAL) // simulate AndroidView.onRelease after ON_DESTROY

        assertEquals(1, target.destroyCount)
        assertEquals(DestroyReason.NORMAL, target.lastDestroyReason)
        assertEquals(1, clearedCount)

        // Pending JS callback & timeout after destroy must do nothing
        target.pendingJsCallbacks[0]?.invoke(null)
        shadowOf(Looper.getMainLooper()).idleFor(500, TimeUnit.MILLISECONDS)

        assertEquals(0, target.pauseCount)
        assertEquals(1, target.destroyCount)
        assertTrue(target.evaluatedScripts.isNotEmpty())
    }

    @Test
    fun `renderer gone safely destroys old instance once without normal loadUrl cleanup`() {
        val sessionManager = GameWebViewSessionManager()
        val sessionId = sessionManager.currentSessionId

        val handled = sessionManager.onRenderProcessGone(
            sessionId = sessionId,
            didCrash = true,
            coordinator = coordinator
        )

        assertTrue(handled)
        assertEquals(1, target.destroyCount)
        assertEquals(DestroyReason.RENDERER_GONE, target.lastDestroyReason)
        assertTrue(target.loadedUrls.isEmpty())
        assertEquals(1, clearedCount)
        assertNull(coordinator.activeTarget())
        assertEquals(WebViewErrorState.RendererGone(didCrash = true), sessionManager.errorState)

        // Subsequent onRelease / ON_DESTROY must not destroy the same WebView again
        coordinator.destroy(DestroyReason.NORMAL)
        assertEquals(1, target.destroyCount)
    }

    @Test
    fun `destroyed instance ignores subsequent resume pause and JS callbacks`() {
        val sessionManager = GameWebViewSessionManager()
        sessionManager.onRenderProcessGone(
            sessionId = sessionManager.currentSessionId,
            didCrash = false,
            coordinator = coordinator
        )

        val scriptsBefore = target.evaluatedScripts.size
        coordinator.onPause(owner)
        coordinator.onResume(owner)
        shadowOf(Looper.getMainLooper()).idleFor(500, TimeUnit.MILLISECONDS)

        assertEquals(0, target.pauseCount)
        assertEquals(0, target.resumeCount)
        assertEquals(scriptsBefore, target.evaluatedScripts.size)
    }

    @Test
    fun `renderer gone does not auto recreate until explicit user retry and ignores duplicate clicks`() {
        val sessionManager = GameWebViewSessionManager()
        val firstSessionId = sessionManager.currentSessionId

        sessionManager.onRenderProcessGone(
            sessionId = firstSessionId,
            didCrash = true,
            coordinator = coordinator
        )

        // Lifecycle transitions while error overlay is displayed must not auto-recover
        owner.registry.currentState = Lifecycle.State.STARTED
        coordinator.onPause(owner)
        owner.registry.currentState = Lifecycle.State.RESUMED
        coordinator.onResume(owner)
        assertEquals(firstSessionId, sessionManager.currentSessionId)
        assertEquals(WebViewErrorState.RendererGone(didCrash = true), sessionManager.errorState)

        // User rapidly taps retry twice -> only one new session ID is created
        sessionManager.retry(coordinator)
        sessionManager.retry(coordinator)

        assertEquals(firstSessionId + 1L, sessionManager.currentSessionId)
        assertEquals(WebViewErrorState.None, sessionManager.errorState)
    }

    @Test
    fun `new session syncs with resumed activity pauses resumes normally and ignores old onRelease`() {
        val sessionManager = GameWebViewSessionManager()
        val oldSessionId = sessionManager.currentSessionId

        sessionManager.onRenderProcessGone(oldSessionId, didCrash = true, coordinator = coordinator)
        sessionManager.retry(coordinator)

        val newSessionId = sessionManager.currentSessionId
        assertEquals(oldSessionId + 1L, newSessionId)

        val newTarget = FakeWebViewTarget()
        var newCleared = 0
        val newCoordinator = WebViewLifecycleCoordinator(
            mainHandler = Handler(Looper.getMainLooper()),
            pauseTimeoutMs = 250L,
            onTargetCleared = { newCleared++ }
        )

        // Activity is already RESUMED when new WebView attaches
        owner.registry.currentState = Lifecycle.State.RESUMED
        newCoordinator.attach(newTarget, owner)
        assertEquals(1, newTarget.resumeCount)
        assertEquals(1, newTarget.resumeTimersCount)

        // Old AndroidView.onRelease fires during Compose slot swap -> must not affect new session
        coordinator.destroy(DestroyReason.NORMAL)
        assertEquals(1, target.destroyCount)
        assertEquals(0, newTarget.destroyCount)
        assertEquals(0, newCleared)
        assertFalse(newCoordinator.hasBeenDestroyed())

        // New session pauses and resumes cleanly
        owner.registry.currentState = Lifecycle.State.STARTED
        newCoordinator.onPause(owner)
        newTarget.pendingJsCallbacks.last()?.invoke(null)
        assertEquals(1, newTarget.pauseCount)
        assertEquals(1, newTarget.pauseTimersCount)

        owner.registry.currentState = Lifecycle.State.RESUMED
        newCoordinator.onResume(owner)
        assertEquals(2, newTarget.resumeCount)
        assertEquals(2, newTarget.resumeTimersCount)
    }

    @Test
    fun `stale session page and error callbacks are ignored after recovery`() {
        val sessionManager = GameWebViewSessionManager()
        val oldSessionId = sessionManager.currentSessionId

        sessionManager.onRenderProcessGone(oldSessionId, didCrash = true, coordinator = coordinator)
        sessionManager.retry(coordinator)

        val newSessionId = sessionManager.currentSessionId
        sessionManager.onMainFrameError(newSessionId, "新会话网络错误")

        // Stale callbacks from old session must not mutate new session state
        sessionManager.onPageStarted(oldSessionId, "https://www.sanguosha.com/")
        sessionManager.onPageFinished(oldSessionId, "https://www.sanguosha.com/")
        sessionManager.onSslError(oldSessionId)
        sessionManager.onRenderProcessGone(oldSessionId, didCrash = false, coordinator = coordinator)

        assertEquals(
            WebViewErrorState.NetworkError("新会话网络错误"),
            sessionManager.errorState
        )
        assertEquals(newSessionId, sessionManager.currentSessionId)
    }

    @Test
    fun `network error is not cleared by failed onPageFinished and retries via existing WebView`() {
        val sessionManager = GameWebViewSessionManager()
        val sessionId = sessionManager.currentSessionId

        // 1. Page fails and subsequently fires onPageFinished -> error must remain visible
        sessionManager.onPageStarted(sessionId, "https://www.sanguosha.com/")
        sessionManager.onMainFrameError(sessionId, "ERR_INTERNET_DISCONNECTED")
        sessionManager.onPageFinished(sessionId, "https://www.sanguosha.com/")

        assertEquals(
            WebViewErrorState.NetworkError("ERR_INTERNET_DISCONNECTED"),
            sessionManager.errorState
        )

        // 2. Retry uses existing WebView without incrementing session ID
        sessionManager.retry(coordinator)
        assertEquals(sessionId, sessionManager.currentSessionId)
        assertEquals(1, target.reloadCount)
        // Error stays until the new load actually succeeds
        assertEquals(
            WebViewErrorState.NetworkError("ERR_INTERNET_DISCONNECTED"),
            sessionManager.errorState
        )

        // 3. New navigation succeeds -> error is cleared
        sessionManager.onPageStarted(sessionId, "https://www.sanguosha.com/")
        sessionManager.onPageFinished(sessionId, "https://www.sanguosha.com/")
        assertEquals(WebViewErrorState.None, sessionManager.errorState)
    }

    @Test
    fun `ssl error is preserved across failed onPageFinished and cleared only on successful reload`() {
        val sessionManager = GameWebViewSessionManager()
        val sessionId = sessionManager.currentSessionId

        sessionManager.onPageStarted(sessionId, "https://www.sanguosha.com/")
        sessionManager.onSslError(sessionId)
        sessionManager.onPageFinished(sessionId, "https://www.sanguosha.com/")

        assertEquals(WebViewErrorState.SslError, sessionManager.errorState)

        target.pageUrl = "about:blank"
        sessionManager.retry(coordinator)
        assertEquals(listOf("https://www.sanguosha.com/"), target.loadedUrls)
        assertEquals(WebViewErrorState.SslError, sessionManager.errorState)

        sessionManager.onPageStarted(sessionId, "https://www.sanguosha.com/")
        sessionManager.onPageFinished(sessionId, "https://www.sanguosha.com/")
        assertEquals(WebViewErrorState.None, sessionManager.errorState)
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [24])
class Api24CompatibilityTest {

    @Test
    fun `session manager and WebView instantiate safely on API 24`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val webView = WebView(context)
        val target = AndroidWebViewTarget(webView)
        val coordinator = WebViewLifecycleCoordinator(
            mainHandler = Handler(Looper.getMainLooper())
        )
        coordinator.attach(target)

        val sessionManager = GameWebViewSessionManager()
        sessionManager.onPageStarted(1L, "https://www.sanguosha.com/")
        sessionManager.onPageFinished(1L, "https://www.sanguosha.com/")
        assertEquals(WebViewErrorState.None, sessionManager.errorState)

        coordinator.destroy(DestroyReason.NORMAL)
        assertTrue(coordinator.hasBeenDestroyed())
    }
}
