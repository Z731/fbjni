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

#include <fbjni/ByteBuffer.h>
#include <fbjni/Context.h>
#include <fbjni/JThread.h>
#include <fbjni/Parcel.h>
#include <fbjni/ReadableByteChannel.h>
#include <fbjni/fbjni.h>

#include <atomic>
#include <memory>
#include <stdexcept>
#include <string>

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

  static std::string contextOperation(
      alias_ref<JClass>,
      alias_ref<AContext> context,
      std::string operation) {
    if (!context) {
      throw std::invalid_argument("Activity is required");
    }
    if (operation == "package") {
      return context->getPackageName();
    }
    if (operation == "cache") {
      return context->getCacheDir()->getAbsolutePath();
    }
    if (operation == "files") {
      return context->getFilesDir()->getAbsolutePath();
    }
    if (operation == "application") {
      auto application = context->getApplication();
      return application ? application->toString() : "null";
    }
    throw std::invalid_argument("Unknown context operation: " + operation);
  }

  static std::string parcelOperation(alias_ref<JClass>) {
    auto parcel = AParcel::obtain();
    if (!parcel) {
      throw std::runtime_error("Parcel.obtain returned null");
    }
    parcel->recycle();
    return "Parcel.obtain / recycle 完成";
  }

  static std::string bufferOperation(
      alias_ref<JClass>,
      std::string operation,
      jint capacity) {
    if (capacity < 1 || capacity > 1024) {
      throw std::invalid_argument("Buffer capacity must be between 1 and 1024");
    }
    auto buffer = JByteBuffer::allocateDirect(capacity);
    if (operation == "allocate" || operation == "direct") {
      return buffer->isDirect() ? "true" : "false";
    }
    if (operation == "capacity") {
      return std::to_string(buffer->getDirectCapacity());
    }
    if (operation == "size") {
      return std::to_string(buffer->getDirectSize());
    }
    if (operation == "address" || operation == "bytes") {
      auto address = buffer->getDirectAddress();
      auto bytes = buffer->getDirectBytes();
      return address != nullptr && address == bytes ? "true" : "false";
    }
    if (operation == "rewind") {
      static const auto position =
          JBuffer::javaClassStatic()->getMethod<alias_ref<JBuffer>(jint)>(
              "position");
      static const auto getPosition =
          JBuffer::javaClassStatic()->getMethod<jint()>("position");
      position(buffer, 1);
      buffer->rewind();
      return std::to_string(getPosition(buffer));
    }
    if (operation == "wrap") {
      uint8_t bytes[] = {7, 8};
      auto wrapped = JByteBuffer::wrapBytes(bytes, sizeof(bytes));
      return std::to_string(wrapped->getDirectBytes()[0]) + ","
          + std::to_string(wrapped->getDirectBytes()[1]);
    }
    if (operation == "nativeOrder") {
      return JByteOrder::nativeOrder()->toString();
    }
    if (operation == "bigEndian") {
      return JByteOrder::bigEndian()->toString();
    }
    if (operation == "littleEndian") {
      return JByteOrder::littleEndian()->toString();
    }
    if (operation == "order") {
      auto ordered = buffer->order(JByteOrder::littleEndian());
      static const auto getOrder =
          JByteBuffer::javaClassStatic()->getMethod<JByteOrder()>("order");
      return getOrder(ordered)->toString();
    }
    throw std::invalid_argument("Unknown buffer operation: " + operation);
  }

  static std::string threadOperation(
      alias_ref<JClass>,
      std::string operation,
      std::string name,
      jint priority) {
    if (operation == "current") {
      return JThread::getCurrent()->toString();
    }
    auto runs = std::make_shared<std::atomic<int>>(0);
    auto runnable = [runs] { ++*runs; };
    auto thread = operation == "create"
        ? JThread::create(std::move(runnable))
        : JThread::create(std::move(runnable), std::string(name));
    if (operation == "priority") {
      return std::to_string(thread->getPriority());
    }
    if (operation == "setPriority") {
      thread->setPriority(priority);
      return std::to_string(thread->getPriority());
    }
    if (operation == "setName") {
      thread->setName(name);
      static const auto getName =
          JThread::javaClassStatic()->getMethod<JString()>("getName");
      return getName(thread)->toStdString();
    } else if (operation != "create" && operation != "createNamed"
               && operation != "startJoin") {
      throw std::invalid_argument("Unknown thread operation: " + operation);
    }
    thread->start();
    thread->join();
    return "执行次数：" + std::to_string(runs->load());
  }

  static jint readChannel(
      alias_ref<JClass>,
      alias_ref<JReadableByteChannel> channel,
      jint capacity) {
    if (!channel || capacity < 1 || capacity > 1024) {
      throw std::invalid_argument("Channel and capacity 1..1024 are required");
    }
    auto buffer = JByteBuffer::allocateDirect(capacity);
    return channel->read(buffer);
  }

  static void registerNatives() {
    javaClassStatic()->registerNatives({
        makeNativeMethod("classArrays", QuickrefExtras::classArrays),
        makeNativeMethod("getValueUnchecked", QuickrefExtras::getValueUnchecked),
        makeNativeMethod("isNested", QuickrefExtras::isNested),
        makeNativeMethod("checkPendingException", QuickrefExtras::checkPendingException),
        makeNativeMethod("contextOperation", QuickrefExtras::contextOperation),
        makeNativeMethod("parcelOperation", QuickrefExtras::parcelOperation),
        makeNativeMethod("bufferOperation", QuickrefExtras::bufferOperation),
        makeNativeMethod("threadOperation", QuickrefExtras::threadOperation),
        makeNativeMethod("readChannel", QuickrefExtras::readChannel),
    });
  }
};
} // namespace

JNIEXPORT jint JNI_OnLoad(JavaVM* vm, void*) {
  return facebook::jni::initialize(vm, [] { QuickrefExtras::registerNatives(); });
}
