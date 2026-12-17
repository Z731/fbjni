# 附录 A · 逐目录文件与依赖清单

[总览](index.md) · [评审及模块上下游](review.md) · [类型与字段](symbols.md)

基线 c3fb4c8，按 Git 路径排序，根目录文件集中置顶。最后一列列出 C++ 直接 include（含条件分支），Java 显式 import 及同包顶层类型引用；不展开传递依赖。中列补充运行时对端、消费方或构建条件，不能把它们全当成链接依赖。二进制仅据 Wrapper 配置说明。行号以基线为准。

## .（12）

|文件|实施职责|关联方 / 条件|直接源码引用|
|---|---|---|---|
|[.gitignore](../../.gitignore)|过滤本地构建产物|Git|—|
|[CMakeLists.txt](../../CMakeLists.txt)|组装共享库、区分 Android 与主机并配置安装|C++20、JNI、lyra、test/jni（主机）|—|
|[CODE_OF_CONDUCT.md](../../CODE_OF_CONDUCT.md)|约定社区行为|社区治理|—|
|[CONTRIBUTING.md](../../CONTRIBUTING.md)|说明贡献流程|项目维护者|—|
|[LICENSE](../../LICENSE)|界定 Apache 2.0 授权|分发者|—|
|[README.md](../../README.md)|定位与 JNI 示例|docs|—|
|[build.gradle](../../build.gradle)|声明 Android 和 Maven 发布插件|子项目插件|—|
|[googletest-CMakeLists.txt.in](../../googletest-CMakeLists.txt.in)|未找到系统 GTest 时下载源码|GoogleTest main|—|
|[gradle.properties](../../gradle.properties)|定义版本、坐标和发布元数据|发布插件|—|
|[gradlew](../../gradlew)|Unix 构建入口|wrapper.jar、JVM|—|
|[gradlew.bat](../../gradlew.bat)|Windows 构建入口|wrapper.jar、JVM|—|
|[settings.gradle](../../settings.gradle)|声明两个 Gradle 项目和目录映射|两个子项目|—|

## .github（2）

|文件|实施职责|关联方 / 条件|直接源码引用|
|---|---|---|---|
|[ISSUE_TEMPLATE.md](../../.github/ISSUE_TEMPLATE.md)|规范问题复现材料|贡献者|—|
|[PULL_REQUEST_TEMPLATE.md](../../.github/PULL_REQUEST_TEMPLATE.md)|规范变更评审材料|贡献者|—|

## .github/workflows（2）

|文件|实施职责|关联方 / 条件|直接源码引用|
|---|---|---|---|
|[android.yml](../../.github/workflows/android.yml)|构建 Debug AAR、检查 Prefab 名并跑主机测试|gradlew、主机脚本、Prefab|—|
|[release.yml](../../.github/workflows/release.yml)|发布 Android 与 Java 制品|Gradle 发布任务|—|

## cxx/fbjni（15）

