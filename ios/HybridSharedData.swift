import Foundation
import NitroModules

class HybridSharedData: HybridSharedDataSpec {
    private var memoryStorage: [String: String] = [:]
    private let keyPrefix = "RNSharedData_"
    private let userDefaults = UserDefaults.standard
    private var persistedKeys: Set<String> = []
    private let persistedKeysKey = "RNSharedData_PersistedKeys"
    
    override init() {
        if let keys = userDefaults.array(forKey: persistedKeysKey) as? [String] {
          persistedKeys = Set(keys)
        }
    }
    
    func setData(key: String, value: String?, options: SharedDataOptions?) throws {
        let shouldPersist = options?.persist ?? false
            
        if shouldPersist {
          let prefixedKey = keyPrefix + key
          
          if let value = value {
            memoryStorage[key] = value
            userDefaults.set(value, forKey: prefixedKey)
            persistedKeys.insert(key)
            userDefaults.set(Array(persistedKeys), forKey: persistedKeysKey)
            userDefaults.synchronize()
          } else {
            memoryStorage.removeValue(forKey: key)
            userDefaults.removeObject(forKey: prefixedKey)
            persistedKeys.remove(key)
            userDefaults.set(Array(persistedKeys), forKey: persistedKeysKey)
            userDefaults.synchronize()
          }
        } else {
          if let value = value {
            memoryStorage[key] = value
          } else {
            memoryStorage.removeValue(forKey: key)
          }
        }
    }
    
    func getData(key: String) throws -> String? {
        if let value = memoryStorage[key] {
          return value
        }
        
        if persistedKeys.contains(key) {
          let prefixedKey = keyPrefix + key
          return userDefaults.string(forKey: prefixedKey)
        }
        
        return nil
    }
    
    func removeData(key: String) throws {
        memoryStorage.removeValue(forKey: key)
        
        if persistedKeys.contains(key) {
          let prefixedKey = keyPrefix + key
          userDefaults.removeObject(forKey: prefixedKey)
          persistedKeys.remove(key)
          userDefaults.set(Array(persistedKeys), forKey: persistedKeysKey)
          userDefaults.synchronize()
        }
    }
    
    func clearAllData() throws {
        memoryStorage.removeAll()
        
        for key in persistedKeys {
          let prefixedKey = keyPrefix + key
          userDefaults.removeObject(forKey: prefixedKey)
        }
        
        persistedKeys.removeAll()
        userDefaults.removeObject(forKey: persistedKeysKey)
        userDefaults.synchronize()
    }
    
    func getAllKeys() throws -> [String] {
        var allKeys = Set(memoryStorage.keys)
        allKeys.formUnion(persistedKeys)
        return Array(allKeys).sorted()
    }
}
