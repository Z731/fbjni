# 为什么要封装 JNI？

## 简化代码

直接使用标准 JNI 编写的代码往往冗长且容易出错。fbjni 的目标是让 JNI 更易用、更健壮，也更便于扩展。下面的示例用原生 JNI 调用对象的 `toString()` 方法。

```cpp
// JNI 示例：toString()
std::string jniToString(JNIEnv* env, jobject self) {
  static auto cls = env->FindClass("java/lang/Object");
  static auto toStringId =
    env->GetMethodID(cls, "toString", "()Ljava/lang/String;");

  auto jstr = static_cast<jstring>(env->CallObjectMethod(self, toStringId));
  auto chbuf = env->GetStringUTFChars(jstr, nullptr);
  auto stdstr = std::string(chbuf);
  env->ReleaseStringUTFChars(jstr, chbuf);

  return stdstr;
}
```

这段代码已经相当冗长，也有一些不太直观的地方，但最重要的问题是它没有处理错误。加入错误处理后，代码如下：

```cpp
// 带错误处理的 JNI 示例：toString()
std::string jniToString(JNIEnv* env, jobject self) {
  static auto cls = env->FindClass("java/lang/Object");
  assert(cls != nullptr);
  static auto id = env->GetMethodID(cls, "toString", "()Ljava/lang/String;");
  assert(id != nullptr);

  auto jstr = static_cast<jstring>(env->CallObjectMethod(self, toStringId));
  throwIfJavaExceptionRaised(env);

  auto chbuf = env->GetStringUTFChars(jstr, nullptr);
  throwIfJavaExceptionRaised(env);

  auto stdstr = std::string(chbuf);
  env->ReleaseStringUTFChars(jstr, chbuf);

  return stdstr;
}
```
为便于阅读，示例省略了 `throwIfJavaExceptionRaised()` 的实现。使用 fbjni，既能可靠地处理错误，又能大幅精简代码。

```cpp
// fbjni 示例：toString()
std::string helperToString(alias_ref<jobject> obj) {
  static auto toStringMethod =
    findClass("java/lang/Object")->getMethod<jstring()>("toString");

  return toStringMethod(obj)->toStdString();
}
```
实际上，`toString()` 十分常用，因此 fbjni 还提供了更直接的调用方式。

```cpp
// fbjni 示例（另一种写法）：toString()
std::string helperToString(alias_ref<jobject> obj) {
  return obj->toString();
}
```
这些实现与原生 JNI 示例所做的工作基本相同。主要区别在于，fbjni 通过抛出 C++ 异常来处理所有错误，而原生 JNI 示例为了简化代码，在部分位置使用了断言。


## JNI 是一套 C 语言 API

JNI 几乎没有提供帮助管理资源的语法糖。它只规定了 API，各种 JVM 的具体实现并不相同。例如，网上的大多数文章都以 HotSpot 而非 Dalvik 为讨论前提。现有文档主要介绍 Java 调用单个独立原生函数的场景，这通常比较容易处理。但我们的代码大多是异步的，Java 与原生代码之间需要通过回调或其他方式进行有状态的交互。

## 内存生命周期

Java 和原生代码使用各自独立的堆，因此管理两端共用对象的生命周期需要格外小心。JNI 引入了引用的概念，让原生代码能够告知 JVM 自己仍在使用某个对象，避免该对象被垃圾回收。Java 调用原生函数时，传入的对象参数会自动成为局部引用，调用结束时这些引用会被释放。如果要在原生端保存状态，或从原生端主动调用 Java，就需要自行管理引用。引用来自容量有限的引用池，因此除了可能导致所指向的 Java 对象泄漏外，引用本身的泄漏或重复释放也会带来问题。fbjni 提供基于 RAII（资源获取即初始化）的智能引用，大幅简化了引用管理。

反过来，C++ 智能指针的生命周期取决于 C++ 代码是否仍持有它。虽然可以用 `reinterpret_cast` 将指向堆内存的指针存入 Java 对象，但必须确保在 Java 对象不再使用时释放对应的 C++ 内存。fbjni 的 Hybrid 类可以方便地封装这一行为。

## 异常

C++ 和 Java 代码通常都使用异常，但两者的异常机制并不兼容。异常到达 JNI 边界时就会出现问题：未在边界内捕获的 C++ 异常会导致程序中止，而 Java 异常则需要像编写 C 代码那样显式检查错误状态。未处理的 Java 异常会导致**下一次** JNI 调用中止，而那次调用可能与最初触发异常的代码毫无关系。fbjni 提供异常转换机制，让异常能够跨越语言边界传递，还提供辅助工具，用 `try/catch` 块包装 C++ 函数。

## Java 类型签名

原生函数需要以字符串形式指定对应的 Java 方法签名，这个字符串称为描述符。生成描述符是一项机械性工作，`javac` 可以代劳，但整个流程并不方便。例如，`javah` 生成的函数原型不能直接使用，因为它们假定采用隐式函数注册，而这种方式在旧版 Android 上并不可靠。描述符一旦写错，或在重构时忘记同步更新，程序通常很快就会崩溃，原因却很难定位。fbjni 提供的封装可以根据 C++ 函数原型自动推导方法签名。

## 类型安全

JNI 只提供一个基础对象类型 `jobject`，以及 `jstring`、`jclass`、`jexception` 等少数专用类型。借助 fbjni，可以较为轻松地扩展这套类型体系，在 C++ 中以类型安全的方式操作任意 Java 类。
