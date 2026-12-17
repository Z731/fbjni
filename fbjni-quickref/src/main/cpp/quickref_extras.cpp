/*
 * Copyright (c) Facebook, Inc. and its affiliates.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

#include <fbjni/fbjni.h>

using namespace facebook::jni;

namespace {

struct JDataHolder : JavaClass<JDataHolder> {
  static constexpr auto kJavaDescriptor = "Lcom/facebook/jni/DataHolder;";

  local_ref<JString> getStr() {
    static const auto field = javaClassStatic()->getField<JString>("s");
    return getFieldValue(field);
  }
};

struct JNested : JavaClass<JNested> {
  static constexpr auto kJavaDescriptor = "Lcom/facebook/jni/Outer$Nested;";
};

struct QuickrefExtras : JavaClass<QuickrefExtras> {
  static constexpr auto kJavaDescriptor = "Lcom/facebook/jni/QuickrefExtras;";

  static local_ref<JArrayClass<JString>> classArrays(
      alias_ref<JClass>,
      alias_ref<JArrayClass<JDataHolder>> arr) {
    size_t size = arr->size();
    auto result = JArrayClass<JString>::newArray(size);
    for (size_t i = 0; i < size; ++i) {
      auto str = arr->getElement(i)->getStr();
      result->setElement(i, *str);
    }
    return result;
  }

  static jint getValueUnchecked(alias_ref<JClass>, alias_ref<JDataHolder> holder) {
    static const auto method =
        JDataHolder::javaClassStatic()->getMethod<jint() noexcept>("getValue");
    return method(holder);
  }

  static jboolean isNested(alias_ref<JClass>, alias_ref<JObject> object) {
    return object->isInstanceOf(JNested::javaClassStatic());
  }

  static void checkPendingException(alias_ref<JClass>) {
    JNIEnv* env = Environment::current();
    jclass exceptionClass = env->FindClass("java/lang/IllegalArgumentException");
    throwPendingJniExceptionAsCppException(env);
    env->ThrowNew(exceptionClass, "quickref pending exception");
    throwPendingJniExceptionAsCppException(env);
  }

  static void registerNatives() {
    javaClassStatic()->registerNatives({
        makeNativeMethod("classArrays", QuickrefExtras::classArrays),
        makeNativeMethod("getValueUnchecked", QuickrefExtras::getValueUnchecked),
        makeNativeMethod("isNested", QuickrefExtras::isNested),
        makeNativeMethod("checkPendingException", QuickrefExtras::checkPendingException),
    });
  }
};
} // namespace

JNIEXPORT jint JNI_OnLoad(JavaVM* vm, void*) {
  return facebook::jni::initialize(vm, [] { QuickrefExtras::registerNatives(); });
}