|文件|实施职责|关联方 / 条件|直接源码引用|
|---|---|---|---|
|[Application.h](../../cxx/fbjni/Application.h)|标识 Android Application|Application|`fbjni/fbjni.h`|
|[ByteBuffer.cpp](../../cxx/fbjni/ByteBuffer.cpp)|实现直接缓冲区分配、地址和字节序操作|NIO|`fbjni/ByteBuffer.h`、`stdexcept`|
|[ByteBuffer.h](../../cxx/fbjni/ByteBuffer.h)|定义 Buffer、ByteOrder、ByteBuffer 接口|NIO|`fbjni/fbjni.h`|
|[ClassLoader.h](../../cxx/fbjni/ClassLoader.h)|包装 Java 类加载器|ClassLoader|`fbjni/fbjni.h`|
|[Context.h](../../cxx/fbjni/Context.h)|读取包名、缓存目录和应用|Context|`fbjni/Application.h`、`fbjni/File.h`、`fbjni/fbjni.h`|
|[File.h](../../cxx/fbjni/File.h)|映射 Java 文件路径|File|`fbjni/fbjni.h`|
|[IBinder.h](../../cxx/fbjni/IBinder.h)|声明 Binder 接口类型|IBinder|`fbjni/Application.h`、`fbjni/File.h`、`fbjni/fbjni.h`|
|[JThread.h](../../cxx/fbjni/JThread.h)|包装 Java 线程|Thread|`fbjni/NativeRunnable.h`、`fbjni/fbjni.h`|
|[NativeRunnable.h](../../cxx/fbjni/NativeRunnable.h)|把 C++ 可调用对象交给 Java Runnable|NativeRunnable.java|`fbjni/fbjni.h`、`functional`|
|[OnLoad.cpp](../../cxx/fbjni/OnLoad.cpp)|注册生产库内置 native 方法|HybridData、ThreadScope、NativeRunnable、FbjniExceptionConfig|`fbjni/NativeRunnable.h`、`fbjni/fbjni.h`|
|[Parcel.h](../../cxx/fbjni/Parcel.h)|获取和回收 Parcel|Parcel|`fbjni/fbjni.h`|
|[ReadableByteChannel.cpp](../../cxx/fbjni/ReadableByteChannel.cpp)|检查接收者并调用 Java read|Java read|`fbjni/ReadableByteChannel.h`|
|[ReadableByteChannel.h](../../cxx/fbjni/ReadableByteChannel.h)|声明通道到字节缓冲区接口|NIO|`fbjni/ByteBuffer.h`、`fbjni/fbjni.h`|
|[fbjni.cpp](../../cxx/fbjni/fbjni.cpp)|初始化、查类、字符串和基本数组实现|JavaVM、HybridData|`fbjni/fbjni.h`、`cstring`、`limits`、`stdexcept`、`vector`、`fbjni/detail/utf8.h`|
|[fbjni.h](../../cxx/fbjni/fbjni.h)|聚合主要公共接口|业务 C++ 消费端|`jni.h`、`fbjni/detail/Common.h`、`fbjni/detail/CoreClasses.h`、`fbjni/detail/Environment.h`、`fbjni/detail/Exceptions.h`、`fbjni/detail/Hybrid.h`、`fbjni/detail/Iterator.h`、`fbjni/detail/JWeakReference.h`、`fbjni/detail/Log.h`、`fbjni/detail/Meta.h`、`fbjni/detail/ReferenceAllocators.h`、`fbjni/detail/References.h`、`fbjni/detail/Registration.h`|

## cxx/fbjni/detail（31）

