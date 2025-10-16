#include <jni.h>
#include "NitroSharedDataOnLoad.hpp"

JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM* vm, void*) {
  return margelo::nitro::shareddata::initialize(vm);
}
