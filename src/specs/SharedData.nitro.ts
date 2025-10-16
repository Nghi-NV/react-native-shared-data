import { type HybridObject } from 'react-native-nitro-modules'

export interface SharedDataOptions {
  persist?: boolean
}

export interface SharedData
  extends HybridObject<{ ios: 'swift'; android: 'kotlin' }> {
  setData(key: string, value: string | null, options?: SharedDataOptions): void

  getData(key: string): string | null

  removeData(key: string): void

  clearAllData(): void

  getAllKeys(): string[]
}
