package com.tessavos.codefetti

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.WindowManager
import java.awt.*
import java.awt.event.ActionEvent
import java.awt.event.ActionListener
import java.awt.event.ComponentAdapter
import java.awt.event.ComponentEvent
import javax.swing.*
import kotlin.math.*
import kotlin.random.Random

class ConfettiAnimation(private val project: Project) {
    
    private var overlayPanel: JPanel? = null
    private var animationTimer: Timer? = null
    private var parentFrame: JFrame? = null
    private var resizeListener: ComponentAdapter? = null
    private val confettiPieces = mutableListOf<ConfettiPiece>()
    private val sparkles = mutableListOf<Sparkle>()
    private val colors = arrayOf(
        Color(255, 0, 102),   // Pink
        Color(255, 204, 0),   // Orange
        Color(102, 204, 255), // Light Blue
        Color(153, 255, 51),  // Green
        Color(255, 51, 153),  // Magenta
        Color(255, 255, 51),  // Yellow
        Color(153, 51, 255),  // Purple
        Color(255, 102, 51),  // Red-Orange
        Color(0, 255, 255),   // Cyan
        Color(255, 165, 0)    // Gold
    )
    
    fun startAnimation() {
        ApplicationManager.getApplication().invokeLater {
            val frame = WindowManager.getInstance().getFrame(project)
            if (frame != null) {
                parentFrame = frame
                createOverlay(frame)
                generateInitialBurst()
                generateConfetti()
                generateSparkles()
                startAnimationTimer()
            }
        }
    }
    
    private fun createOverlay(frame: JFrame) {
        overlayPanel = object : JPanel() {
            override fun paintComponent(g: Graphics) {
                super.paintComponent(g)
                val g2d = g as Graphics2D
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)
                
                // Draw sparkles first (behind confetti)
                sparkles.forEach { sparkle ->
                    sparkle.draw(g2d)
                }
                
                // Draw confetti pieces
                confettiPieces.forEach { piece ->
                    piece.draw(g2d)
                }
            }
        }
        
        overlayPanel?.let { panel ->
            panel.isOpaque = false
            updateOverlayBounds()
            
            frame.layeredPane.add(panel, JLayeredPane.POPUP_LAYER)
            panel.requestFocus()
            
            // Add resize listener to update overlay bounds when window is resized
            resizeListener = object : ComponentAdapter() {
                override fun componentResized(e: ComponentEvent?) {
                    updateOverlayBounds()
                }
            }
            frame.addComponentListener(resizeListener)
        }
    }
    
    private fun updateOverlayBounds() {
        parentFrame?.let { frame ->
            overlayPanel?.let { panel ->
                // Update panel bounds to match current frame size
                panel.bounds = Rectangle(0, 0, frame.width, frame.height)
                panel.revalidate()
                panel.repaint()
            }
        }
    }
    
    private fun generateInitialBurst() {
        val frameWidth = overlayPanel?.width ?: 800
        val frameHeight = overlayPanel?.height ?: 600
        val centerX = frameWidth / 2f
        val centerY = frameHeight / 3f // Start burst from upper-middle area
        
        // Create burst effect from center
        repeat(50) {
            val angle = Random.nextFloat() * 2 * PI
            val speed = Random.nextFloat() * 8 + 4
            
            confettiPieces.add(
                ConfettiPiece(
                    x = centerX,
                    y = centerY,
                    color = colors[Random.nextInt(colors.size)],
                    size = Random.nextFloat() * 10 + 6,
                    velocityX = cos(angle).toFloat() * speed,
                    velocityY = sin(angle).toFloat() * speed - 2, // Slight upward bias
                    rotation = Random.nextFloat() * 360,
                    rotationSpeed = (Random.nextFloat() - 0.5f) * 15,
                    isBurstPiece = true
                )
            )
        }
    }
    
    private fun generateConfetti() {
        val frameWidth = overlayPanel?.width ?: 800
        val frameHeight = overlayPanel?.height ?: 600
        
        // Generate confetti pieces from the top of the screen
        repeat(100) {
            confettiPieces.add(
                ConfettiPiece(
                    x = Random.nextFloat() * frameWidth,
                    y = -Random.nextFloat() * 300, // Start above the visible area
                    color = colors[Random.nextInt(colors.size)],
                    size = Random.nextFloat() * 8 + 4,
                    velocityX = (Random.nextFloat() - 0.5f) * 4,
                    velocityY = Random.nextFloat() * 3 + 2,
                    rotation = Random.nextFloat() * 360,
                    rotationSpeed = (Random.nextFloat() - 0.5f) * 10,
                    isBurstPiece = false
                )
            )
        }
    }
    
    private fun generateSparkles() {
        val frameWidth = overlayPanel?.width ?: 800
        val frameHeight = overlayPanel?.height ?: 600
        
        // Generate sparkle effects
        repeat(30) {
            sparkles.add(
                Sparkle(
                    x = Random.nextFloat() * frameWidth,
                    y = Random.nextFloat() * frameHeight,
                    size = Random.nextFloat() * 4 + 2,
                    alpha = Random.nextFloat() * 0.8f + 0.2f,
                    twinkleSpeed = Random.nextFloat() * 0.1f + 0.05f
                )
            )
        }
    }
    
    private fun startAnimationTimer() {
        animationTimer = Timer(16) { // ~60 FPS
            updateConfetti()
            updateSparkles()
            overlayPanel?.repaint()
            
            // Remove confetti pieces that have fallen off screen and stop animation when done
            val frameHeight = overlayPanel?.height ?: 600
            val frameWidth = overlayPanel?.width ?: 800
            confettiPieces.removeAll { 
                it.y > frameHeight + 50 || it.x < -50 || it.x > frameWidth + 50 
            }
            
            if (confettiPieces.isEmpty() && sparkles.all { it.alpha <= 0.1f }) {
                stopAnimation()
            }
        }
        animationTimer?.start()
        
        // Auto-stop after 15 seconds as a safety measure
        Timer(15000) {
            stopAnimation()
        }.apply {
            isRepeats = false
            start()
        }
    }
    
    private fun updateConfetti() {
        confettiPieces.forEach { piece ->
            piece.update()
        }
    }
    
    private fun updateSparkles() {
        sparkles.forEach { sparkle ->
            sparkle.update()
        }
    }
    
    private fun stopAnimation() {
        animationTimer?.stop()
        animationTimer = null
        
        // Remove resize listener
        resizeListener?.let { listener ->
            parentFrame?.removeComponentListener(listener)
        }
        resizeListener = null
        
        overlayPanel?.let { panel ->
            panel.parent?.remove(panel)
        }
        overlayPanel = null
        parentFrame = null
        confettiPieces.clear()
        sparkles.clear()
    }
}

