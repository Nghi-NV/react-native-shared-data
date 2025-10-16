import { NitroModules } from 'react-native-nitro-modules'
import { type SharedData as SharedDataSpec } from './specs/SharedData.nitro'

const SharedData = NitroModules.createHybridObject<SharedDataSpec>('SharedData')

export { SharedData }
