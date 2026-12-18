# 快速参考

可在 Android 设备或模拟器上运行配套应用，逐项查看以下 18 个主题的执行结果：

```sh
./gradlew :fbjni-quickref:installDebug
adb shell am start -n com.facebook.fbjni.quickref/.MainActivity
./gradlew :fbjni-quickref:connectedDebugAndroidTest
```

多台设备连接时，使用 `adb -s <设备序列号>` 指定启动目标。应用复用
`test/jni/doc_tests.cpp` 中的原生示例，并对对象数组、嵌套类、
`noexcept` 和待处理 JNI 异常提供补充演示。
应用支持逐项运行速查示例；有输入参数的功能提供可编辑的默认值。
此外还提供 Context、Parcel、缓冲区、线程及可读通道接口示例。
目前功能尚未覆盖 fbjni 全部公开接口。

- [定义 JavaClass 并注册方法](#registration)
- [封装构造函数](#constructor)
- [方法调用基础：Java 调用 C++ 与 C++ 调用 Java](#basic_methods)
- [跳过方法调用后的异常检查](#skip-exception-checks)
- [使用 Java 基本类型的方法](#primitives)
- [使用 Java 字符串的方法](#strings)
- [操作基本类型数组](#primitive_arrays)
- [操作对象数组](#class_arrays)
- [引用](#references)
- [定义嵌套类](#nested_class)
- [定义子类](#inheritance)
- [读取和设置字段](#fields)
- [使用 JObject 和 JClass](#jobject_jclass)
- [捕获和抛出异常](#simple_exceptions)
- [使用装箱类型](#boxed)
- [使用可迭代对象](#iterables)
- [构建集合](#collections)
- [使用直接字节缓冲区 ByteBuffer 传输数据](#byte_buffer)

<a id="registration"></a>

## 定义 JavaClass 并注册方法

```cpp
#include <fbjni/fbjni.h>
using namespace facebook::jni;
```
```cpp
// 普通类（不含 C++ 字段）的标准声明方式。
struct DocTests : JavaClass<DocTests> {
  static constexpr auto kJavaDescriptor = "Lcom/facebook/jni/DocTests;";
```
```cpp
  // 注意：这个方法的名称可以自定。
  static void registerNatives() {
    javaClassStatic()->registerNatives({
      makeNativeMethod("nativeVoidMethod", DocTests::nativeVoidMethod),
      makeNativeMethod("staticNativeVoidMethod", DocTests::staticNativeVoidMethod),
```
```cpp
jint JNI_OnLoad(JavaVM* vm, void*) {
  return facebook::jni::initialize(vm, [] {
      DocTests::registerNatives();
  });
}
```



<a id="constructor"></a>

## 封装构造函数

```java
class DataHolder {
  int i;
  String s;
  DataHolder(int i, String s) {
    this.i = i;
    this.s = s;
  }
  static DataHolder someInstance;
}
```
```cpp
struct JDataHolder : JavaClass<JDataHolder> {
  static constexpr auto kJavaDescriptor = "Lcom/facebook/jni/DataHolder;";
  // 应封装 newInstance，以便在编译期检查调用处的参数。
  static local_ref<JDataHolder> create(int i, std::string const& s) {
    // 运行时根据参数类型查找构造函数。
    return newInstance(i, s);
  }
```
```cpp
  // 另一个文件中的调用示例。
  static local_ref<JDataHolder> runConstructor(
      alias_ref<JClass> clazz) {
    // 对普通 C++ 函数的调用会在编译期接受检查。
    return JDataHolder::create(1, "hi");
  }
```



<a id="basic_methods"></a>

## 方法调用基础：Java 调用 C++ 与 C++ 调用 Java

```java
  native void nativeVoidMethod();
  static native void staticNativeVoidMethod();
  void voidMethod() {}
  static void staticVoidMethod() {}
```
```cpp
 public:
  // 为方便使用，通常应将 Java 方法封装成 C++ 方法。
  // 为简洁起见，本文其余大部分示例会直接写出调用过程。
  void callVoidMethod() {
    static const auto method = getClass()->getMethod<void()>("voidMethod");
    // self() 返回当前对象的原始 JNI 引用。
    method(self());
  }
  static void callStaticVoidMethod() {
    static const auto cls = javaClassStatic();
    static const auto method = cls->getStaticMethod<void()>("staticVoidMethod");
    method(cls);
  }

  // Java 方法的原生实现可以是私有的。
 private:
  // 对于非 Hybrid 对象，所有 JNI 方法在 C++ 端都必须是静态方法，
  // 因为只有 Hybrid 对象才能保存 C++ 状态。
  static void nativeVoidMethod(
      // 非静态方法的第一个参数是当前实例 this。
      alias_ref<DocTests> thiz) {
    // 确认收到的是预期对象。
    assert(thiz->toString() == "instance of DocTests");
    thiz->callVoidMethod();
  }
  static void staticNativeVoidMethod(
      // 静态方法的第一个参数是类对象。
      alias_ref<JClass> clazz) {
    assert(clazz->toString() == "class com.facebook.jni.DocTests");
    DocTests::callStaticVoidMethod();
  }
```



<a id="skip-exception-checks"></a>

## 跳过方法调用后的异常检查


默认情况下，调用 Java 方法后会检查是否有待处理的 Java 异常。在函数签名中加上 `noexcept` 即可跳过这一步检查：

```cpp
static auto method = JDataHolder::javaClassStatic()
    ->getMethod<jint() noexcept>("getValue");
auto value = method(holder);
```

`getStaticMethod` 和 `getNonvirtualMethod` 也支持这种写法，返回类型可以是基本类型、`void` 或引用。Java 描述符不会改变。方法查找和 C++ 参数转换仍会接受检查，也仍可能抛出异常；C++ 调用运算符本身并没有声明为 `noexcept`。

只有在确定所有可能被调用的 Java 实现都不会抛出异常时，才应使用这种写法。`noexcept` 无法在 Java 端强制执行这一约定。如果某个实现仍然抛出了异常，Java 异常就会处于待处理状态。处理该异常之前，不要继续执行常规 JNI 操作。对于接口方法和可重写的方法，不能仅因其中一个实现不抛出异常，就认为所有实现都可以安全地跳过检查。


<a id="primitives"></a>

## 使用 Java 基本类型的方法

```java
  static native long addSomeNumbers(byte b, short s, int i);
  static long doubler(int i) { return i + i; }
```
```cpp
  static jlong addSomeNumbers(alias_ref<JClass> clazz, jbyte b, jshort s, jint i) {
    static const auto doubler = clazz->getStaticMethod<jlong(jint)>("doubler");
    jlong l = doubler(clazz, 4);
    return b + s + i + l;
  }

```
参数和返回值既可以使用 JNI 类型，也可以使用 C++ 类型。如果显式提供方法或构造函数的描述符，C++ 签名中的基本类型必须与描述符匹配。例如，`(F)V` 接受一个 `jfloat` 或 `float` 参数。

  | Java 类型 | JNI 或 C++ 类型 |
  | --- | --- |
  | `boolean` | `jboolean`, `bool` |
  | `byte` | `jbyte`, `int8_t` |
  | `char` | `jchar` |
  | `short` | `jshort`, `short`, `int16_t` |
  | `int` | `jint`, `int`, `int32_t` |
  | `long` | `jlong`, `int64_t` |
  | `float` | `jfloat`, `float` |
  | `double` | `jdouble`, `double` |



<a id="strings"></a>

## 使用 Java 字符串的方法


`JString::getChars()` 返回一个只能移动、不能复制的 `local_ref<JStringChars>`。通过 `data()` 和 `size()` 可以读取 UTF-16 码元，包括内嵌的 NUL 和未配对的代理码元。字符串引用不得为空。持有字符数据期间，仍可调用 JNI 和分配内存。

持有字符缓冲区的局部对象必须在创建它的线程上销毁，且要在对应的 JNI 局部引用帧结束之前销毁。若要跨 JNI 调用或跨线程保留字符数据，请使用 `make_global(std::move(chars))`。这会转移已获取的缓冲区，并创建指向字符串的全局引用。移动后，源对象变为空，数据指针仍然有效。使用 `make_local(std::move(globalChars))` 可以将所有权转回局部引用。

持有字符缓冲区的全局对象必须在已附着到 JVM 的线程上销毁。跨线程共享时，要协调读写与重置、销毁操作，避免它们并发执行。重置或销毁持有者时，会先释放字符缓冲区，再删除字符串引用。`data()` 返回的数据不一定以 NUL 结尾。

```cpp
  static jint stringChars(alias_ref<JClass>) {
    auto string = make_jstring(std::u16string{u'a', u'\0', 0xd83d, 0xde00});
    auto chars = string->getChars();
    string.reset();  // 字符缓冲区的持有者保留了自己的局部引用。
    assert(chars->size() == 4);
    assert(chars->data()[1] == u'\0');

    // 只有在字符数据需要跨越当前 JNI 调用的生命周期，
    // 或需要转移到其他线程时，才值得付出创建全局引用的开销。
    auto globalChars = make_global(std::move(chars));
    assert(chars == nullptr);
    return globalChars->size();
  }
```

```java
  // 下方 C++ 代码使用的 Java 方法。
  static native String fancyCat(String s1, String s2);
  static native String getCString();
  static String doubler(String s) { return s + s; }
```
```cpp
  static std::string fancyCat(
      alias_ref<JClass> clazz,
      // 原生方法可以用 JString（直接的 JNI 引用）接收字符串，
      alias_ref<JString> s1,
      // 也可以用 std::string 接收（转换为标准 UTF-8）。
      std::string s2) {
    // 将 JString 转换为 std::string。
    std::string result = s1->toStdString();
    // Java 方法可以接收和返回 JString，
    static const auto doubler_java = clazz->getStaticMethod<JString(JString)>("doubler");
    result += doubler_java(clazz, *s1)->toStdString();
    // 也可以使用 std::string（从标准 UTF-8 转换）。
    static const auto doubler_std = clazz->getStaticMethod<std::string(std::string)>("doubler");
    result += doubler_std(clazz, s2)->toStdString();
    // Java 方法还可以接收 const char*，但不能返回该类型。
    static const auto doubler_char = clazz->getStaticMethod<std::string(const char*)>("doubler");
    result += doubler_char(clazz, s2.c_str())->toStdString();
    // 原生方法可以返回上述三种类型。这里返回 std::string，下例返回 const char*。
    return result;
  }

  static const char* getCString(alias_ref<JClass>) {
    // 这个字符串会在 getCString 返回之后才转换为 JString。
    // 请注意底层内存的生命周期。
    return "Watch your memory.";
  }
```

`make_jstring(std::string)` 会保留所有字节，包括内嵌的 NUL。接受指针和长度的重载可接收 UTF-8 字节或 UTF-16 码元，不要求结尾有终止符。长度超过 `jsize` 的最大值时会抛出 `std::length_error`。遇到无效的 UTF-8 输入时，仍按原有策略尽可能转换；UTF-16 码元则原样复制。

空输入会生成空的 Java 字符串。这也适用于空的 `std::u16string`，过去这种输入会生成空引用。单参数版本 `make_jstring(const char*)` 收到 `nullptr` 时仍返回空引用。接受指针和长度的重载只有在长度为零时才允许传入空指针，此时生成空字符串；若传入空指针且长度非零，则抛出 `std::invalid_argument`。

```cpp
  static local_ref<JString> stringBuffers(alias_ref<JClass>) {
    const std::string utf8("before\0after", 12);
    auto fromString = make_jstring(utf8);
    auto fromBytes = make_jstring(utf8.data(), utf8.size());
    assert(fromString->toStdString() == fromBytes->toStdString());

    const char16_t utf16[] = {u'a', u'\0', 0xd83d, 0xde00};
    auto string = make_jstring(utf16, 4);
    assert(string->size() == 4);  // UTF-16 码元数，包含 NUL。

    // 复制到调用方提供的存储区，不添加终止符，也不使用 STL 字符串。
    char16_t region[2];
    string->getRegion(2, 2, region);
    assert(region[0] == 0xd83d && region[1] == 0xde00);

    return string;
  }
```

`getRegion` 要求字符串引用非空。如果指定的区间无效，会抛出 Java 的 `StringIndexOutOfBoundsException` 异常。




<a id="primitive_arrays"></a>

## 操作基本类型数组

```java
  static native int[] primitiveArrays(int[] arr);
```
```cpp
  static local_ref<JArrayInt> primitiveArrays(
      alias_ref<JClass> clazz,
      // 每种基本类型都有相应的 JArrayX。
      alias_ref<JArrayInt> arr) {
    size_t size = arr->size();
    std::vector<jint> buffer(size + 1L);
    // 将元素复制到原生内存。
    arr->getRegion(0, size, buffer.data());
    // 将元素复制到新分配的内存中，返回 unique_ptr<int[]>。
    auto elements = arr->getRegion(0, size);
    // 使用 pin 有可能避免复制。
    {
      auto pin = arr->pin();
      for (size_t i = 0; i < pin.size(); i++) {
        // 可以读取或写入 pin[i]。
        buffer[size] += pin[i];
      }
    }
    // 分配新数组并复制数据。
    // 也可以直接写入 pin 所指向的元素来赋值。
    auto ret = JArrayInt::newArray(size + 1);
    ret->setRegion(0, size + 1, buffer.data());
    return ret;
  }
```



<a id="class_arrays"></a>

## 操作对象数组

```cpp
  static local_ref<JArrayClass<JString>> classArrays(
      alias_ref<JClass> clazz,
      alias_ref<JArrayClass<JDataHolder>> arr) {
    size_t size = arr->size();
    local_ref<JArrayClass<JString>> ret = JArrayClass<JString>::newArray(size);
    for (int i = 0; i < size; ++i) {
      local_ref<JString> str = arr->getElement(i)->getStr();
      ret->setElement(i, *str);
    }
    return ret;
  }
```



<a id="references"></a>

## 引用


  ### `alias_ref<JFoo>`
  `alias_ref` 与裸指针类似，不拥有所引用的对象，几乎只用作函数参数。

  ### `local_ref<JFoo>`
  `local_ref` 是与线程绑定的引用计数指针，返回 Java 时即失效。函数内部使用的变量应采用 `local_ref`。大多数函数也应返回 `local_ref`，由调用者在必要时将其转换为 `global_ref`。

  ### `global_ref<JFoo>`
  `global_ref` 是引用计数指针。如果在当前 Java 到 C++ 的调用结束后仍需保留某个 Java 对象的引用，应使用 `global_ref`。例如，类的成员字段通常保存全局引用。调用 `make_global` 可以从 `alias_ref` 或 `local_ref` 创建新的 `global_ref`。
```cpp
  static local_ref<JObject> convertReferences(
      alias_ref<JClass> clazz,
      alias_ref<JMyDerivedClass> derived) {
    local_ref<JMyDerivedClass> local_derived = make_local(derived);
    global_ref<JMyDerivedClass> global_derived = make_global(derived);
    // 将 global_derived 保存到需要的位置。
    return local_derived;
  }
```



<a id="nested_class"></a>

## 定义嵌套类

```java
class Outer {
  class Nested {}
}
```
```cpp
struct JNested : JavaClass<JNested> {
  static constexpr auto kJavaDescriptor = "Lcom/facebook/jni/Outer$Nested;";
  static local_ref<JNested> create() {
    return newInstance();
  }
};
```



<a id="inheritance"></a>

## 定义子类

```java
class MyBaseClass {}
class MyDerivedClass extends MyBaseClass {}
```
```cpp
struct JMyBaseClass : JavaClass<JMyBaseClass> {
  static constexpr auto kJavaDescriptor = "Lcom/facebook/jni/MyBaseClass;";
};

struct JMyDerivedClass : JavaClass<JMyDerivedClass, JMyBaseClass> {
  static constexpr auto kJavaDescriptor = "Lcom/facebook/jni/MyDerivedClass;";
};

```
这样就可以将派生类隐式转换为基类，也可以显式向下转换。未指定基类时，默认使用 `JObject` 作为基类。
```cpp
  static void castReferences(
      alias_ref<JClass> clazz,
      alias_ref<JMyBaseClass> base) {
    // 与裸指针一样，向上转换是隐式的。
    alias_ref<JObject> obj = base;
    // static_ref_cast 类似于 C++ 的 static_cast，不做运行时检查。
    alias_ref<JMyDerivedClass> derived_1 = static_ref_cast<JMyDerivedClass>(base);
    // dynamic_ref_cast 类似于 C++ 的 dynamic_cast。
    // 它会检查运行时的 Java 类型是否确实派生自目标类型。
    try {
      alias_ref<JMyDerivedClass> derived_2 = dynamic_ref_cast<JMyDerivedClass>(base);
      (void)derived_2;
    } catch (const JniException& exn) {
      // 转换失败时抛出 ClassCastException。
      throw;
    }
```



<a id="fields"></a>

## 读取和设置字段

```cpp
  void getAndSetFields() {
    static const auto cls = javaClassStatic();
    // 基本类型字段。
    static const auto iField = cls->getField<jint>("i");
    jint i = this->getFieldValue(iField);
    this->setFieldValue(iField, i + 1);
    // 对象字段既支持标准类，也支持自定义的 JavaObject 类。
    static const auto sField = cls->getField<JString>("s");
    // 读取对象字段时返回局部引用，
    local_ref<JString> s = this->getFieldValue(sField);
    // 设置字段时则可以使用任意引用。
    this->setFieldValue(sField, make_jstring(s->toStdString() + "1").get());
    // 静态字段的操作方式类似，但 getStaticField、getStaticFieldValue
    // 和 setStaticFieldValue 都必须在类对象上调用。
    static const auto someInstanceField = cls->getStaticField<JDataHolder>("someInstance");
    auto inst = cls->getStaticFieldValue(someInstanceField);
    if (!inst) {
      // 注意：此处不能用 cls，因为它声明为 const。
      getClass()->setStaticFieldValue(someInstanceField, self());
    }
  }
```



<a id="jobject_jclass"></a>

## 使用 JObject 和 JClass

```cpp
  static std::string showJObject(
      alias_ref<JClass> clazz,
      // JObject 是所有 fbjni 对象类型的基类，对应 java.lang.Object。
      alias_ref<JObject> obj,
      alias_ref<JDataHolder> data) {
    local_ref<JClass> objClass = obj->getClass();
    local_ref<JClass> dataClass = data->getClass();
    local_ref<JClass> parent = dataClass->getSuperclass();
    assert(isSameObject(parent, objClass));
    assert(data->isInstanceOf(parent));
    assert(objClass->isAssignableFrom(clazz));
    std::string str = "data=";
    {
      // 获取对象锁，直到锁对象离开作用域。
      auto lock = data->lock();
      // 调用 Object.toString，并将结果转换为 std::string。
      str += data->toString();
    }
    // 所有 JavaClass 类型都定义了 `javaobject` 类型别名，表示对应的原始 JNI 类型。
    static_assert(std::is_same<JObject::javaobject, jobject>::value, "");
    static_assert(std::is_same<JClass::javaobject, jclass>::value, "");
    static_assert(!std::is_same<JDataHolder::javaobject, jobject>::value, "");
    static_assert(std::is_convertible<JDataHolder::javaobject, jobject>::value, "");
    return str;
  }
```



<a id="simple_exceptions"></a>

## 捕获和抛出异常

```cpp
  static void catchAndThrow(
      alias_ref<JClass> clazz) {
    try {
      clazz->getStaticMethod<void()>("doesNotExist");
      assert(!"Exception wasn't thrown.");
    } catch (JniException& exn) {
      // JniException 继承自 std::exception，因此也可以用 catch (std::exception& exn) 捕获。
      local_ref<JThrowable> underlying = exn.getThrowable();
      const char* msg = exn.what();
      // 可以直接在 C++ 中抛出异常。
      // fbjni 会将其转换为合适的 Java 异常类型。
      throw std::runtime_error(std::string() + "Caught '" + msg + "'");
    }
  }
```


在直接调用 JNI 后检查异常时，可以传入已有的 `JNIEnv*`，避免重复查找。该指针必须非空，且属于发起调用的线程。无参数版本仍会查找当前线程的 JNI 环境。

```cpp
  throwPendingJniExceptionAsCppException(env);
  // 等价写法：
  FACEBOOK_JNI_THROW_PENDING_EXCEPTION(env);
```


<a id="boxed"></a>

## 使用装箱类型

```java
  static native Double scaleUp(Integer number);
```
```cpp
  static local_ref<JDouble> scaleUp(
      alias_ref<JClass> clazz,
      alias_ref<JInteger> number) {
    // 所有 Java 基本类型都有对应的装箱类型。
    // 使用 ->value() 或 ->intValue 拆箱。
    jint unboxed = number->value();
    jdouble scaled = unboxed * 1.5;
    // 使用 autobox() 或 JDouble::valueOf 装箱。
    local_ref<JDouble> ret = autobox(scaled);
    return ret;
  }
```



<a id="iterables"></a>

## 使用可迭代对象

```java
  static native String concatMatches(List<Integer> values, Map<String, Integer> names);
```
```cpp
  static std::string concatMatches(
      alias_ref<JClass> clazz,
      // 注意：不会根据 Java 声明检查泛型参数。
      alias_ref<JList<JInteger>> values,
      alias_ref<JMap<JString, JInteger>> names) {
    int sum = 0;
    std::string ret;
    // Iterator 和 Iterable 支持 C++ 迭代语法。
    // Collection、List 和 Set 支持迭代及 ->size()。
    for (const auto& elem : *values) {
      sum += elem->value();
    }
    // Map 的遍历方式与 C++ 中的映射容器类似。
    for (const auto& entry : *names) {
      if (entry.second->value() == sum) {
        ret += entry.first->toStdString();
      }
    }
    // 使用 C++17 编译时，也可以采用下面的写法。
    // for (const auto& [key, value] : *names) {
    return ret;
  }
```



<a id="collections"></a>

## 构建集合

```java
  static native Map<String, List<Integer>> buildCollections();
```
```cpp
  static local_ref<JMap<JString, JList<JInteger>>> buildCollections(
      alias_ref<JClass> clazz) {
    auto primes = JArrayList<JInteger>::create();
    primes->add(autobox(2));
    primes->add(autobox(3));
    auto wrapper = JHashMap<JString, JList<JInteger>>::create();
    wrapper->put(make_jstring("primes"), primes);
    return wrapper;
  }
```



<a id="byte_buffer"></a>

## 使用直接字节缓冲区 ByteBuffer 传输数据

```java
  static native ByteBuffer transformBuffer(ByteBuffer data);
  static void receiveBuffer(ByteBuffer buffer) {
    assertThat(buffer.capacity()).isEqualTo(2);
    assertThat(buffer.get(0)).isEqualTo((byte)2);
    assertThat(buffer.get(1)).isEqualTo((byte)3);
  }
  @Test
  public void testByteBuffers() {
    ByteBuffer data = ByteBuffer.allocateDirect(2);
    data.put(new byte[] {1, 2});
    ByteBuffer transformed = transformBuffer(data);
    receiveBuffer(transformed);
  }
```
```cpp
#include <fbjni/ByteBuffer.h>
```
```cpp
  static local_ref<JByteBuffer> transformBuffer(
      alias_ref<JClass> clazz,
      alias_ref<JByteBuffer> data) {
    // 直接 ByteBuffer 可以在 Java 与 C++ 之间高效传输大批量数据。
    if (!data->isDirect()) {
      throw std::runtime_error("Argument is not a direct buffer.");
    }
    // 将数据转换后写入局部缓冲区。
    std::vector<uint8_t> buffer(data->getDirectSize());
    uint8_t* raw_data = data->getDirectBytes();
    for (size_t i = 0; i < buffer.size(); ++i) {
      buffer[i] = raw_data[i] + 1;
    }
    // 将数据包装成缓冲区并传给 Java。
    // 注意：该缓冲区直接引用我们提供的内存。
    local_ref<JByteBuffer> wrapper = JByteBuffer::wrapBytes(buffer.data(), buffer.size());
    static const auto receiver = clazz->getStaticMethod<void(alias_ref<JByteBuffer>)>("receiveBuffer");
    receiver(clazz, wrapper);
    // 可以创建一个拥有独立内存的新缓冲区，并安全地将它返回。
    local_ref<JByteBuffer> ret = JByteBuffer::allocateDirect(buffer.size());
    std::memcpy(ret->getDirectBytes(), buffer.data(), buffer.size());
    return ret;
  }
```