|文件|实施职责|关联方 / 条件|直接源码引用|
|---|---|---|---|
|[Boxed.h](../../cxx/fbjni/detail/Boxed.h)|基本类型装箱与拆箱|装箱类|`CoreClasses.h`|
|[Common.h](../../cxx/fbjni/detail/Common.h)|公共断言、属性与基础约定|公共头|`functional`、`jni.h`、`android/log.h`、`cstdio`|
|[CoreClasses-inl.h](../../cxx/fbjni/detail/CoreClasses-inl.h)|实现对象调用、字符视图和数组访问|JVM 对象操作|`stdlib.h`、`string.h`、`type_traits`、`Common.h`、`Exceptions.h`、`Meta.h`、`MetaConvert.h`|
|[CoreClasses.h](../../cxx/fbjni/detail/CoreClasses.h)|定义对象、类、字符串、数组与异常包装|JNI 对象|`Meta-forward.h`、`References-forward.h`、`TypeTraits.h`、`memory`、`jni.h`、`fbjni/detail/SimpleFixedString.h`、`CoreClasses-inl.h`|
|[Environment.cpp](../../cxx/fbjni/detail/Environment.cpp)|管理 VM、线程附着、TLS 和类加载上下文|ThreadScopeSupport.java|`fbjni/fbjni.h`、`sys/prctl.h`、`functional`、`vector`、`pthread.h`、`windows.h`|
|[Environment.h](../../cxx/fbjni/detail/Environment.h)|声明当前环境与线程作用域|TLS|`jni.h`、`functional`、`string`|
|[Exceptions.cpp](../../cxx/fbjni/detail/Exceptions.cpp)|转换异常、格式化消息并衔接栈信息|Java 异常族、Lyra（条件）|`CoreClasses.h`、`Log.h`、`MetaConvert.h`、`lyra/lyra.h`、`lyra/lyra_exceptions.h`、`stdio.h`、`atomic`、`cstdlib`、`ios`、`optional`、`stdexcept`、`string`、`system_error`、`jni.h`、`cxxabi.h`|
|[Exceptions.h](../../cxx/fbjni/detail/Exceptions.h)|定义异常对象和检查接口|JThrowable|`stdexcept`、`string`、`jni.h`、`Common.h`、`CoreClasses.h`、`References.h`|
|[FbjniApi.h](../../cxx/fbjni/detail/FbjniApi.h)|控制共享库符号可见性|编译器|—|
|[Hybrid.cpp](../../cxx/fbjni/detail/Hybrid.cpp)|创建 HybridData、取指针并注册删除入口|HybridData.java|`fbjni/fbjni.h`|
|[Hybrid.h](../../cxx/fbjni/detail/Hybrid.h)|定义混合类型、构造和实例解析|HybridClassBase.java|`memory`、`type_traits`、`fbjni/detail/SimpleFixedString.h`、`CoreClasses.h`|
|[Iterator-inl.h](../../cxx/fbjni/detail/Iterator-inl.h)|推进集合游标并读取 Java 辅助字段|IteratorHelper、MapIteratorHelper|—|
|[Iterator.h](../../cxx/fbjni/detail/Iterator.h)|定义集合、映射和迭代接口|java.util|`CoreClasses.h`、`Iterator-inl.h`|
|[JWeakReference.h](../../cxx/fbjni/detail/JWeakReference.h)|包装 Java 弱引用对象|java.lang.ref|`CoreClasses.h`|
|[Log.h](../../cxx/fbjni/detail/Log.h)|按平台输出日志|平台日志|`android/log.h`、`stdlib.h`|
|[Meta-forward.h](../../cxx/fbjni/detail/Meta-forward.h)|前置声明签名与成员访问类型|Meta.h|—|
|[Meta-inl.h](../../cxx/fbjni/detail/Meta-inl.h)|实现方法调用、字段访问与签名构造|JNI 成员访问|`jni.h`、`fbjni/detail/SimpleFixedString.h`、`Boxed.h`、`Common.h`、`Exceptions.h`、`MetaConvert.h`、`References.h`|
|[Meta.h](../../cxx/fbjni/detail/Meta.h)|描述 JNI 类型、方法与字段|描述符|`string`、`type_traits`、`jni.h`、`fbjni/detail/FbjniApi.h`、`fbjni/detail/SimpleFixedString.h`、`References-forward.h`、`TypeTraits.h`、`android/log.h`、`Meta-inl.h`|
|[MetaConvert.h](../../cxx/fbjni/detail/MetaConvert.h)|映射实参、返回值及 jvalue 数组|注册与调用|`array`、`utility`、`jni.h`、`Common.h`、`References.h`|
|[ReferenceAllocators-inl.h](../../cxx/fbjni/detail/ReferenceAllocators-inl.h)|实现三类引用的创建、删除及调试计数|JNI 引用表|`atomic`、`cassert`、`new`、`fbjni/detail/FbjniApi.h`、`Environment.h`|
|[ReferenceAllocators.h](../../cxx/fbjni/detail/ReferenceAllocators.h)|声明引用分配策略|引用族|`Common.h`、`ReferenceAllocators-inl.h`|
|[References-forward.h](../../cxx/fbjni/detail/References-forward.h)|声明引用族和底层对象表示|引用族|`ReferenceAllocators.h`|
|[References-inl.h](../../cxx/fbjni/detail/References-inl.h)|实现复制、移动、重置与弱引用提升|引用表|`new`、`CoreClasses.h`|
|[References.cpp](../../cxx/fbjni/detail/References.cpp)|按平台判断引用种类检查是否可用|JVM 版本|`References.h`|
|[References.h](../../cxx/fbjni/detail/References.h)|定义借用、持有与局部帧接口|引用表|`cassert`、`cstddef`、`type_traits`、`jni.h`、`ReferenceAllocators.h`、`References-forward.h`、`TypeTraits.h`、`References-inl.h`|
|[Registration-inl.h](../../cxx/fbjni/detail/Registration-inl.h)|选择注册包装器、转换参数并处理异常|异常翻译|`Exceptions.h`、`Hybrid.h`|
|[Registration.h](../../cxx/fbjni/detail/Registration.h)|提供 native 注册接口|注册表|`jni.h`、`References.h`、`Registration-inl.h`|
|[SimpleFixedString.h](../../cxx/fbjni/detail/SimpleFixedString.h)|编译期拼接固定容量字符串|签名元数据|`cassert`、`cstring`、`exception`、`stdexcept`、`string`、`utility`|
|[TypeTraits.h](../../cxx/fbjni/detail/TypeTraits.h)|判断 JNI 标量、数组和引用类别|模板约束|`type_traits`、`References-forward.h`|
|[utf8.cpp](../../cxx/fbjni/detail/utf8.cpp)|转换 UTF-16、UTF-8 和 Modified UTF-8|编码转换|`utf8.h`、`Log.h`|
|[utf8.h](../../cxx/fbjni/detail/utf8.h)|声明编码函数与字符提取器|JNI 字符串|`cstdint`、`string`、`jni.h`|

