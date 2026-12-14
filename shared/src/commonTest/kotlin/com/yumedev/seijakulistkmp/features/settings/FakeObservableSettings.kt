package com.yumedev.seijakulistkmp.features.settings

import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.SettingsListener

internal class FakeObservableSettings : ObservableSettings {
    private val values = mutableMapOf<String, Any>()
    private val listeners = mutableMapOf<String, MutableList<() -> Unit>>()

    override val keys: Set<String> get() = values.keys
    override val size: Int get() = values.size

    private fun store(key: String, value: Any) {
        values[key] = value
        notify(key)
    }

    private fun notify(key: String) {
        listeners[key]?.toList()?.forEach { it() }
    }

    private fun listen(key: String, callback: () -> Unit): SettingsListener {
        listeners.getOrPut(key) { mutableListOf() }.add(callback)
        return object : SettingsListener {
            override fun deactivate() {
                listeners[key]?.remove(callback)
            }
        }
    }

    override fun clear() {
        val removed = values.keys.toList()
        values.clear()
        removed.forEach(::notify)
    }

    override fun remove(key: String) {
        values.remove(key)
        notify(key)
    }

    override fun hasKey(key: String): Boolean = key in values

    override fun putInt(key: String, value: Int) = store(key, value)
    override fun getInt(key: String, defaultValue: Int): Int = getIntOrNull(key) ?: defaultValue
    override fun getIntOrNull(key: String): Int? = values[key] as? Int

    override fun putLong(key: String, value: Long) = store(key, value)
    override fun getLong(key: String, defaultValue: Long): Long = getLongOrNull(key) ?: defaultValue
    override fun getLongOrNull(key: String): Long? = values[key] as? Long

    override fun putString(key: String, value: String) = store(key, value)
    override fun getString(key: String, defaultValue: String): String = getStringOrNull(key) ?: defaultValue
    override fun getStringOrNull(key: String): String? = values[key] as? String

    override fun putFloat(key: String, value: Float) = store(key, value)
    override fun getFloat(key: String, defaultValue: Float): Float = getFloatOrNull(key) ?: defaultValue
    override fun getFloatOrNull(key: String): Float? = values[key] as? Float

    override fun putDouble(key: String, value: Double) = store(key, value)
    override fun getDouble(key: String, defaultValue: Double): Double = getDoubleOrNull(key) ?: defaultValue
    override fun getDoubleOrNull(key: String): Double? = values[key] as? Double

    override fun putBoolean(key: String, value: Boolean) = store(key, value)
    override fun getBoolean(key: String, defaultValue: Boolean): Boolean = getBooleanOrNull(key) ?: defaultValue
    override fun getBooleanOrNull(key: String): Boolean? = values[key] as? Boolean

    override fun addIntListener(key: String, defaultValue: Int, callback: (Int) -> Unit) =
        listen(key) { callback(getInt(key, defaultValue)) }

    override fun addLongListener(key: String, defaultValue: Long, callback: (Long) -> Unit) =
        listen(key) { callback(getLong(key, defaultValue)) }

    override fun addStringListener(key: String, defaultValue: String, callback: (String) -> Unit) =
        listen(key) { callback(getString(key, defaultValue)) }

    override fun addFloatListener(key: String, defaultValue: Float, callback: (Float) -> Unit) =
        listen(key) { callback(getFloat(key, defaultValue)) }

    override fun addDoubleListener(key: String, defaultValue: Double, callback: (Double) -> Unit) =
        listen(key) { callback(getDouble(key, defaultValue)) }

    override fun addBooleanListener(key: String, defaultValue: Boolean, callback: (Boolean) -> Unit) =
        listen(key) { callback(getBoolean(key, defaultValue)) }

    override fun addIntOrNullListener(key: String, callback: (Int?) -> Unit) =
        listen(key) { callback(getIntOrNull(key)) }

    override fun addLongOrNullListener(key: String, callback: (Long?) -> Unit) =
        listen(key) { callback(getLongOrNull(key)) }

    override fun addStringOrNullListener(key: String, callback: (String?) -> Unit) =
        listen(key) { callback(getStringOrNull(key)) }

    override fun addFloatOrNullListener(key: String, callback: (Float?) -> Unit) =
        listen(key) { callback(getFloatOrNull(key)) }

    override fun addDoubleOrNullListener(key: String, callback: (Double?) -> Unit) =
        listen(key) { callback(getDoubleOrNull(key)) }

    override fun addBooleanOrNullListener(key: String, callback: (Boolean?) -> Unit) =
        listen(key) { callback(getBooleanOrNull(key)) }
}
