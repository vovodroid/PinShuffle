package io.github.vovodroid.pinshuffle
//////////////////////////////////////
import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.app.KeyguardManager

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.content.IntentFilter

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect

import android.os.VibrationEffect
import android.os.Vibrator

import android.util.Log

import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit


import java.security.SecureRandom
///////////////////////////////
const val TAG = "vovodroid"

var cfgRanOnce by mutableStateOf(false)
var cfgVibrator   by mutableStateOf(false)
var cfgBtnColor   = 0
var cfgTxtColor   = 0
var cfgTextSizeDp = 0
///////////////////////////////
var running by mutableStateOf(false)

@SuppressLint("AccessibilityPolicy")
class PinAccessibilityService : AccessibilityService() {
    private  val keyguardManager by lazy { getSystemService(KeyguardManager::class.java) }
    private  val windowManager   by lazy { getSystemService(WindowManager::class.java)}
    private val vibrator: Vibrator by lazy {  getSystemService(Vibrator::class.java) }
    private val allDigits = (0..9).map { it.toString() }
    private val aospKeyIds = allDigits.associateWith { "com.android.systemui:id/key$it" }

    private val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cfgBtnColor }
    private val textPaint by lazy {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cfgTxtColor
            textSize = cfgTextSizeDp * resources.displayMetrics.density
            textAlign = Paint.Align.CENTER
        }
    }

    private var sysKeyNodes = mutableMapOf<String, AccessibilityNodeInfo>()

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d(TAG, "onServiceConnected")
        running = true

        loadCfg(this)
        if (!cfgRanOnce)
            saveCfg(this, true)

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_USER_PRESENT)
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        registerReceiver(screenStateReceiver, filter)
    }

    private val screenStateReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF, Intent.ACTION_USER_PRESENT -> {
                    serviceInfo = serviceInfo.apply { eventTypes = 0 }
                    keyboardView?.let { destroyPinKeyboard() }
                }
                Intent.ACTION_SCREEN_ON -> {
                    if (keyguardManager.isKeyguardLocked)
                        serviceInfo = serviceInfo.apply { eventTypes = AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED }
                }
            }
        }
    }

    override fun onUnbind(intent: Intent?): Boolean {
        running = false
        unregisterReceiver(screenStateReceiver)
        saveCfg(this)
        return false
    }


    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        //Log.d(TAG,"onAccessibilityEvent $event")

        val isPinVisible = isPinKeypadOnScreen()
        //Log.d(TAG, "PIN pad presents $isPinVisible")
        if (isPinVisible) {
            if (keyboardView == null) {
                createPinKeyboard()
            } else {
                if (updatePinBounders()) {
                    updateButtons()
                }
            }
        } else {
            keyboardView?.let { destroyPinKeyboard() }
        }
    }

    private var keyboardView: KeysView? = null
    private val keyViews = mutableMapOf<String, View>()
    private val keyRects = mutableMapOf<String, Rect>()
    val random = SecureRandom()

    private fun createPinKeyboard() {
        Log.d(TAG, "createPinKeyboard")
        "0123456789".toList().shuffled(random).associateTo(keyRects) { char ->
            char.toString() to Rect()
        }

        circlePaint.color = cfgBtnColor
        textPaint.color   = cfgTxtColor
        textPaint.textSize = cfgTextSizeDp * resources.displayMetrics.density

        keyboardView = KeysView(this)

        windowManager.addView(keyboardView, WindowManager.LayoutParams(
                MATCH_PARENT, MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            )
        )

        keyRects.forEach { (key, rect) ->
            addButton(key,key, rect)
        }
    }

    fun destroyPinKeyboard() {
        Log.d(TAG, "destroyPinKeyboard")

        keyViews.values.forEach { windowManager.removeView(it) }
        keyViews.clear()

        windowManager.removeView(keyboardView)
        keyboardView = null

        sysKeyNodes.clear()
        keyRects.clear()
    }

    private fun isPinKeypadOnScreen(): Boolean {
        return  windows.any { window ->
            window.root?.let(::hasAllDigits) == true
        }
    }

    private fun hasAllDigits(root: AccessibilityNodeInfo): Boolean {
        return aospKeyIds.all { (key, id) ->
            val nodes = root.findAccessibilityNodeInfosByViewId(id)
            if (nodes.size == 1) {
                sysKeyNodes[key] = nodes[0]
                true
            } else
                false
        }
                ||    // Fallback from find by ID
                allDigits.all { key ->
                    val nodes = root.findAccessibilityNodeInfosByText(key)
                    nodes.any { node ->
                        if (node.isClickable && node.className == android.view.ViewGroup::class.java.name) {
                            sysKeyNodes[key] = node
                            true
                        } else
                            false
                    }
                }
    }

    inner class KeysView(context: Context) : View(context) {
        var shift =  IntArray(2)

        override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
            super.onLayout(changed, left, top, right, bottom)
            getLocationOnScreen(shift)
        }

        override fun onDraw(canvas: Canvas) {
            keyRects.forEach { (key, rect) ->
                val x = rect.exactCenterX() - shift[0]
                val y = rect.exactCenterY() - shift[1]
                canvas.drawCircle(x, y, rect.width() / 2f, circlePaint)
                val textY = y - (textPaint.ascent() + textPaint.descent()) / 2
                canvas.drawText(key, x, textY, textPaint)
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    fun addButton(key: String, label: String, rect: Rect) {
        val size = rect.width()

        val touch = View(this)
        touch.contentDescription = label
        touch.setOnTouchListener { _, event ->
            //Log.d(TAG, "OnTouchListener $key ${MotionEvent.actionToString(event.actionMasked)}")
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                        sysKeyNodes[key]!!.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                        hapticClick()
            }
            true
        }

        val params = WindowManager.LayoutParams(
            size, size,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = rect.left
            y = rect.top
        }
        windowManager.addView(touch, params)
        keyViews[key] = touch
    }

    fun updateButtons() {
        keyViews.forEach { (key, touch) ->
            val rect = keyRects[key] ?: return@forEach
            Log.d(TAG, "move $key $rect")
            val params = touch.layoutParams as WindowManager.LayoutParams
            params.width = rect.width()
            params.height = rect.height()
            params.x = rect.left
            params.y = rect.top
            windowManager.updateViewLayout(touch, params)
        }
        keyboardView!!.invalidate()
    }

    private fun updatePinBounders(): Boolean {
        var updated = false
        for (i in 0..9){
            val node = sysKeyNodes[i.toString()]
            val rect = Rect()
            node!!.getBoundsInScreen(rect)

            if (i==0) {
                updated = (keyRects.values.elementAt(0) != rect)
            }
            if (updated)
                keyRects.values.elementAt(i).set(rect)
        }
        //Log.d(TAG, "updatePinBounders $updated")
        return updated
    }

    private fun hapticClick() {
        if(cfgVibrator)
            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
        else
            keyboardView!!.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY, HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING )
    }

    override fun onInterrupt() {}
}
///////////////////////////////
fun loadCfg(context: Context) {
    val deContext = context.createDeviceProtectedStorageContext()
    val prefs = deContext.getSharedPreferences("config",MODE_PRIVATE )
    cfgVibrator = prefs.getBoolean(::cfgVibrator.name, false)
    cfgRanOnce = prefs.getBoolean(::cfgRanOnce.name, false)
    cfgTextSizeDp = prefs.getInt(::cfgTextSizeDp.name, 26)
    cfgBtnColor = prefs.getInt(::cfgBtnColor.name, 0xFF7393B3.toInt())
    cfgTxtColor = prefs.getInt(::cfgTxtColor.name, Color.DKGRAY)
}

fun saveCfg(context: Context, runOnce: Boolean = false) {
    val deContext = context.createDeviceProtectedStorageContext()
    val prefs = deContext.getSharedPreferences("config",MODE_PRIVATE )

    prefs.edit(commit = true) {
        if (runOnce)
            putBoolean(::cfgRanOnce.name, true)
        putBoolean(::cfgVibrator.name, cfgVibrator)
        putInt(::cfgTextSizeDp.name, cfgTextSizeDp)
        putInt(::cfgBtnColor.name, cfgBtnColor)
        putInt(::cfgTxtColor.name, cfgTxtColor)
    }
}