## cxx/lyra（6）

|文件|实施职责|关联方 / 条件|直接源码引用|
|---|---|---|---|
|[cxa_throw.cpp](../../cxx/lyra/cxa_throw.cpp)|关联异常对象与抛出栈、转交析构|异常 ABI|`atomic`、`cassert`、`mutex`、`stdexcept`、`unordered_map`、`cxxabi.h`、`lyra/lyra_exceptions.h`|
|[lyra.cpp](../../cxx/lyra/lyra.cpp)|展开栈并解析符号|平台展开器|`lyra/lyra.h`、`atomic`、`iomanip`、`ios`、`memory`、`ostream`、`vector`、`dlfcn.h`、`unwind.h`、`fbjni/detail/Log.h`|
|[lyra.h](../../cxx/lyra/lyra.h)|定义指令地址和栈帧模型|符号化|`iomanip`、`string`、`vector`|
|[lyra_breakpad.cpp](../../cxx/lyra/lyra_breakpad.cpp)|提供可覆盖的构建 ID 占位实现|默认无实际 ID|`lyra/lyra.h`|
|[lyra_exceptions.cpp](../../cxx/lyra/lyra_exceptions.cpp)|提取并输出异常轨迹|异常对象|`lyra/lyra_exceptions.h`、`cstdlib`、`exception`、`sstream`、`typeinfo`、`fbjni/detail/Log.h`|
|[lyra_exceptions.h](../../cxx/lyra/lyra_exceptions.h)|定义异常轨迹持有者和钩子信息|C++ 异常|`exception`、`typeinfo`、`vector`、`lyra/lyra.h`|

## docs（6）

|文件|实施职责|关联方 / 条件|直接源码引用|
|---|---|---|---|
|[android_setup.md](../../docs/android_setup.md)|指导 Android 消费端接入|Android AAR|—|
|[build_quickref.py](../../docs/build_quickref.py)|合并 Java 与 C++ 示例生成速查表|quickref_toc.txt、DocTests.java、doc_tests.cpp|`collections`、`itertools`、`re`、`sys`|
|[maintainers.md](../../docs/maintainers.md)|维护与发布说明|发布流程|—|
|[quickref.md](../../docs/quickref.md)|按主题展示可测试示例|build_quickref.py 生成|`fbjni/fbjni.h`、`fbjni/ByteBuffer.h`|
|[quickref_toc.txt](../../docs/quickref_toc.txt)|规定速查表章节顺序|生成脚本|—|
|[rationale.md](../../docs/rationale.md)|解释封装 JNI 的设计动机|JNI 规范|—|

## fbjni-android（1）

|文件|实施职责|关联方 / 条件|直接源码引用|
|---|---|---|---|
|[build.gradle](../../fbjni-android/build.gradle)|打包 Android AAR 和 Prefab|../java、根 CMake、NativeLoader、编译注解|—|

## fbjni-java-only（1）

|文件|实施职责|关联方 / 条件|直接源码引用|
|---|---|---|---|
|[build.gradle](../../fbjni-java-only/build.gradle)|打包 Java 库并配置主机测试|../java、../test、NativeLoader、注解和测试框架|—|

## gradle/wrapper（2）

|文件|实施职责|关联方 / 条件|直接源码引用|
|---|---|---|---|
|[gradle-wrapper.jar](../../gradle/wrapper/gradle-wrapper.jar)|启动指定 Gradle 发行版的二进制引导器|wrapper.properties|—|
|[gradle-wrapper.properties](../../gradle/wrapper/gradle-wrapper.properties)|指定发行地址和缓存设置|Gradle 9.4.1|—|

## java/com/facebook/jni（11）

