package com.margelo.nitro.shareddata

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import androidx.core.content.edit
import com.margelo.nitro.NitroModules

class HybridSharedData : HybridSharedDataSpec() {
  private val memoryStorage: MutableMap<String, String> = mutableMapOf()
  private val keyPrefix = "RNSharedData_"
  private val persistedKeysKey = "RNSharedData_PersistedKeys"
  private val sharedPreferences =
          NitroModules.applicationContext?.getSharedPreferences(
                  "RNSharedData",
                  Context.MODE_PRIVATE
          )
  private val persistedKeys: MutableSet<String> =
          sharedPreferences?.getStringSet(persistedKeysKey, emptySet())?.toMutableSet()
                  ?: mutableSetOf()

  override fun setData(key: String, value: String?, options: SharedDataOptions?) {
    val shouldPersist = options?.persist ?: false

    if (shouldPersist) {
      if (sharedPreferences == null) {
        Log.e("HybridSharedData", "SharedPreferences is not initialized.")
        return
      }
      val prefixedKey = keyPrefix + key
      val editor = sharedPreferences.edit()

      if (value != null) {
        memoryStorage[key] = value
        editor.putString(prefixedKey, value)
        persistedKeys.add(key)
        editor.putStringSet(persistedKeysKey, persistedKeys)
        editor.apply()
      } else {
        memoryStorage.remove(key)
        editor.remove(prefixedKey)
        persistedKeys.remove(key)
        editor.putStringSet(persistedKeysKey, persistedKeys)
        editor.apply()
      }
    } else {
      if (value != null) {
        memoryStorage[key] = value
      } else {
        memoryStorage.remove(key)
      }
    }
  }

  override fun getData(key: String): String? {
    memoryStorage[key]?.let {
      return it
    }

    if (persistedKeys.contains(key)) {
      val prefixedKey = keyPrefix + key
      return sharedPreferences?.getString(prefixedKey, null)
    }

    return null
  }

  @SuppressLint("SuspiciousIndentation")
  override fun removeData(key: String) {
    memoryStorage.remove(key)

    if (persistedKeys.contains(key)) {
      val prefixedKey = keyPrefix + key
      sharedPreferences?.edit {
        remove(prefixedKey)
        persistedKeys.remove(key)
        putStringSet(persistedKeysKey, persistedKeys)
      }
    }
  }

  override fun clearAllData() {
    memoryStorage.clear()

    sharedPreferences?.edit {
      for (key in persistedKeys) {
        val prefixedKey = keyPrefix + key
        remove(prefixedKey)
      }

      persistedKeys.clear()
      remove(persistedKeysKey)
    }
  }

  override fun getAllKeys(): Array<String> {
    val allKeys = mutableSetOf<String>()
    allKeys.addAll(memoryStorage.keys)
    allKeys.addAll(persistedKeys)
    return allKeys.sorted().toTypedArray()
  }
}