data class ConfettiPiece(
    var x: Float,
    var y: Float,
    val color: Color,
    val size: Float,
    var velocityX: Float,
    var velocityY: Float,
    var rotation: Float,
    val rotationSpeed: Float,
    val isBurstPiece: Boolean = false
) {
    
    fun update() {
        x += velocityX
        y += velocityY
        rotation += rotationSpeed
        
        // Add some gravity and air resistance
        velocityY += if (isBurstPiece) 0.15f else 0.1f // Burst pieces fall faster initially
        velocityX *= 0.998f // air resistance
        
        // Add some wind effect for more natural movement
        velocityX += sin(y * 0.01f) * 0.1f
    }
    
    fun draw(g2d: Graphics2D) {
        val oldTransform = g2d.transform
        
        // Apply rotation and position
        g2d.translate(x.toDouble(), y.toDouble())
        g2d.rotate(Math.toRadians(rotation.toDouble()))
        
        // Create gradient for more vibrant confetti
        val gradient = GradientPaint(
            -size/2, -size/4, color.brighter(),
            size/2, size/4, color.darker()
        )
        g2d.paint = gradient
        
        // Draw confetti piece as a small rectangle with rounded corners
        val halfSize = (size / 2).toInt()
        g2d.fillRoundRect(-halfSize, -halfSize/2, size.toInt(), (size/2).toInt(), 2, 2)
        
        // Add a slight outline for better visibility
        g2d.color = color.darker().darker()
        g2d.drawRoundRect(-halfSize, -halfSize/2, size.toInt(), (size/2).toInt(), 2, 2)
        
        g2d.transform = oldTransform
    }
}

data class Sparkle(
    val x: Float,
    val y: Float,
    val size: Float,
    var alpha: Float,
    val twinkleSpeed: Float
) {
    private var twinklePhase = Random.nextFloat() * 2 * PI.toFloat()
    
    fun update() {
        twinklePhase += twinkleSpeed
        alpha = (sin(twinklePhase) * 0.5f + 0.5f) * 0.8f + 0.2f
        
        // Gradually fade out sparkles
        alpha *= 0.995f
    }
    
    fun draw(g2d: Graphics2D) {
        val oldComposite = g2d.composite
        g2d.composite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha)
        
        g2d.color = Color.WHITE
        
        // Draw a sparkle as a cross/star shape
        val halfSize = size / 2
        // Horizontal line
        g2d.fillRect((x - halfSize).toInt(), (y - 1).toInt(), size.toInt(), 2)
        // Vertical line
        g2d.fillRect((x - 1).toInt(), (y - halfSize).toInt(), 2, size.toInt())
        
        g2d.composite = oldComposite
    }
}