|文件|实施职责|关联方 / 条件|直接源码引用|
|---|---|---|---|
|[CppException.java](../../java/com/facebook/jni/CppException.java)|承载常规 C++ 异常|Exceptions.cpp|`com.facebook.infer.annotation.Nullsafe`、`com.facebook.jni.annotations.DoNotStrip`|
|[CppSystemErrorException.java](../../java/com/facebook/jni/CppSystemErrorException.java)|附带系统错误码|Exceptions.cpp|`com.facebook.infer.annotation.Nullsafe`、`com.facebook.jni.annotations.DoNotStrip`、`CppException`|
|[DestructorThread.java](../../java/com/facebook/jni/DestructorThread.java)|维护虚引用队列、注册栈和待清理链表|ReferenceQueue|`java.lang.ref.PhantomReference`、`java.lang.ref.ReferenceQueue`、`java.util.concurrent.atomic.AtomicReference`、`HybridData`|
|[FbjniExceptionConfig.java](../../java/com/facebook/jni/FbjniExceptionConfig.java)|设置异常引用释放策略|OnLoad.cpp|`com.facebook.jni.annotations.DoNotStrip`、`com.facebook.soloader.nativeloader.NativeLoader`|
|[HybridClassBase.java](../../java/com/facebook/jni/HybridClassBase.java)|为继承式混合对象提供基类|Hybrid.h|`com.facebook.jni.annotations.DoNotStrip`、`HybridData`|
|[HybridData.java](../../java/com/facebook/jni/HybridData.java)|持有清理节点并提供同步释放|Hybrid.cpp|`com.facebook.jni.annotations.DoNotStripAny`、`com.facebook.soloader.nativeloader.NativeLoader`、`DestructorThread`|
|[IteratorHelper.java](../../java/com/facebook/jni/IteratorHelper.java)|缓存当前集合元素|Iterator-inl.h|`com.facebook.jni.annotations.DoNotStrip`、`java.util.Iterator`、`javax.annotation.Nullable`|
|[MapIteratorHelper.java](../../java/com/facebook/jni/MapIteratorHelper.java)|缓存当前映射键值|Iterator-inl.h|`com.facebook.jni.annotations.DoNotStrip`、`java.util.Iterator`、`java.util.Map`、`javax.annotation.Nullable`|
|[NativeRunnable.java](../../java/com/facebook/jni/NativeRunnable.java)|把 Runnable.run 转交原生回调|NativeRunnable.h|`com.facebook.jni.annotations.DoNotStrip`、`HybridData`|
|[ThreadScopeSupport.java](../../java/com/facebook/jni/ThreadScopeSupport.java)|经 Java 栈帧回调原生函数|Environment.cpp|`com.facebook.jni.annotations.DoNotStrip`、`com.facebook.soloader.nativeloader.NativeLoader`|
|[UnknownCppException.java](../../java/com/facebook/jni/UnknownCppException.java)|标识未知 C++ 异常|Exceptions.cpp|`com.facebook.infer.annotation.Nullsafe`、`com.facebook.jni.annotations.DoNotStrip`、`CppException`|

## java/com/facebook/jni/annotations（2）

|文件|实施职责|关联方 / 条件|直接源码引用|
|---|---|---|---|
|[DoNotStrip.java](../../java/com/facebook/jni/annotations/DoNotStrip.java)|标记按名称访问的成员或类型|代码保留规则|`java.lang.annotation.RetentionPolicy.CLASS`、`java.lang.annotation.ElementType`、`java.lang.annotation.Retention`、`java.lang.annotation.Target`|
|[DoNotStripAny.java](../../java/com/facebook/jni/annotations/DoNotStripAny.java)|标记需整体保留的类型|代码保留规则|`java.lang.annotation.RetentionPolicy.CLASS`、`java.lang.annotation.ElementType`、`java.lang.annotation.Retention`、`java.lang.annotation.Target`|

## scripts（1）

|文件|实施职责|关联方 / 条件|直接源码引用|
|---|---|---|---|
|[run-host-tests.sh](../../scripts/run-host-tests.sh)|编排主机编译、CTest 和 JVM 测试|CMake、make、Gradle|—|

## test（9）

