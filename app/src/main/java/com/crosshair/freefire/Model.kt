package com.crosshair.freefire

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

enum class CrosshairStyle(val label: String) {
    DOT("Dot"),
    CROSS("Cross"),
    CROSS_GAP("Cross Gap"),
    T_SHAPE("T-Shape"),
    X_SHAPE("X-Shape"),
    CIRCLE("Circle"),
    CIRCLE_DOT("Circle Dot"),
    CIRCLE_CROSS("Circle Cross"),
    DIAMOND("Diamond"),
    BRACKETS("Brackets"),
    CHEVRON("Chevron"),
    DOT_RING("Dot Ring")
}

data class CrosshairSettings(
    val style: CrosshairStyle = CrosshairStyle.CROSS_GAP,
    val color: Int = 0xFF39FF14.toInt(),
    val sizeDp: Float = 40f,
    val thicknessDp: Float = 2f,
    val opacity: Float = 1f,
    val offsetXdp: Float = 0f,
    val offsetYdp: Float = 0f,
    val outline: Boolean = true
)

/** Status runtime overlay (tidak disimpan ke disk). */
object OverlayState {
    val running = MutableStateFlow(false)
    val dragMode = MutableStateFlow(false)
}

/** Penyimpanan pengaturan + StateFlow agar overlay & UI selalu sinkron (live). */
object SettingsStore {
    private var prefs: SharedPreferences? = null
    private val _state = MutableStateFlow(CrosshairSettings())
    val state: StateFlow<CrosshairSettings> = _state

    fun init(context: Context) {
        if (prefs != null) return
        val p = context.getSharedPreferences("crosshair", Context.MODE_PRIVATE)
        prefs = p
        val d = CrosshairSettings()
        val styleName = p.getString("style", d.style.name)
        _state.value = CrosshairSettings(
            style = CrosshairStyle.entries.firstOrNull { it.name == styleName } ?: d.style,
            color = p.getInt("color", d.color),
            sizeDp = p.getFloat("size", d.sizeDp),
            thicknessDp = p.getFloat("thick", d.thicknessDp),
            opacity = p.getFloat("opacity", d.opacity),
            offsetXdp = p.getFloat("ox", d.offsetXdp),
            offsetYdp = p.getFloat("oy", d.offsetYdp),
            outline = p.getBoolean("outline", d.outline)
        )
    }

    fun update(transform: (CrosshairSettings) -> CrosshairSettings) {
        _state.update(transform)
        val s = _state.value
        val e = prefs?.edit() ?: return
        e.putString("style", s.style.name)
        e.putInt("color", s.color)
        e.putFloat("size", s.sizeDp)
        e.putFloat("thick", s.thicknessDp)
        e.putFloat("opacity", s.opacity)
        e.putFloat("ox", s.offsetXdp)
        e.putFloat("oy", s.offsetYdp)
        e.putBoolean("outline", s.outline)
        e.apply()
    }

    fun reset() = update { CrosshairSettings() }
}
