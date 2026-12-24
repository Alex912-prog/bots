package com.ardeme.aibot.orchestrator

import android.app.*
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.ardeme.aibot.R
import com.ardeme.aibot.action.ActionExecutor
import com.ardeme.aibot.capture.FrameHolder
import com.ardeme.aibot.config.BotConfig
import com.ardeme.aibot.decision.BehaviorTree
import com.ardeme.aibot.decision.DefaultStrategyAdvisor
import com.ardeme.aibot.decision.GameState
import com.ardeme.aibot.decision.StrategyAdvisor
import com.ardeme.aibot.input.MovementController
import com.ardeme.aibot.input.ShizukuInputController
import com.ardeme.aibot.vision.GameStateReader
import kotlinx.coroutines.*

/**
 * Stages 1-8 tied together: the main real-time loop.
 *
 * capture (Stage 1) -> vision (Stage 2/5/6) -> decision (Stage 3/7) -> action (Stage 4/6)
 *
 * Runs at [tickIntervalMs] for the reflex loop. The (optional, slower)
 * Stage 8 [StrategyAdvisor] is polled on a much longer interval so a slow
 * network/LLM call never blocks real-time reactions.
 *
 * IMPORTANT: only intended for custom-lobby / vs-AI practice matches — see
 * README.md "Scope & usage" before running this against real opponents.
 */
class BotLoopService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var loopJob: Job? = null
    private var advisorJob: Job? = null

    private lateinit var config: BotConfig
    private lateinit var inputController: ShizukuInputController
    private lateinit var movementController: MovementController
    private lateinit var stateReader: GameStateReader
    private lateinit var behaviorTree: BehaviorTree
    private lateinit var actionExecutor: ActionExecutor
    private lateinit var strategyAdvisor: StrategyAdvisor

    private val recentStates = mutableListOf<GameState>()
    @Volatile private var lastStrategyHint: String? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        config = BotConfig()
        inputController = ShizukuInputController(this)
        movementController = MovementController(inputController, config)
        stateReader = GameStateReader(config)
        behaviorTree = BehaviorTree()
        actionExecutor = ActionExecutor(inputController, movementController, config)
        strategyAdvisor = DefaultStrategyAdvisor()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIF_ID, buildNotification())
        inputController.bind()
        startLoop()
        startStrategyPolling()
        return START_STICKY
    }

    private fun startLoop() {
        loopJob?.cancel()
        loopJob = scope.launch {
            while (isActive) {
                val frame = FrameHolder.current()
                if (frame != null) {
                    val state = stateReader.read(frame)
                    synchronized(recentStates) {
                        recentStates.add(state)
                        if (recentStates.size > 50) recentStates.removeAt(0)
                    }
                    val decision = behaviorTree.decide(state)
                    actionExecutor.execute(decision)
                }
                delay(TICK_INTERVAL_MS)
            }
        }
    }

    /** Stage 8: strategic advice on a slow cadence, never blocking the reflex loop. */
    private fun startStrategyPolling() {
        advisorJob?.cancel()
        advisorJob = scope.launch {
            while (isActive) {
                val snapshot = synchronized(recentStates) { recentStates.toList() }
                lastStrategyHint = strategyAdvisor.adviseStrategy(snapshot)
                delay(STRATEGY_INTERVAL_MS)
            }
        }
    }

    private fun buildNotification(): Notification {
        val channelId = "ardeme_bot_loop"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "AI bot loop", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle(getString(R.string.bot_loop_notification_title))
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        loopJob?.cancel()
        advisorJob?.cancel()
        inputController.unbind()
        scope.cancel()
    }

    companion object {
        private const val NOTIF_ID = 1002
        private const val TICK_INTERVAL_MS = 80L // ~12 ticks/sec, tune per device performance
        private const val STRATEGY_INTERVAL_MS = 4000L
    }
}