|文件|实施职责|关联方 / 条件|直接源码引用|
|---|---|---|---|
|[AndroidManifest.xml](../../test/AndroidManifest.xml)|描述测试应用清单|Android 工具链|—|
|[BaseFBJniTests.java](../../test/BaseFBJniTests.java)|初始化加载器和测试库|fbjni、fbjni-tests|`com.facebook.infer.annotation.Nullsafe`、`com.facebook.soloader.nativeloader.NativeLoader`、`com.facebook.soloader.nativeloader.SystemDelegate`、`org.junit.BeforeClass`、`org.junit.Rule`、`org.junit.rules.ExpectedException`|
|[ByteBufferTests.java](../../test/ByteBufferTests.java)|验证直接缓冲区和字节序|byte_buffer_tests.cpp|`org.assertj.core.api.Assertions.assertThat`、`com.facebook.infer.annotation.Nullsafe`、`java.nio.Buffer`、`java.nio.ByteBuffer`、`java.nio.ByteOrder`、`java.nio.FloatBuffer`、`org.junit.Test`、`BaseFBJniTests`|
|[DocTests.java](../../test/DocTests.java)|验证速查表示例 Java 端|doc_tests.cpp|`org.assertj.core.api.Assertions.assertThat`、`org.assertj.core.api.Assertions.failBecauseExceptionWasNotThrown`、`com.facebook.infer.annotation.Nullsafe`、`com.facebook.soloader.nativeloader.NativeLoader`、`java.nio.ByteBuffer`、`java.util.Arrays`、`java.util.HashSet`、`java.util.List`、`java.util.Map`、`java.util.TreeMap`、`org.junit.BeforeClass`、`org.junit.Test`、`BaseFBJniTests`|
|[FBJniTests.java](../../test/FBJniTests.java)|验证类型、方法、引用、线程与异常|fbjni_tests.cpp|`org.assertj.core.api.Assertions.assertThat`、`org.mockito.Mockito.verify`、`com.facebook.jni.annotations.DoNotStrip`、`java.io.IOException`、`java.util.ArrayList`、`java.util.concurrent.Callable`、`java.util.concurrent.FutureTask`、`javax.annotation.Nullable`、`org.assertj.core.api.Fail`、`org.junit.Test`、`org.junit.runner.RunWith`、`org.mockito.Mock`、`org.mockito.junit.MockitoJUnitRunner`、`CppException`、`CppSystemErrorException`、`UnknownCppException`、`BaseFBJniTests`|
|[HybridTests.java](../../test/HybridTests.java)|验证混合对象构造、继承和析构|hybrid_tests.cpp|`org.assertj.core.api.Assertions.assertThat`、`com.facebook.infer.annotation.Nullsafe`、`com.facebook.jni.annotations.DoNotStrip`、`org.junit.Test`、`HybridClassBase`、`HybridData`、`BaseFBJniTests`|
|[IteratorTests.java](../../test/IteratorTests.java)|验证集合及映射遍历|iterator_tests.cpp|`org.assertj.core.api.Assertions.assertThat`、`java.util.ArrayList`、`java.util.HashMap`、`java.util.List`、`java.util.Map`、`org.junit.Test`、`BaseFBJniTests`|
|[PrimitiveArrayTests.java](../../test/PrimitiveArrayTests.java)|验证基本数组和不同访问模式|primitive_array_tests.cpp|`org.assertj.core.api.Assertions.assertThat`、`org.assertj.core.api.Assertions.offset`、`org.junit.Assume.assumeFalse`、`org.junit.Assume.assumeTrue`、`org.junit.Ignore`、`org.junit.Test`、`BaseFBJniTests`|
|[ReadableByteChannelTests.java](../../test/ReadableByteChannelTests.java)|验证通道读取与结束条件|readable_byte_channel_tests.cpp|`org.assertj.core.api.Assertions.assertThat`、`com.facebook.infer.annotation.Nullsafe`、`java.nio.ByteBuffer`、`java.nio.channels.ReadableByteChannel`、`java.util.Arrays`、`org.junit.Test`、`BaseFBJniTests`|

## test/jni（15）

