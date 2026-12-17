# fbjni 技术评审｜从加载到资源释放

[单页结论](index.md) · [逐文件清单](files.md) · [逐类与字段](symbols.md) · [会议稿](slides.md) · [口述稿](interview.md)

**评审基线：`Z731/fbjni@c3fb4c8`。** 本文回答三个问题：哪些约束能由 C++ 类型承担，哪些仍要 JVM 核对，谁为跨调用资源负责。图中实线含义由各图注明；虚线为条件关系或运行时桥接。图只展开关键边，完整文件索引另列。

## 1. 仓库、工程与包

当前工作区是一个仓库，不是多个独立代码库。发布元数据指向 [facebookincubator/fbjni](https://github.com/facebookincubator/fbjni)，本报告不推断分支与上游的差异。设计动机见 [rationale](../rationale.md)，接入示例见 [android_setup](../android_setup.md)。构建参数以本提交脚本为准。

|工程 / 目标|输入 → 输出|边界|
|---|---|---|
|`fbjni-root-project`|[settings.gradle](../../settings.gradle) → 两个子项目|根插件、仓库与发布元数据共用；项目名与目录名不完全一致|
|`:fbjni`|[fbjni-android](../../fbjni-android/build.gradle) + `../java` + 根 CMake → AAR|通过 Prefab 暴露 `cxx/` 头；指定 `c++_shared`，ABI 为 x86、x86_64、armeabi-v7a、arm64-v8a|
|`:fbjni-java-only`|[Java 工程](../../fbjni-java-only/build.gradle) + `../java` → Java 库；`../test` → JVM 测试|不依赖另一个 Gradle 子项目；测试用 `LD_LIBRARY_PATH` 设置 `java.library.path`|
|CMake `fbjni`|[根 CMake](../../CMakeLists.txt) 收集 13 个生产 `.cpp` → 共享库|Android 链接 android、log；主机从 `JAVA_HOME` 查 JNI 头。可用 `FBJNI_SKIP_TESTS` 跳过主机测试配置|
|主机辅助目标|[测试 CMake](../../test/jni/CMakeLists.txt) → 5 个测试共享库、2 个测试可执行文件|`fbjni-tests`、`doc_tests`、两份跨库异常夹具、`no_rtti` 与生产库分开|

|包 / 命名空间|职责和消费者|
|---|---|
|`com.facebook.jni`|Java 运行时对象、异常、集合游标及线程回调；同包的 Java 测试来自独立源集|
|`com.facebook.jni.annotations`|`DoNotStrip`、`DoNotStripAny` 标识需保留的名称；消费者仍应核实具体压缩规则|
|`com.facebook.fbjni`|Android Gradle namespace，不能据此改写 JNI 查类路径 `com/facebook/jni/...`|
|`facebook::jni`|业务使用的对象、引用、注册、混合类及线程 API|
|`facebook::jni::detail` / `internal`|实现级类型选择、参数封送、引用表示、描述符拼接与调试计数；目录 `detail` 也定义公开可用类型|
|`facebook::lyra`|原生栈采集、符号和异常轨迹；随库编译，不是独立 Maven 依赖|
|`nortti`|主机测试的独立异常夹具；名称不能证明编译器已禁用 RTTI|

## 2. 根目录模块关系与运行分层

**构建视图：A → B 表示 A 需要 B。** 文档生成和发布不是运行时依赖。

```mermaid
flowchart TD
  CI[".github/workflows/android.yml"] --> W["gradlew + gradle/wrapper"]
  CI --> H["scripts/run-host-tests.sh"]
  R[".github/workflows/release.yml"] --> W
  W --> G["settings.gradle + build.gradle + gradle.properties"]
  G --> A["fbjni-android :fbjni"]
  G --> B["fbjni-java-only"]
  A --> J["java/com/facebook/jni"]
  B --> J
  A --> C["根 CMakeLists.txt : fbjni"]
  C --> F["cxx/fbjni + detail"]
  C --> L["cxx/lyra"]
  H --> C
  H --> B
  B -.测试源集.-> T["test/*.java"]
  C -.主机且启用测试.-> N["test/jni/CMakeLists.txt"]
  N -.系统缺少 GTest.-> D["googletest-CMakeLists.txt.in"]
  Q["docs/build_quickref.py"] --> T
  Q --> X["test/jni/doc_tests.cpp"]
  Q --> Y["docs/quickref_toc.txt"]
```

**运行视图：箭头表示调用或服务请求。** Java 主调和 C++ 主调共享同一组生命周期规则。

```mermaid
flowchart LR
  J["Java 调用者"] --> R["已注册 native 入口"]
  R --> W["参数转换 / 混合实例解析"]
  W --> C["C++ 业务函数"]
  C --> O["JavaClass / JClass / JMethod"]
  O --> VM["JNIEnv / JVM"]
  VM --> JT["Java 目标方法"]
  W --> S["线程环境、引用、异常"]
  O --> S
  S --> VM
  S -.异常轨迹.-> L["Lyra"]
```

## 3. 文件级依赖图

**根文件编排**：箭头表示读取、配置或描述。根目录不含 C++/Java 类；类图需下钻源码树。许可证、协作规则和忽略文件不参与编译。

```mermaid
flowchart LR
  U["gradlew"] --> J["gradle-wrapper.jar"]
  V["gradlew.bat"] --> J
  J --> P["gradle-wrapper.properties"]
  J --> G["Gradle"]
  G --> S["settings.gradle"]
  G --> B["build.gradle"]
  G --> M["gradle.properties"]
  S --> A["fbjni-android/build.gradle"]
  S --> H["fbjni-java-only/build.gradle"]
  A --> C["CMakeLists.txt"]
  C -.下载回退.-> T["googletest-CMakeLists.txt.in"]
  D["README.md"] --> L["LICENSE"]
  D --> Q["docs/"]
  X["社区协作"] --> K["CODE_OF_CONDUCT.md"]
  X --> Y["CONTRIBUTING.md"]
  Z["Git 工作树"] --> I[".gitignore"]
```

**源码视图**：实线是直接包含，虚线是注册、调用或读字段。特别注意，编译器不会通过 `#include` 发现 Java 字段改名。

```mermaid
flowchart TD
  A["OnLoad.cpp"] --> B["fbjni.h"]
  A --> R["NativeRunnable.h"]
  F["fbjni.cpp"] --> B
  F --> U["detail/utf8.h"]
  B --> C["detail/CoreClasses.h"]
  B --> D["detail/Environment.h"]
  B --> E["detail/Exceptions.h"]
  B --> H["detail/Hybrid.h"]
  B --> M["detail/Meta.h"]
  B --> N["detail/Registration.h"]
  B --> P["detail/References.h"]
  B --> I["detail/Iterator.h"]
  A -.注册.-> HC["Hybrid.cpp"]
  HC -.删除入口.-> J["HybridData.java"]
  H -.解析持有者.-> J
  R -.run.-> JR["NativeRunnable.java"]
  EC["Environment.cpp"] -.回调.-> JS["ThreadScopeSupport.java"]
  IC["Iterator-inl.h"] -.读键值.-> JM["MapIteratorHelper.java"]
  EX["Exceptions.cpp"] --> C
  EX --> MC["MetaConvert.h"]
  EX --> LY["lyra/lyra.h（条件包含）"]
  CH["ReadableByteChannel.cpp"] --> CHH["ReadableByteChannel.h"]
```

## 4. 类级关系与所有权

图中 `<|--` 表示继承，`*--` 表示持有，虚线表示使用。省略模板参数；`JavaClass` 的实际基类由模板的 Base 决定。图中 Java 和 C++ 同名类型按语言区分。

```mermaid
classDiagram
  class JObject
  class JavaClass
  JObject <|-- JavaClass : 默认基类
  JavaClass <|-- JClass
  JavaClass <|-- JString
  JavaClass <|-- JThrowable
  JClass ..> JMethod : 查找
  JClass ..> JField : 查找
  JMethodBase <|-- JMethod
  JMethodBase <|-- JStaticMethod
  JMethodBase <|-- JNonvirtualMethod
  JMethod ..> JniArgs
  JniArgs ..> Convert
  base_owned_ref <|-- basic_strong_ref
  base_owned_ref <|-- weak_ref
  basic_strong_ref ..> LocalReferenceAllocator
  basic_strong_ref ..> GlobalReferenceAllocator
  weak_ref ..> WeakGlobalReferenceAllocator
  alias_ref *-- ReprStorage
  base_owned_ref *-- ReprStorage
  JniException ..> JThrowable : 全局强引用
  JniEnvCacher *-- TLData
  ThreadScope *-- TLData
```

```mermaid
classDiagram
  HybridClass <|-- JNativeRunnable
  MethodWrapper ..> JavaPart : cthis
  HybridClass ..> JavaPart
  JNativeRunnable ..> NativeRunnable : 注册 run
  NativeRunnable *-- HybridData : mHybridData
  HybridData <|-- HybridClassBase
  HybridData *-- HybridDataDestructor : mDestructor
  DestructorThreadDestructor <|-- HybridDataDestructor
  PhantomReference <|-- DestructorThreadDestructor
  DestructorThread ..> DestructorThreadDestructor : 出队
  HybridDataDestructor ..> BaseHybridClass : deleteNative
  CppException <|-- CppSystemErrorException
  CppException <|-- UnknownCppException
```

第二图中的 `HybridDataDestructor` 和 `DestructorThreadDestructor` 分别是 Java 嵌套类 `HybridData.Destructor` 和 `DestructorThread.Destructor`。`NativeRunnable` 采用组合式持有；`HybridClassBase` 提供另一条继承式路径，并非前者的必经层。

## 5. 运行机制与评审问题

### 5.1 加载、签名和反向调用

1. [OnLoad.cpp](../../cxx/fbjni/OnLoad.cpp) 调用 [initialize](../../cxx/fbjni/fbjni.cpp)。先初始化环境，再依次配置混合析构、原生 Runnable、线程回调和异常开关。初始化回调抛错时翻译异常，返回版本号 `JNI_VERSION_1_6`；版本号本身不是成功证明。
2. [Registration.h](../../cxx/fbjni/detail/Registration.h) 与 [Registration-inl.h](../../cxx/fbjni/detail/Registration-inl.h) 将名称、描述符和入口绑定起来。原始 JNI、自动转换的自由函数、混合成员函数走不同包装器。后两者共享转换与异常边界。
3. 以 [NativeRunnable.java](../../java/com/facebook/jni/NativeRunnable.java) 为例：`run` 没有显式参数且返回 void，描述符是 `()V`。JNI 隐式传入的环境和接收者不写入此签名。`MethodWrapper` 经 `cthis()` 取得实例，最终执行 [runnable_](../../cxx/fbjni/NativeRunnable.h#L48)。
4. 相反方向，[ReadableByteChannel.cpp](../../cxx/fbjni/ReadableByteChannel.cpp) 查找并缓存 `read`，把 `JByteBuffer` 传给 Java，返回 `jint`。对应 `(Ljava/nio/ByteBuffer;)I`。推导可以减少字符串拼写错误，但 JVM 仍须找到同名、同签名且调用方式正确的成员。

### 5.2 引用、线程与释放

|场景|选择|不可忽略的约束|
|---|---|---|
|仅在当前调用读取参数|`alias_ref`|借用不保活，不应存到异步任务中|
|在当前线程临时创建对象|`local_ref` / `JniLocalScope`|跨线程不可直接复用局部句柄；大循环应控制帧内引用数量|
|跨调用保存对象|`global_ref`|延长 Java 对象寿命，也可能延长其关联资源的寿命；明确何时释放|
|不阻止回收|`weak_ref`|先提升到强引用，再判空和使用；区别于 Java `WeakReference` 的对象包装|
|从 C++ 工作线程回调|`ThreadScope`，必要时 `WithClassLoader`|`JavaVM` 是共享入口，`JNIEnv` 属于线程；已附着不保证能解析应用类|

[Environment.cpp](../../cxx/fbjni/detail/Environment.cpp) 中的 `g_vm` 是文件作用域状态。`JniEnvCacher` 缓存传入环境，`ThreadScope` 负责必要时附着，两者分别用 `thisCached_` 与 `thisAttached_` 判断清理责任。嵌套作用域不应撤销外层提供的环境。[ThreadScopeSupport.java](../../java/com/facebook/jni/ThreadScopeSupport.java) 为需要应用类加载上下文的回调增加 Java 栈帧。

```mermaid
sequenceDiagram
  participant A as Java 持有者
  participant H as HybridData
  participant D as HybridData.Destructor
  participant Q as DestructorThread
  participant C as C++ 实例
  A->>H: 构造或绑定
  H->>D: 关联 mNativePointer
  alt 显式释放
    A->>H: synchronized resetNative()
    H->>D: destruct()
  else 虚引用入队
    Q->>D: destruct()
  end
  opt 指针非零
    D->>C: deleteNative(pointer)
    D->>D: mNativePointer = 0
  end
```

[Hybrid.h](../../cxx/fbjni/detail/Hybrid.h) 区分组合字段与继承路径。[Hybrid.cpp](../../cxx/fbjni/detail/Hybrid.cpp) 从 Java 取得指针，空指针转为 `NullPointerException`。显式释放发生在调用线程；后台路径的时间由回收过程决定。`volatile` 提供可见性，**不保证**“检查有效 → 执行原生方法”这段时间没有其他线程释放对象。应在业务侧协调进行中的调用与关闭。清理节点也不能强引用其被观察对象。

### 5.3 异常与诊断

[Exceptions.cpp](../../cxx/fbjni/detail/Exceptions.cpp) 将待决 Java 异常提取、清除并包装为 `JniException`，使 C++ 可以正常展开作用域。反向在注册入口捕获异常，设置 Java 异常；ABI 要求的默认返回值不是业务成功结果。启用 `exception_ptr` 路径时，典型映射如下：

|C++ 侧|Java 侧|
|---|---|
|`JniException`|恢复所携带的 Throwable|
|`ios_base::failure` / `invalid_argument`|`IOException` / `IllegalArgumentException`|
|`bad_alloc` / `out_of_range`|`OutOfMemoryError` / `ArrayIndexOutOfBoundsException`|
|`system_error` / `runtime_error`|`CppSystemErrorException`（含错误码）/ `RuntimeException`|
|其他 `std::exception` / 未识别抛出值|`CppException` / `UnknownCppException`|

[FbjniExceptionConfig.java](../../java/com/facebook/jni/FbjniExceptionConfig.java) 控制 `gFixReleaseThrowableLeak`，源码初始为 false。[releaseThrowable](../../cxx/fbjni/detail/Exceptions.cpp#L445) 的开启分支先创建局部引用再重置强引用；关闭分支使用 `releaseAlias()`。评审时应分别观察两个分支的引用生命周期。Lyra 提供栈信息，但 [lyra_breakpad.cpp](../../cxx/lyra/lyra_breakpad.cpp) 默认只返回占位值，不能据文件名断言已集成 Breakpad。

### 5.4 数据转换的边界

- **字符串**：[fbjni.cpp](../../cxx/fbjni/fbjni.cpp) 区分零结尾和显式长度。包含内嵌零的输入要传长度或 `std::string`；补充平面字符在 UTF-8 与 Modified UTF-8 间需要转换。`JString::size()` 按 UTF-16 码元计数，并非字节或可见字符数。
- **数组**：[CoreClasses-inl.h](../../cxx/fbjni/detail/CoreClasses-inl.h) 允许普通、临界区和区域访问。先确定读写范围、是否需要写回，再选策略；不能把所有元素指针都当成无副本内存。
- **集合**：[Iterator-inl.h](../../cxx/fbjni/detail/Iterator-inl.h) 借助 Java 辅助类缓存元素或键值。判断是否结束应看推进结果，不能用值为 null 推断结束。
- **直接缓冲区**：[ByteBuffer.cpp](../../cxx/fbjni/ByteBuffer.cpp) 区分包装外部地址与 JVM 分配。前者需由调用者保证底层内存在 Java 使用期间有效；缓冲区对象可达不是外部内存仍有效的证明。

## 6. 按真实目录展开的模块表

按 Git 路径聚合，父目录数字不重复包含单列子目录。上游指发起构建、调用或提供输入者，下游指实际依赖或消费结果者。逐项文件与对应引用见 [附录 A](files.md)。

|目录（直接文件数）|实施职责|主要依赖|上游 → 本层 → 下游|
|---|---|---|---|
|根（12）|构建约定、项目映射、版本和治理|Gradle、CMake、JDK|开发者/CI → 根脚本 → 两个项目与共享库|
|[.github](../../.github)（2）|规范问题与变更材料|协作模板|提交者 → 描述与复现 → 维护者|
|[workflows](../../.github/workflows)（2）|验证和发布|Actions、Gradle|推送/PR → 构建、包名检查和主机测试；发布事件/手动 → Maven Central|
|[cxx/fbjni](../../cxx/fbjni)（15）|聚合 API、加载、平台和 NIO 包装|detail、JNI、Java 桥|接入方 → 包装器 → JVM 或业务回调|
|[detail](../../cxx/fbjni/detail)（31）|签名、注册、转换、作用域及生命周期|JNI、标准库、条件性 Lyra|公共接口 → 模板与运行时 → JVM|
|[cxx/lyra](../../cxx/lyra)（6）|栈展开、符号与异常轨迹|平台 ABI、动态符号、日志|异常路径 → 地址解析 → Java 栈/日志|
|[docs](..)（6）|接入、原理、维护与示例生成|Python 标准库、双端示例|章节表与 DocTests → 生成脚本 → 速查表|
|[fbjni-android](../../fbjni-android)（1）|Android 打包|AGP、NDK、CMake|Gradle → Java 和原生目标 → AAR/Prefab|
|[fbjni-java-only](../../fbjni-java-only)（1）|Java 编译与主机联调|Java Library、测试库|Gradle → Java 源集 → JAR / 测试报告|
|[gradle/wrapper](../../gradle/wrapper)（2）|固定构建启动环境|JVM、Gradle 发行包|启动脚本 → Wrapper → Gradle|
|[java/com/facebook/jni](../../java/com/facebook/jni)（11）|资源回收、异常、回调和游标|NativeLoader、Java 引用队列|Java 调用方或 C++ 包装 → 桥类 → 对端|
|[annotations](../../java/com/facebook/jni/annotations)（2）|标注按名访问目标|Java 注解 API|桥类 → 保留标记 → 代码压缩配置|
|[scripts](../../scripts)（1）|串联主机验证|SDK 内 CMake、make、clang++|CI → 构建、CTest → Gradle 测试|
|[test](../../test)（9）|Java 行为验证和清单|JUnit、AssertJ、Mockito|测试任务 → NativeLoader → 测试库|
|[test/jni](../../test/jni)（15）|注册夹具、原生断言、编码测试|fbjni、GTest、Threads|Java/CTest → 原生用例 → 生产接口|
|[inter_dso_exception_test_1](../../test/jni/inter_dso_exception_test_1)（2）|抛出 JniException|fbjni|第二库 → 第一库 → 异常传播|
|[inter_dso_exception_test_2](../../test/jni/inter_dso_exception_test_2)（2）|转发或在库内捕获|第一库、fbjni|核心测试 → 第二库 → 第一库|

## 7. 分析路线图与验证清单

|顺序|从哪个文件开始|读完应能回答|对照证据|
|---|---|---|---|
|1 边界|[README](../../README.md) → [settings](../../settings.gradle) → 根 CMake|为什么两个 Gradle 项目没有直接依赖关系？|两个 sourceSets 指向同一份 Java|
|2 注册|[生产入口](../../cxx/fbjni/OnLoad.cpp) → [测试入口](../../test/jni/fbjni_onload.cpp)|内置方法和测试方法由谁注册？|[BaseFBJniTests](../../test/BaseFBJniTests.java) 的加载顺序|
|3 调用|[Meta](../../cxx/fbjni/detail/Meta.h) → [转换](../../cxx/fbjni/detail/MetaConvert.h) → 注册包装|描述符如何形成、异常在哪里拦截？|[doc_tests](../../test/jni/doc_tests.cpp)、[FBJniTests](../../test/FBJniTests.java)|
|4 状态|[References](../../cxx/fbjni/detail/References.h) → [Environment](../../cxx/fbjni/detail/Environment.cpp)|谁删除引用，谁分离线程？|[fbjni_tests](../../test/jni/fbjni_tests.cpp)|
|5 寿命|[HybridData](../../java/com/facebook/jni/HybridData.java) → [DestructorThread](../../java/com/facebook/jni/DestructorThread.java) → Hybrid.cpp|谁持有指针，谁最终 delete？|[HybridTests](../../test/HybridTests.java)、[hybrid_tests](../../test/jni/hybrid_tests.cpp)|
|6 数据与失败|[utf8](../../cxx/fbjni/detail/utf8.cpp) → 数组、迭代、NIO → Exceptions|长度单位、空值、写回和错误类别是什么？|[测试目录](../../test) 的对应套件和跨库夹具|
|7 交付|[android.yml](../../.github/workflows/android.yml) → [主机脚本](../../scripts/run-host-tests.sh) → [release.yml](../../.github/workflows/release.yml)|构建、测试与发布分别证明什么？|AAR 包名、CTest 结果、JUnit 报告分别核实|

**复现入口**（源自 CI，以下不是本次执行结果）：在准备好 JDK 17、Android SDK/NDK、CMake 3.22.1、clang++、make 及相应环境变量的 Linux 主机上，从仓库根运行：

```sh
./gradlew assembleDebug
./gradlew :fbjni-sample:installDebug
adb shell am start -n com.facebook.fbjni.sample/.MainActivity
./gradlew :fbjni:connectedDebugAndroidTest
unzip -p fbjni-android/build/outputs/aar/fbjni-debug.aar prefab/prefab.json | grep -Fq '"name": "fbjni"'
scripts/run-host-tests.sh
```

检查点：`:fbjni-sample` 是可启动的示例应用，启动后自动运行 fbjni 原生库加载、JNI 注册调用和 `HybridData` 检查，也可点击按钮重跑；`adb` 命令默认针对当前选定的设备。`:fbjni:connectedDebugAndroidTest` 需要已连接的 Android 设备或模拟器，运行 instrumentation 测试。Prefab 命令只检查元数据名称；主机测试脚本先 `make test`，再配置原生库搜索路径执行 `:fbjni-java-only:test`。`modified_utf8_test`、`utf16toUTF8_test` 是两个 CTest 可执行目标，并非只有两个断言。[simple_fixed_string_tests.cpp](../../test/jni/simple_fixed_string_tests.cpp) 存在但未列入当前测试 CMake。`no_rtti` 使用公共编译选项，不能据名称宣称验证过 `-fno-rtti`。CI 工作流目前没有执行 Android 真机测试或性能基准。

## 8. 直接依赖、开源项目与工具链接

版本来自 [根插件](../../build.gradle)、[Wrapper](../../gradle/wrapper/gradle-wrapper.properties)、[Android](../../fbjni-android/build.gradle)、[Java-only](../../fbjni-java-only/build.gradle) 与 [GTest 下载模板](../../googletest-CMakeLists.txt.in)。仅列显式声明、源码直接使用的平台设施和流水线工具；不把未解析的传递依赖当作锁定版本。

|库或工具（官网 / 源码）|版本或选择方式|用途与作用域|
|---|---|---|
|[NativeLoader / SoLoader](https://github.com/facebook/SoLoader)|`com.facebook.soloader:nativeloader:0.10.5`|两项目 implementation，加载原生库|
|[JSR-305](https://central.sonatype.com/artifact/com.google.code.findbugs/jsr305/3.0.2)|`com.google.code.findbugs:jsr305:3.0.2`|Nullable 等；Android compileOnly/testCompileOnly，Java-only implementation|
|[Infer Annotation](https://github.com/facebook/infer)|`com.facebook.infer.annotation:infer-annotation:0.18.0`|Nullsafe 等，作用域同上|
|[JUnit 4](https://github.com/junit-team/junit4)|`junit:junit:4.13.2`|Java-only 测试运行与规则|
|[AssertJ](https://github.com/assertj/assertj)|`org.assertj:assertj-core:2.9.0`|Java-only 测试断言|
|[Mockito](https://github.com/mockito/mockito)|`org.mockito:mockito-core:2.28.2`|Java-only 回调模拟与验证|
|[GoogleTest](https://github.com/google/googletest)|主机系统库优先，否则下载 `main`|原生编码测试；回退来源不是固定提交|
|[JNI 规范](https://docs.oracle.com/en/java/javase/17/docs/specs/jni/index.html) / [OpenJDK](https://openjdk.org/) / [Zulu](https://www.azul.com/downloads/)|CI Zulu 17，原生初始化返回 JNI 1.6|Java 编译、主机头文件和运行环境；JNI 版本不是 JDK 版本|
|[Android SDK](https://developer.android.com/tools) / [NDK](https://developer.android.com/ndk)|compile/target 36，min 21；NDK 28.2.13676358|Android 平台与原生工具链|
|[libandroid、liblog](https://developer.android.com/ndk/guides/stable_apis) / [libc++](https://libcxx.llvm.org/)|随 NDK，`c++_shared`|Android 显式链接及共享 C++ 运行时|
|[POSIX Threads](https://pubs.opengroup.org/onlinepubs/9699919799/basedefs/pthread.h.html) / [动态符号](https://man7.org/linux/man-pages/man3/dladdr.3.html) / [Unwind](https://www.nongnu.org/libunwind/) / [C++ ABI](https://itanium-cxx-abi.github.io/cxx-abi/abi.html)|平台提供，按条件编译|线程、符号与栈展开接口；不指定主机的具体实现|
|[CMake](https://cmake.org/) / [GNU Make](https://www.gnu.org/software/make/) / [Clang](https://clang.llvm.org/)|根脚本最低 3.6.0；Android 与主机脚本指定 CMake 3.22.1|原生构建、CTest、C++20|
|[Gradle](https://gradle.org/) / [Java Library](https://docs.gradle.org/current/userguide/java_library_plugin.html) / [Maven Publish](https://docs.gradle.org/current/userguide/publishing_maven.html)|Wrapper 9.4.1，后两项内置|任务、Java 库和 Maven 发布|
|[Android Gradle Plugin](https://developer.android.com/build/releases/gradle-plugin) / [Prefab](https://google.github.io/prefab/)|`com.android.library` 9.2.1；Prefab 由 Android 构建启用|打包 AAR、头文件和原生接口|
|[Vanniktech Maven Publish](https://github.com/vanniktech/gradle-maven-publish-plugin)|0.32.0|发布到 [Maven Central](https://central.sonatype.com/)|
|[checkout](https://github.com/actions/checkout) / [setup-java](https://github.com/actions/setup-java) / [gradle-build-action](https://github.com/gradle/gradle-build-action)|v3 / v3 / v2|CI 与发布工作流，不进运行产物|
|[Python](https://www.python.org/)|Python 3 标准库|[生成脚本](../build_quickref.py) 按章节表合并 Java/C++ 示例；不依赖第三方 Python 包|
|[Lyra](../../cxx/lyra)|仓内源码，与基线一致|直接编入生产库；[Breakpad](https://github.com/google/breakpad) 仅作接口背景，不是声明依赖|

## 9. 评审结论

优先审查**名称能否解析、引用归谁、线程由谁附着、失败能否回到原调用者**。建议把新绑定的正向调用、Java 抛错、原生抛错、重复释放及跨线程关闭纳入接入验收。若要作性能决策，针对真实载荷分别量化跨界次数、字符转换和复制成本，不能从封装层数直接推断快慢。
