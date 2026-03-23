package com.example.snake

import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.InputDeviceCompat
import androidx.core.view.MotionEventCompat
import androidx.core.view.ViewConfigurationCompat
import androidx.core.view.isVisible
import androidx.wear.ambient.AmbientModeSupport
import androidx.wear.widget.BoxInsetLayout
import kotlinx.coroutines.*

class MainActivity : AppCompatActivity(), AmbientModeSupport.AmbientCallbackProvider {

    private lateinit var gameView: SnakeGameView
    private lateinit var scoreText: TextView
    private lateinit var directionText: TextView
    private lateinit var gameOverText: TextView
    private lateinit var rootLayout: BoxInsetLayout

    private var isGameRunning = false
    private var gameJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main + Job())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Keep screen on during game
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContentView(R.layout.activity_main)

        initViews()
        setupRotaryInput()
        startGame()
    }

    private fun initViews() {
        rootLayout = findViewById(R.id.root_layout)
        gameView = findViewById(R.id.game_view)
        scoreText = findViewById(R.id.score_text)
        directionText = findViewById(R.id.direction_text)
        gameOverText = findViewById(R.id.game_over_text)

        // Ambient mode support (saat ekranı kapandığında)
        AmbientModeSupport.attach(this)
    }

    private fun setupRotaryInput() {
        // Rotary encoder (döner düğme/bezel) desteği
        rootLayout.setOnGenericMotionListener { _, event ->
            if (event.action == android.view.MotionEvent.ACTION_SCROLL) {
                val scrollDelta = event.getAxisValue(android.view.MotionEvent.AXIS_SCROLL)
                handleRotaryInput(scrollDelta)
                true
            } else {
                false
            }
        }

        // Focus for rotary input
        rootLayout.isFocusable = true
        rootLayout.isFocusableInTouchMode = true
        rootLayout.requestFocus()
    }

    private fun handleRotaryInput(scrollDelta: Float) {
        if (!isGameRunning) return

        if (scrollDelta > 0) {
            // Saat yönünde - sağa dön
            gameView.turnRight()
        } else if (scrollDelta < 0) {
            // Saat yönünün tersine - sola dön
            gameView.turnLeft()
        }
        updateDirection()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_STEM_PRIMARY, // Saat düğmesi (üst)
            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                gameView.turnRight()
                updateDirection()
                true
            }
            KeyEvent.KEYCODE_STEM_1, // Altta sol düğme
            KeyEvent.KEYCODE_DPAD_LEFT -> {
                gameView.turnLeft()
                updateDirection()
                true
            }
            KeyEvent.KEYCODE_DPAD_UP,
            KeyEvent.KEYCODE_DPAD_DOWN -> {
                // Yön değiştirme
                true
            }
            else -> super.onKeyDown(keyCode, event)
        }
    }

    private fun startGame() {
        isGameRunning = true
        gameOverText.isVisible = false
        gameView.initGame()
        updateDirection()

        gameJob = scope.launch {
            while (isGameRunning && isActive) {
                delay(gameView.getGameSpeed())

                val status = gameView.update()

                when (status) {
                    SnakeGameView.GameStatus.RUNNING -> {
                        updateScore()
                    }
                    SnakeGameView.GameStatus.GAME_OVER -> {
                        handleGameOver()
                    }
                    SnakeGameView.GameStatus.EATEN -> {
                        updateScore()
                    }
                }
            }
        }
    }

    private fun updateScore() {
        scoreText.text = "Skor: ${gameView.getScore()}"
    }

    private fun updateDirection() {
        directionText.text = gameView.getDirectionText()
    }

    private fun handleGameOver() {
        isGameRunning = false
        gameOverText.isVisible = true

        scope.launch {
            delay(2000)
            startGame()
        }
    }

    override fun onPause() {
        super.onPause()
        gameJob?.cancel()
        isGameRunning = false
    }

    override fun onResume() {
        super.onResume()
        if (!isGameRunning) {
            startGame()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
        gameJob?.cancel()
    }

    // Ambient mode callback (güç tasarrufu)
    override fun getAmbientCallback(): AmbientModeSupport.AmbientCallback {
        return object : AmbientModeSupport.AmbientCallback() {
            override fun onEnterAmbient(ambientDetails: Bundle?) {
                // Ambient moda girince oyunu durdur
                gameJob?.cancel()
                isGameRunning = false
            }

            override fun onExitAmbient() {
                // Ambient moddan çıkınca devam et
                if (!isGameRunning) {
                    startGame()
                }
            }

            override fun onUpdateAmbient() {
                // Her dakika güncelleme
            }
        }
    }
}