|文件|实施职责|关联方 / 条件|直接源码引用|
|---|---|---|---|
|[CMakeLists.txt](../../test/jni/CMakeLists.txt)|声明主机测试库和两个 CTest 可执行目标|根 CMake、Threads、GTest|—|
|[byte_buffer_tests.cpp](../../test/jni/byte_buffer_tests.cpp)|执行缓冲区原生断言|ByteBufferTests|`vector`、`fbjni/ByteBuffer.h`、`fbjni/fbjni.h`、`expect.h`|
|[doc_tests.cpp](../../test/jni/doc_tests.cpp)|提供示例实现和独立注册入口|DocTests|`cassert`、`cstring`、`stdexcept`、`type_traits`、`vector`、`fbjni/fbjni.h`、`fbjni/ByteBuffer.h`|
|[expect.h](../../test/jni/expect.h)|为 JNI 用例提供断言辅助|原生测试|`fbjni/detail/Log.h`|
|[fbjni_onload.cpp](../../test/jni/fbjni_onload.cpp)|集中注册六组测试|六个 Register 入口|`jni.h`、`fbjni/fbjni.h`|
|[fbjni_tests.cpp](../../test/jni/fbjni_tests.cpp)|执行核心 JNI 行为验证|FBJniTests、跨库夹具|`algorithm`、`chrono`、`ios`、`limits`、`optional`、`stdexcept`、`system_error`、`thread`、`type_traits`、`fbjni/JThread.h`、`fbjni/fbjni.h`、`expect.h`、`no_rtti.h`、`inter_dso_exception_test_2/Test.h`|
|[hybrid_tests.cpp](../../test/jni/hybrid_tests.cpp)|实现混合测试类与析构观察|HybridTests|`fbjni/fbjni.h`、`condition_variable`、`mutex`|
|[iterator_tests.cpp](../../test/jni/iterator_tests.cpp)|验证 C++ 侧集合遍历|IteratorTests|`algorithm`、`unordered_map`、`unordered_set`、`vector`、`fbjni/fbjni.h`、`expect.h`|
|[modified_utf8_test.cpp](../../test/jni/modified_utf8_test.cpp)|检查 Modified UTF-8 编码|CTest|`gtest/gtest.h`、`fbjni/detail/utf8.h`、`vector`|
|[no_rtti.cpp](../../test/jni/no_rtti.cpp)|从独立库抛出自定义异常|FBJniTests|`no_rtti.h`、`stdexcept`|
|[no_rtti.h](../../test/jni/no_rtti.h)|声明异常测试接口|no_rtti.cpp|—|
|[primitive_array_tests.cpp](../../test/jni/primitive_array_tests.cpp)|验证数组内容、读写和释放|PrimitiveArrayTests|`cmath`、`vector`、`fbjni/fbjni.h`、`expect.h`|
|[readable_byte_channel_tests.cpp](../../test/jni/readable_byte_channel_tests.cpp)|调用通道包装并检查读取结果|ReadableByteChannelTests|`fbjni/ByteBuffer.h`、`fbjni/ReadableByteChannel.h`、`fbjni/fbjni.h`、`vector`、`expect.h`|
|[simple_fixed_string_tests.cpp](../../test/jni/simple_fixed_string_tests.cpp)|验证固定字符串编译期操作|未列入 test/jni/CMakeLists.txt|`gtest/gtest.h`、`fbjni/detail/SimpleFixedString.h`|
|[utf16toUTF8_test.cpp](../../test/jni/utf16toUTF8_test.cpp)|验证 UTF-16 转 UTF-8|CTest|`gtest/gtest.h`、`fbjni/detail/utf8.h`|

## test/jni/inter_dso_exception_test_1（2）

|文件|实施职责|关联方 / 条件|直接源码引用|
|---|---|---|---|
|[Test.cpp](../../test/jni/inter_dso_exception_test_1/Test.cpp)|第一共享库产生异常|DSO 2 调用|`Test.h`、`fbjni/fbjni.h`|
|[Test.h](../../test/jni/inter_dso_exception_test_1/Test.h)|声明第一库测试入口|DSO 1|—|

## test/jni/inter_dso_exception_test_2（2）

|文件|实施职责|关联方 / 条件|直接源码引用|
|---|---|---|---|
|[Test.cpp](../../test/jni/inter_dso_exception_test_2/Test.cpp)|第二共享库调用第一库并验证异常传播|DSO 1|`Test.h`、`fbjni/fbjni.h`、`inter_dso_exception_test_1/Test.h`|
|[Test.h](../../test/jni/inter_dso_exception_test_2/Test.h)|声明第二库两条入口|DSO 2|—|

## 快照之外

工作区另有未跟踪的 `Z731_Chat_fbjni.txt`（需求记录，不参与构建）。本次新增的 index、review、files、symbols、slides、interview 六份 Markdown 不计入基线。忽略项、构建缓存和 Git 内部数据不纳入文件数。
