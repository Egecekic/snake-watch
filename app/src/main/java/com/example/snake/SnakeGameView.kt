package com.example.snake

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import kotlin.random.Random

class SnakeGameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    enum class GameStatus {
        RUNNING,
        GAME_OVER,
        EATEN
    }

    enum class Direction {
        RIGHT, DOWN, LEFT, UP
    }

    companion object {
        const val GRID_SIZE = 15
        const val BASE_SPEED = 300L // ms
        const val MIN_SPEED = 100L
    }

    private val snake = mutableListOf<Pair<Int, Int>>()
    private var food: Pair<Int, Int> = Pair(0, 0)
    private var currentDir = Direction.RIGHT
    private var nextDir = Direction.RIGHT
    private var score = 0
    private var gameSpeed = BASE_SPEED

    private val gridPaint = Paint().apply {
        color = Color.parseColor("#222222")
        strokeWidth = 1f
        style = Paint.Style.STROKE
    }

    private val snakeHeadPaint = Paint().apply {
        color = Color.parseColor("#00FF00")
        style = Paint.Style.FILL
    }

    private val snakeBodyPaint = Paint().apply {
        color = Color.parseColor("#00AA00")
        style = Paint.Style.FILL
    }

    private val foodPaint = Paint().apply {
        color = Color.RED
        style = Paint.Style.FILL
    }

    private val borderPaint = Paint().apply {
        color = Color.parseColor("#00FF00")
        strokeWidth = 3f
        style = Paint.Style.STROKE
    }

    private var cellSize: Float = 0f
    private var gridOffsetX: Float = 0f
    private var gridOffsetY: Float = 0f

    fun initGame() {
        // Yılanı ortada başlat
        val startX = GRID_SIZE / 2
        val startY = GRID_SIZE / 2

        snake.clear()
        snake.add(Pair(startX, startY))
        snake.add(Pair(startX - 1, startY))
        snake.add(Pair(startX - 2, startY))

        currentDir = Direction.RIGHT
        nextDir = Direction.RIGHT
        score = 0
        gameSpeed = BASE_SPEED

        spawnFood()
        invalidate()
    }

    fun turnRight() {
        // Saat yönünde 90° dön
        nextDir = when (currentDir) {
            Direction.RIGHT -> Direction.DOWN
            Direction.DOWN -> Direction.LEFT
            Direction.LEFT -> Direction.UP
            Direction.UP -> Direction.RIGHT
        }
    }

    fun turnLeft() {
        // Saat yönünün tersine 90° dön
        nextDir = when (currentDir) {
            Direction.RIGHT -> Direction.UP
            Direction.UP -> Direction.LEFT
            Direction.LEFT -> Direction.DOWN
            Direction.DOWN -> Direction.RIGHT
        }
    }

    fun update(): GameStatus {
        currentDir = nextDir

        val head = snake.first()
        val newHead = when (currentDir) {
            Direction.RIGHT -> Pair(head.first + 1, head.second)
            Direction.LEFT -> Pair(head.first - 1, head.second)
            Direction.UP -> Pair(head.first, head.second - 1)
            Direction.DOWN -> Pair(head.first, head.second + 1)
        }

        // Duvar çarpışma kontrolü
        if (newHead.first < 0 || newHead.first >= GRID_SIZE ||
            newHead.second < 0 || newHead.second >= GRID_SIZE) {
            return GameStatus.GAME_OVER
        }

        // Kendi kendine çarpışma
        if (snake.contains(newHead)) {
            return GameStatus.GAME_OVER
        }

        snake.add(0, newHead)

        // Yemek yeme
        return if (newHead == food) {
            score += 10
            // Hızı artır
            gameSpeed = (gameSpeed - 10).coerceAtLeast(MIN_SPEED)
            spawnFood()
            GameStatus.EATEN
        } else {
            snake.removeAt(snake.size - 1)
            GameStatus.RUNNING
        }
    }

    private fun spawnFood() {
        do {
            food = Pair(
                Random.nextInt(GRID_SIZE),
                Random.nextInt(GRID_SIZE)
            )
        } while (snake.contains(food))
    }

    fun getScore(): Int = score

    fun getGameSpeed(): Long = gameSpeed

    fun getDirectionText(): String {
        val arrow = when (nextDir) {
            Direction.RIGHT -> "→"
            Direction.DOWN -> "↓"
            Direction.LEFT -> "←"
            Direction.UP -> "↑"
        }
        val name = when (nextDir) {
            Direction.RIGHT -> "SAĞ"
            Direction.DOWN -> "AŞAĞI"
            Direction.LEFT -> "SOL"
            Direction.UP -> "YUKARI"
        }
        return "$name $arrow"
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        // Kare ızgara için minimum boyut
        val minSize = minOf(w, h) - 20 // Kenar boşlukları
        cellSize = minSize / GRID_SIZE.toFloat()

        // Ortala
        gridOffsetX = (w - GRID_SIZE * cellSize) / 2
        gridOffsetY = (h - GRID_SIZE * cellSize) / 2
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawColor(Color.BLACK)

        // Sınır çiz
        val borderRect = RectF(
            gridOffsetX,
            gridOffsetY,
            gridOffsetX + GRID_SIZE * cellSize,
            gridOffsetY + GRID_SIZE * cellSize
        )
        canvas.drawRect(borderRect, borderPaint)

        // Izgarayı çiz
        for (i in 0..GRID_SIZE) {
            val pos = i * cellSize + gridOffsetX
            canvas.drawLine(pos, gridOffsetY, pos, gridOffsetY + GRID_SIZE * cellSize, gridPaint)
        }
        for (i in 0..GRID_SIZE) {
            val pos = i * cellSize + gridOffsetY
            canvas.drawLine(gridOffsetX, pos, gridOffsetX + GRID_SIZE * cellSize, pos, gridPaint)
        }

        // Yılanı çiz
        snake.forEachIndexed { index, pos ->
            val paint = if (index == 0) snakeHeadPaint else snakeBodyPaint
            val rect = RectF(
                gridOffsetX + pos.first * cellSize + 2,
                gridOffsetY + pos.second * cellSize + 2,
                gridOffsetX + (pos.first + 1) * cellSize - 2,
                gridOffsetY + (pos.second + 1) * cellSize - 2
            )
            canvas.drawRect(rect, paint)
        }

        // Yemeği çiz
        val foodCenterX = gridOffsetX + food.first * cellSize + cellSize / 2
        val foodCenterY = gridOffsetY + food.second * cellSize + cellSize / 2
        val foodRadius = cellSize / 2 - 3
        canvas.drawCircle(foodCenterX, foodCenterY, foodRadius, foodPaint)
    }
}
