package com.example.assignment5

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlin.math.abs

data class MarbleState(
    val x: Float = 0f,
    val y: Float = 0f,
    val velocityX: Float = 0f,
    val velocityY: Float = 0f
)

class MarbleViewModel(private val repository: MarbleRepository) : ViewModel() {

    private var scale = 150f
    private var friction = 0.97f
    private var sensorScale = 0.8f
    private var maxVelocity = 800f

    private var dynamicFriction = friction
    private var lastGravityUpdate: Long = System.currentTimeMillis()

    private val _screenSize = MutableStateFlow(Pair(0f, 0f))
    private val _marbleSize = MutableStateFlow(0f)
    private var lastUpdateTime: Long = System.currentTimeMillis()
    private var isInitialized = false

    private val gravityReading = repository.getGravityFlow().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        GravityReading(0f, 0f, 0f)
    )

    val marbleState: StateFlow<MarbleState> = combine(
        gravityReading,
        _screenSize,
        _marbleSize,
    ) { gravity, screenSize, marbleSize ->
        updateMarblePosition(gravity, screenSize.first, screenSize.second, marbleSize)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        MarbleState()
    )

    fun setScreenSize(width: Float, height: Float, marbleSize: Float) {
        _screenSize.value = Pair(width, height)
        _marbleSize.value = marbleSize

        if (!isInitialized) {
            isInitialized = true
            lastUpdateTime = System.currentTimeMillis()
        }
    }

    private fun updateMarblePosition(
        gravity: GravityReading,
        screenWidth: Float,
        screenHeight: Float,
        marbleSize: Float
    ): MarbleState {
        if (screenWidth == 0f || screenHeight == 0f || marbleSize == 0f) return MarbleState()

        val currentTime = System.currentTimeMillis()
        val dt = (currentTime - lastUpdateTime) / 1000f

        if (dt > 0.1f) {
            lastUpdateTime = currentTime
            return marbleState.value
        }

        val currentState = marbleState.value

        var currentX = currentState.x
        var currentY = currentState.y
        if (currentX == 0f && currentY == 0f) {
            currentX = (screenWidth - marbleSize) / 2
            currentY = (screenHeight - marbleSize) / 2
        }

        val isMoving = abs(gravity.x) > 0.5f || abs(gravity.y) > 0.5f
        val isStopped = abs(currentState.velocityX) < 5f && abs(currentState.velocityY) < 5f

        if (isMoving) {
            dynamicFriction = friction
            lastGravityUpdate = currentTime
        } else if (!isStopped) {
            val timeSinceInput = (currentTime - lastGravityUpdate) / 1000f
            dynamicFriction = friction - (timeSinceInput * 0.1f)
        } else {
            dynamicFriction = 0.8f
        }

        dynamicFriction = dynamicFriction.coerceIn(0.8f, friction)

        var newVelocityX = currentState.velocityX + dt * scale * -gravity.x * sensorScale
        var newVelocityY = currentState.velocityY + dt * scale * gravity.y * sensorScale

        newVelocityX *= dynamicFriction
        newVelocityY *= dynamicFriction

        newVelocityX = newVelocityX.coerceIn(-maxVelocity, maxVelocity)
        newVelocityY = newVelocityY.coerceIn(-maxVelocity, maxVelocity)

        var newX = currentX + dt * newVelocityX
        var newY = currentY + dt * newVelocityY

        newX = newX.coerceIn(0f, screenWidth - marbleSize)
        newY = newY.coerceIn(0f, screenHeight - marbleSize)

        var finalVelocityX = newVelocityX
        var finalVelocityY = newVelocityY

        if (newX <= 0f || newX >= screenWidth - marbleSize) {
            finalVelocityX = -newVelocityX * 0.7f
            newX = newX.coerceIn(1f, screenWidth - marbleSize - 1f)
        }

        if (newY <= 0f || newY >= screenHeight - marbleSize) {
            finalVelocityY = -newVelocityY * 0.7f
            newY = newY.coerceIn(1f, screenHeight - marbleSize - 1f)
        }

        lastUpdateTime = currentTime

        return MarbleState(
            x = newX,
            y = newY,
            velocityX = finalVelocityX,
            velocityY = finalVelocityY
        )

    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as MarbleApp)
                MarbleViewModel(application.marbleRepository)

            }
        }

    }
}