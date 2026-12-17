# 附录 B · 类、结构体与字段对照

[总览](index.md) · [模块与关系图](review.md) · [文件职责与依赖](files.md)

按源文件定位具名定义。模板特化按同名族解释，保留不同定义行；不把前置声明、别名、匿名类、每种编译器实例化算成独立类。行号链接指向基线。字段表聚焦类内数据成员（含测试夹具），描述符单列；函数局部缓存、形参及宏展开的重复项不计。箭头表示数据或控制流，不表示继承。

## 1. 逐类索引


### [cxx/fbjni/Application.h](../../cxx/fbjni/Application.h)

|类型|定义行|职责|
|---|---:|---|
|`AApplication`|[24](../../cxx/fbjni/Application.h#L24)|标识 Android Application|

### [cxx/fbjni/ByteBuffer.h](../../cxx/fbjni/ByteBuffer.h)

|类型|定义行|职责|
|---|---:|---|
|`JBuffer`|[24](../../cxx/fbjni/ByteBuffer.h#L24)|缓冲区位置、直接地址与容量|
|`JByteOrder`|[34](../../cxx/fbjni/ByteBuffer.h#L34)|查询大端、小端和本机序|
|`JByteBuffer`|[45](../../cxx/fbjni/ByteBuffer.h#L45)|包装外部字节或申请直接缓冲区|

### [cxx/fbjni/ClassLoader.h](../../cxx/fbjni/ClassLoader.h)

|类型|定义行|职责|
|---|---:|---|
|`JClassLoader`|[24](../../cxx/fbjni/ClassLoader.h#L24)|包装 Java 类加载器|

### [cxx/fbjni/Context.h](../../cxx/fbjni/Context.h)

|类型|定义行|职责|
|---|---:|---|
|`AContext`|[26](../../cxx/fbjni/Context.h#L26)|读取包名、缓存目录和应用|

### [cxx/fbjni/File.h](../../cxx/fbjni/File.h)

|类型|定义行|职责|
|---|---:|---|
|`JFile`|[24](../../cxx/fbjni/File.h#L24)|映射 Java 文件路径|

### [cxx/fbjni/IBinder.h](../../cxx/fbjni/IBinder.h)

|类型|定义行|职责|
|---|---:|---|
|`IBinder`|[26](../../cxx/fbjni/IBinder.h#L26)|声明 Binder 接口类型|

### [cxx/fbjni/JThread.h](../../cxx/fbjni/JThread.h)

|类型|定义行|职责|
|---|---:|---|
|`JThread`|[25](../../cxx/fbjni/JThread.h#L25)|包装 Java 线程|

### [cxx/fbjni/NativeRunnable.h](../../cxx/fbjni/NativeRunnable.h)

|类型|定义行|职责|
|---|---:|---|
|`JRunnable`|[26](../../cxx/fbjni/NativeRunnable.h#L26)|映射 Java Runnable 接口，约束回调类型|
|`JNativeRunnable`|[30](../../cxx/fbjni/NativeRunnable.h#L30)|保存 C++ 可调用对象并注册 run|

### [cxx/fbjni/Parcel.h](../../cxx/fbjni/Parcel.h)

|类型|定义行|职责|
|---|---:|---|
|`AParcel`|[24](../../cxx/fbjni/Parcel.h#L24)|获取和回收 Parcel|

### [cxx/fbjni/ReadableByteChannel.h](../../cxx/fbjni/ReadableByteChannel.h)

|类型|定义行|职责|
|---|---:|---|
|`JReadableByteChannel`|[25](../../cxx/fbjni/ReadableByteChannel.h#L25)|声明通道到字节缓冲区接口|

### [cxx/fbjni/detail/Boxed.h](../../cxx/fbjni/detail/Boxed.h)

|类型|定义行|职责|
|---|---:|---|
|`JPrimitive`|[26](../../cxx/fbjni/detail/Boxed.h#L26)|复用 valueOf 等装箱逻辑|
|`JVoid`|[75](../../cxx/fbjni/detail/Boxed.h#L75)|映射 java.lang.Void|

### [cxx/fbjni/detail/CoreClasses-inl.h](../../cxx/fbjni/detail/CoreClasses-inl.h)

|类型|定义行|职责|
|---|---:|---|
|`MonitorLock`|[80](../../cxx/fbjni/detail/CoreClasses-inl.h#L80)|成对进入和退出 Java 对象监视器|
|`Convert`|[338](../../cxx/fbjni/detail/CoreClasses-inl.h#L338)|转换 Java 和 C++ 的参数与返回值表示|
|`Convert`|[353](../../cxx/fbjni/detail/CoreClasses-inl.h#L353)|转换 Java 和 C++ 的参数与返回值表示|
|`basic_strong_ref`|[388](../../cxx/fbjni/detail/CoreClasses-inl.h#L388)|按分配策略持有强引用，字符特化另管理视图|
|`PinnedArrayAlloc`|[660](../../cxx/fbjni/detail/CoreClasses-inl.h#L660)|配对普通元素获取与释放|
|`PinnedCriticalAlloc`|[687](../../cxx/fbjni/detail/CoreClasses-inl.h#L687)|配对临界区获取与释放|
|`PinnedRegionAlloc`|[718](../../cxx/fbjni/detail/CoreClasses-inl.h#L718)|按区域复制并按模式写回|

### [cxx/fbjni/detail/CoreClasses.h](../../cxx/fbjni/detail/CoreClasses.h)

|类型|定义行|职责|
|---|---:|---|
|`JObject`|[116](../../cxx/fbjni/detail/CoreClasses.h#L116)|定义 Java 对象操作的根接口|
|`JTypeFor`|[172](../../cxx/fbjni/detail/CoreClasses.h#L172)|选择现有 JNI 指针类型或生成派生类型|
|`JTypeFor`|[183](../../cxx/fbjni/detail/CoreClasses.h#L183)|选择现有 JNI 指针类型或生成派生类型|
|`_javaobject`|[185](../../cxx/fbjni/detail/CoreClasses.h#L185)|为包装类合成可区分的 JNI 对象类型|
|`JavaClass`|[210](../../cxx/fbjni/detail/CoreClasses.h#L210)|用派生类和描述符查类、构造与注册|
|`JClass`|[239](../../cxx/fbjni/detail/CoreClasses.h#L239)|查找构造器、方法与字段|
|`JStringChars`|[369](../../cxx/fbjni/detail/CoreClasses.h#L369)|提供 UTF-16 字符区间及其长度|
|`JString`|[390](../../cxx/fbjni/detail/CoreClasses.h#L390)|字符串的长度、区间及编码转换|
|`ElementProxy`|[436](../../cxx/fbjni/detail/CoreClasses.h#L436)|代理数组下标读写|
|`JArray`|[462](../../cxx/fbjni/detail/CoreClasses.h#L462)|公共数组长度与类型接口|
|`JTypeArray`|[474](../../cxx/fbjni/detail/CoreClasses.h#L474)|对象数组底层包装|
|`JArrayClass`|[482](../../cxx/fbjni/detail/CoreClasses.h#L482)|以元素类型约束对象数组|
|`JPrimitiveArray`|[559](../../cxx/fbjni/detail/CoreClasses.h#L559)|按 JNI 数组种类分派区域和元素操作|
|`PinnedPrimitiveArray`|[636](../../cxx/fbjni/detail/CoreClasses.h#L636)|管理访问窗口与释放模式|
|`JStackTraceElement`|[681](../../cxx/fbjni/detail/CoreClasses.h#L681)|构造 Java 调用栈条目|
|`JThrowable`|[697](../../cxx/fbjni/detail/CoreClasses.h#L697)|访问异常、原因和栈|
|`RefReprType`|[714](../../cxx/fbjni/detail/CoreClasses.h#L714)|从原始类型选择包装表示|

### [cxx/fbjni/detail/Environment.cpp](../../cxx/fbjni/detail/Environment.cpp)

|类型|定义行|职责|
|---|---:|---|
|`EnvironmentInitializer`|[40](../../cxx/fbjni/detail/Environment.cpp#L40)|初始化环境辅助状态|
|`AttachTraits`|[66](../../cxx/fbjni/detail/Environment.cpp#L66)|适配不同 JavaVM 的附着函数签名|
|`AttachTraits`|[71](../../cxx/fbjni/detail/Environment.cpp#L71)|适配不同 JavaVM 的附着函数签名|
|`JThreadScopeSupport`|[344](../../cxx/fbjni/detail/Environment.cpp#L344)|转到 Java 栈帧后回调 C++ 函数|

### [cxx/fbjni/detail/Environment.h](../../cxx/fbjni/detail/Environment.h)

|类型|定义行|职责|
|---|---:|---|
|`Environment`|[26](../../cxx/fbjni/detail/Environment.h#L26)|管理 JavaVM 入口并查询当前线程环境|
|`TLData`|[59](../../cxx/fbjni/detail/Environment.h#L59)|保存线程局部环境与附着标志|
|`JniEnvCacher`|[74](../../cxx/fbjni/detail/Environment.h#L74)|在 JNI 入口借用并在退出时恢复线程环境|
|`ThreadScope`|[123](../../cxx/fbjni/detail/Environment.h#L123)|仅为需要的线程附着并配对分离|

### [cxx/fbjni/detail/Exceptions.cpp](../../cxx/fbjni/detail/Exceptions.cpp)

|类型|定义行|职责|
|---|---:|---|
|`JRuntimeException`|[47](../../cxx/fbjni/detail/Exceptions.cpp#L47)|将运行时错误映射为 RuntimeException|
|`JIllegalArgumentException`|[60](../../cxx/fbjni/detail/Exceptions.cpp#L60)|将无效参数映射为 IllegalArgumentException|
|`JIOException`|[71](../../cxx/fbjni/detail/Exceptions.cpp#L71)|将输入输出失败映射为 IOException|
|`JOutOfMemoryError`|[80](../../cxx/fbjni/detail/Exceptions.cpp#L80)|将分配失败映射为 OutOfMemoryError|
|`JArrayIndexOutOfBoundsException`|[89](../../cxx/fbjni/detail/Exceptions.cpp#L89)|将越界错误映射为 ArrayIndexOutOfBoundsException|
|`JUnknownCppException`|[100](../../cxx/fbjni/detail/Exceptions.cpp#L100)|包装无法识别的 C++ 异常|
|`JCppSystemErrorException`|[115](../../cxx/fbjni/detail/Exceptions.cpp#L115)|传递系统异常消息及错误码|
|`EnvClear`|[472](../../cxx/fbjni/detail/Exceptions.cpp#L472)|退出消息格式化作用域时处理待决异常|

### [cxx/fbjni/detail/Exceptions.h](../../cxx/fbjni/detail/Exceptions.h)

|类型|定义行|职责|
|---|---:|---|
|`JCppException`|[52](../../cxx/fbjni/detail/Exceptions.h#L52)|将其他标准异常映射为 CppException|
|`JniException`|[77](../../cxx/fbjni/detail/Exceptions.h#L77)|用 C++ 异常携带 Java Throwable|

### [cxx/fbjni/detail/Hybrid.h](../../cxx/fbjni/detail/Hybrid.h)

|类型|定义行|职责|
|---|---:|---|
|`BaseHybridClass`|[31](../../cxx/fbjni/detail/Hybrid.h#L31)|混合实例共用多态析构基类|
|`HybridData`|[36](../../cxx/fbjni/detail/Hybrid.h#L36)|调用 Java 构造器并解析原生指针|
|`HybridDestructor`|[46](../../cxx/fbjni/detail/Hybrid.h#L46)|访问 Java 析构节点中的原生指针|
|`HybridClassBase`|[99](../../cxx/fbjni/detail/Hybrid.h#L99)|映射 Java 继承式基类|
|`HybridTraits`|[108](../../cxx/fbjni/detail/Hybrid.h#L108)|在普通 Java 基类与混合基类间选择继承路径|
|`HybridTraits`|[118](../../cxx/fbjni/detail/Hybrid.h#L118)|在普通 Java 基类与混合基类间选择继承路径|
|`HybridTraits`|[124](../../cxx/fbjni/detail/Hybrid.h#L124)|在普通 Java 基类与混合基类间选择继承路径|
|`HybridTraits`|[133](../../cxx/fbjni/detail/Hybrid.h#L133)|在普通 Java 基类与混合基类间选择继承路径|
|`Convert`|[142](../../cxx/fbjni/detail/Hybrid.h#L142)|转换 Java 和 C++ 的参数与返回值表示|
|`RefReprType`|[158](../../cxx/fbjni/detail/Hybrid.h#L158)|从原始类型选择包装表示|
|`HybridClass`|[172](../../cxx/fbjni/detail/Hybrid.h#L172)|定义双端实例构造、关联和成员注册|
|`JavaPart`|[174](../../cxx/fbjni/detail/Hybrid.h#L174)|表示混合类可传给 JNI 的 Java 一侧|

### [cxx/fbjni/detail/Iterator-inl.h](../../cxx/fbjni/detail/Iterator-inl.h)

|类型|定义行|职责|
|---|---:|---|
|`IteratorHelper`|[25](../../cxx/fbjni/detail/Iterator-inl.h#L25)|驱动同名 Java 辅助类并读取缓存|
|`MapIteratorHelper`|[54](../../cxx/fbjni/detail/Iterator-inl.h#L54)|驱动同名 Java 辅助类并读取缓存|
|`Iterator`|[85](../../cxx/fbjni/detail/Iterator-inl.h#L85)|维护当前位置、辅助对象和条目|
|`JIterator<E>::Iterator`|[144](../../cxx/fbjni/detail/Iterator-inl.h#L144)|推进集合游标并读取 Java 辅助字段|
|`JIterable<E>::Iterator`|[166](../../cxx/fbjni/detail/Iterator-inl.h#L166)|推进集合游标并读取 Java 辅助字段|
|`JMap<K, V>::Iterator`|[203](../../cxx/fbjni/detail/Iterator-inl.h#L203)|推进集合游标并读取 Java 辅助字段|

### [cxx/fbjni/detail/Iterator.h](../../cxx/fbjni/detail/Iterator.h)

|类型|定义行|职责|
|---|---:|---|
|`JIterator`|[36](../../cxx/fbjni/detail/Iterator.h#L36)|对接已有的 Java 迭代器|
|`JIterable`|[79](../../cxx/fbjni/detail/Iterator.h#L79)|从可遍历对象取得迭代入口|
|`JCollection`|[93](../../cxx/fbjni/detail/Iterator.h#L93)|共用集合操作|
|`JList`|[109](../../cxx/fbjni/detail/Iterator.h#L109)|映射 Java 列表接口|
|`JSet`|[114](../../cxx/fbjni/detail/Iterator.h#L114)|映射 Java 集合去重接口|
|`JMap`|[130](../../cxx/fbjni/detail/Iterator.h#L130)|映射 Java 键值对接口|
|`JArrayList`|[165](../../cxx/fbjni/detail/Iterator.h#L165)|构造具体的 Java 动态数组列表|
|`JHashSet`|[173](../../cxx/fbjni/detail/Iterator.h#L173)|构造具体的 Java 哈希集合|
|`JHashMap`|[181](../../cxx/fbjni/detail/Iterator.h#L181)|构造具体的 Java 哈希映射|

### [cxx/fbjni/detail/JWeakReference.h](../../cxx/fbjni/detail/JWeakReference.h)

|类型|定义行|职责|
|---|---:|---|
|`JWeakReference`|[31](../../cxx/fbjni/detail/JWeakReference.h#L31)|包装 Java 弱引用对象|

### [cxx/fbjni/detail/Meta-inl.h](../../cxx/fbjni/detail/Meta-inl.h)

|类型|定义行|职责|
|---|---:|---|
|`ArgsArraySetter`|[52](../../cxx/fbjni/detail/Meta-inl.h#L52)|递归填入调用参数|
|`ArgsArraySetter`|[63](../../cxx/fbjni/detail/Meta-inl.h#L63)|递归填入调用参数|
|`JMethod`|[127](../../cxx/fbjni/detail/Meta-inl.h#L127)|实例方法虚分派|
|`JStaticMethod`|[219](../../cxx/fbjni/detail/Meta-inl.h#L219)|通过类调用静态方法|
|`JNonvirtualMethod`|[307](../../cxx/fbjni/detail/Meta-inl.h#L307)|指定类实现以绕过虚分派|
|`JMethod`|[351](../../cxx/fbjni/detail/Meta-inl.h#L351)|实例方法虚分派|
|`JStaticMethod`|[365](../../cxx/fbjni/detail/Meta-inl.h#L365)|通过类调用静态方法|
|`JNonvirtualMethod`|[379](../../cxx/fbjni/detail/Meta-inl.h#L379)|指定类实现以绕过虚分派|

### [cxx/fbjni/detail/Meta.h](../../cxx/fbjni/detail/Meta.h)

|类型|定义行|职责|
|---|---:|---|
|`JMethodBase`|[60](../../cxx/fbjni/detail/Meta.h#L60)|保存实例、静态或非虚调用使用的方法 ID|
|`JMethod`|[88](../../cxx/fbjni/detail/Meta.h#L88)|实例方法虚分派|
|`JConstructor`|[126](../../cxx/fbjni/detail/Meta.h#L126)|包装构造器方法 ID|
|`JStaticMethod`|[146](../../cxx/fbjni/detail/Meta.h#L146)|通过类调用静态方法|
|`JNonvirtualMethod`|[193](../../cxx/fbjni/detail/Meta.h#L193)|指定类实现以绕过虚分派|
|`JField`|[237](../../cxx/fbjni/detail/Meta.h#L237)|读写实例字段|
|`JStaticField`|[270](../../cxx/fbjni/detail/Meta.h#L270)|读写类静态字段|
|`jtype_traits`|[302](../../cxx/fbjni/detail/Meta.h#L302)|计算类型描述符和基名|
|`jtype_traits`|[354](../../cxx/fbjni/detail/Meta.h#L354)|计算类型描述符和基名|
|`jtype_traits`|[372](../../cxx/fbjni/detail/Meta.h#L372)|计算类型描述符和基名|
|`jmethod_traits`|[400](../../cxx/fbjni/detail/Meta.h#L400)|合成参数及返回值描述符|
|`jmethod_traits`|[412](../../cxx/fbjni/detail/Meta.h#L412)|合成参数及返回值描述符|

### [cxx/fbjni/detail/MetaConvert.h](../../cxx/fbjni/detail/MetaConvert.h)

|类型|定义行|职责|
|---|---:|---|
|`Convert`|[54](../../cxx/fbjni/detail/MetaConvert.h#L54)|转换 Java 和 C++ 的参数与返回值表示|
|`Convert`|[69](../../cxx/fbjni/detail/MetaConvert.h#L69)|转换 Java 和 C++ 的参数与返回值表示|
|`Convert`|[75](../../cxx/fbjni/detail/MetaConvert.h#L75)|转换 Java 和 C++ 的参数与返回值表示|
|`Convert`|[91](../../cxx/fbjni/detail/MetaConvert.h#L91)|转换 Java 和 C++ 的参数与返回值表示|
|`Convert`|[111](../../cxx/fbjni/detail/MetaConvert.h#L111)|转换 Java 和 C++ 的参数与返回值表示|
|`Convert`|[126](../../cxx/fbjni/detail/MetaConvert.h#L126)|转换 Java 和 C++ 的参数与返回值表示|
|`Convert`|[139](../../cxx/fbjni/detail/MetaConvert.h#L139)|转换 Java 和 C++ 的参数与返回值表示|
|`JniArgs`|[194](../../cxx/fbjni/detail/MetaConvert.h#L194)|将转换后的参数按顺序排入 jvalue 数组|
|`jni_sig_from_cxx_t`|[216](../../cxx/fbjni/detail/MetaConvert.h#L216)|把 C++ 函数类型映射成 JNI 签名|
|`jmethod_traits_from_cxx`|[228](../../cxx/fbjni/detail/MetaConvert.h#L228)|根据 C++ 签名选择方法元数据|
|`jmethod_traits_from_cxx`|[232](../../cxx/fbjni/detail/MetaConvert.h#L232)|根据 C++ 签名选择方法元数据|

### [cxx/fbjni/detail/ReferenceAllocators-inl.h](../../cxx/fbjni/detail/ReferenceAllocators-inl.h)

|类型|定义行|职责|
|---|---:|---|
|`ReferenceStats`|[34](../../cxx/fbjni/detail/ReferenceAllocators-inl.h#L34)|调试模式记录三类引用的增删|

### [cxx/fbjni/detail/ReferenceAllocators.h](../../cxx/fbjni/detail/ReferenceAllocators.h)

|类型|定义行|职责|
|---|---:|---|
|`LocalReferenceAllocator`|[32](../../cxx/fbjni/detail/ReferenceAllocators.h#L32)|管理当前线程局部引用|
|`GlobalReferenceAllocator`|[40](../../cxx/fbjni/detail/ReferenceAllocators.h#L40)|管理跨调用强全局引用|
|`WeakGlobalReferenceAllocator`|[48](../../cxx/fbjni/detail/ReferenceAllocators.h#L48)|管理可被回收的弱全局句柄|

### [cxx/fbjni/detail/References-forward.h](../../cxx/fbjni/detail/References-forward.h)

|类型|定义行|职责|
|---|---:|---|
|`JObjectBase`|[25](../../cxx/fbjni/detail/References-forward.h#L25)|保存 JNI 对象的底层句柄|

### [cxx/fbjni/detail/References-inl.h](../../cxx/fbjni/detail/References-inl.h)

|类型|定义行|职责|
|---|---:|---|
|`ReprAccess`|[42](../../cxx/fbjni/detail/References-inl.h#L42)|统一取出引用内部表示|

### [cxx/fbjni/detail/References.h](../../cxx/fbjni/detail/References.h)

|类型|定义行|职责|
|---|---:|---|
|`HasJniRefRepr`|[156](../../cxx/fbjni/detail/References.h#L156)|判断类型是否提供 JNI 引用表示|
|`HasJniRefRepr`|[159](../../cxx/fbjni/detail/References.h#L159)|判断类型是否提供 JNI 引用表示|
|`RefReprType`|[168](../../cxx/fbjni/detail/References.h#L168)|从原始类型选择包装表示|
|`RefReprType`|[178](../../cxx/fbjni/detail/References.h#L178)|从原始类型选择包装表示|
|`JavaObjectType`|[189](../../cxx/fbjni/detail/References.h#L189)|选择包装类型对应的 JNI 对象类型|
|`JavaObjectType`|[200](../../cxx/fbjni/detail/References.h#L200)|选择包装类型对应的 JNI 对象类型|
|`PrimitiveOrJavaObjectType`|[211](../../cxx/fbjni/detail/References.h#L211)|根据类型保留基本值或选择 JNI 对象表示|
|`PrimitiveOrJavaObjectType`|[222](../../cxx/fbjni/detail/References.h#L222)|根据类型保留基本值或选择 JNI 对象表示|
|`PrimitiveOrJavaObjectType`|[235](../../cxx/fbjni/detail/References.h#L235)|根据类型保留基本值或选择 JNI 对象表示|
|`ReprStorage`|[246](../../cxx/fbjni/detail/References.h#L246)|保存并访问低层对象表示|
|`base_owned_ref`|[342](../../cxx/fbjni/detail/References.h#L342)|汇集持有型引用的存储|
|`weak_ref`|[415](../../cxx/fbjni/detail/References.h#L415)|弱全局引用，使用前提升并判空|
|`basic_strong_ref`|[486](../../cxx/fbjni/detail/References.h#L486)|按分配策略持有强引用，字符特化另管理视图|
|`alias_ref`|[584](../../cxx/fbjni/detail/References.h#L584)|借用句柄，不负责删除|
|`JniLocalScope`|[653](../../cxx/fbjni/detail/References.h#L653)|成对管理 JNI 局部引用帧|

### [cxx/fbjni/detail/Registration-inl.h](../../cxx/fbjni/detail/Registration-inl.h)

|类型|定义行|职责|
|---|---:|---|
|`CreateDefault`|[40](../../cxx/fbjni/detail/Registration-inl.h#L40)|异常翻译后提供 ABI 要求的返回值|
|`CreateDefault`|[47](../../cxx/fbjni/detail/Registration-inl.h#L47)|异常翻译后提供 ABI 要求的返回值|
|`CallWithJniConversions`|[55](../../cxx/fbjni/detail/Registration-inl.h#L55)|在原生调用前后转换参数及结果|
|`CallWithJniConversions`|[63](../../cxx/fbjni/detail/Registration-inl.h#L63)|在原生调用前后转换参数及结果|
|`BareJniWrapper`|[72](../../cxx/fbjni/detail/Registration-inl.h#L72)|包装原始 JNI 函数入口|
|`FunctionWrapper`|[86](../../cxx/fbjni/detail/Registration-inl.h#L86)|包装自由函数调用|
|`FunctionWrapperWithJniEntryPoint`|[110](../../cxx/fbjni/detail/Registration-inl.h#L110)|为自由函数适配 JNI 入口约定|
|`MethodWrapper`|[121](../../cxx/fbjni/detail/Registration-inl.h#L121)|解析混合实例并调用 C++ 成员函数|

### [cxx/fbjni/detail/Registration.h](../../cxx/fbjni/detail/Registration.h)

|类型|定义行|职责|
|---|---:|---|
|`CriticalMethod`|[68](../../cxx/fbjni/detail/Registration.h#L68)|适配仅含适用基本类型的调用路径|

### [cxx/fbjni/detail/SimpleFixedString.h](../../cxx/fbjni/detail/SimpleFixedString.h)

|类型|定义行|职责|
|---|---:|---|
|`Helper`|[119](../../cxx/fbjni/detail/SimpleFixedString.h#L119)|辅助访问固定字符串存储|
|`SimpleFixedString`|[186](../../cxx/fbjni/detail/SimpleFixedString.h#L186)|保存编译期字符串及有效长度|

### [cxx/fbjni/detail/TypeTraits.h](../../cxx/fbjni/detail/TypeTraits.h)

|类型|定义行|职责|
|---|---:|---|
|`is_instantiation_of`|[37](../../cxx/fbjni/detail/TypeTraits.h#L37)|判断类型是否是指定模板的实例|
|`is_instantiation_of`|[40](../../cxx/fbjni/detail/TypeTraits.h#L40)|判断类型是否是指定模板的实例|
|`is_plain_jni_reference`|[49](../../cxx/fbjni/detail/TypeTraits.h#L49)|判断是否为原始 JNI 引用|
|`is_jni_primitive`|[65](../../cxx/fbjni/detail/TypeTraits.h#L65)|检查单个或整组基本类型|
|`are_jni_primitives`|[86](../../cxx/fbjni/detail/TypeTraits.h#L86)|检查单个或整组基本类型|
|`are_jni_primitives`|[92](../../cxx/fbjni/detail/TypeTraits.h#L92)|检查单个或整组基本类型|
|`is_jni_primitive_array`|[102](../../cxx/fbjni/detail/TypeTraits.h#L102)|识别基本类型数组|
|`is_jni_scalar`|[123](../../cxx/fbjni/detail/TypeTraits.h#L123)|识别 JNI 标量类型|
|`is_jni_type`|[136](../../cxx/fbjni/detail/TypeTraits.h#L136)|检查类型是否属于合法 JNI 类型|
|`is_non_weak_reference`|[147](../../cxx/fbjni/detail/TypeTraits.h#L147)|区分非弱引用与一般引用|
|`is_any_reference`|[160](../../cxx/fbjni/detail/TypeTraits.h#L160)|区分非弱引用与一般引用|
|`reference_traits`|[173](../../cxx/fbjni/detail/TypeTraits.h#L173)|提取引用模板所包装的类型|
|`reference_traits`|[181](../../cxx/fbjni/detail/TypeTraits.h#L181)|提取引用模板所包装的类型|
|`is_non_weak_reference`|[190](../../cxx/fbjni/detail/TypeTraits.h#L190)|区分非弱引用与一般引用|
|`is_any_reference`|[194](../../cxx/fbjni/detail/TypeTraits.h#L194)|区分非弱引用与一般引用|
|`reference_traits`|[198](../../cxx/fbjni/detail/TypeTraits.h#L198)|提取引用模板所包装的类型|

### [cxx/fbjni/detail/utf8.h](../../cxx/fbjni/detail/utf8.h)

|类型|定义行|职责|
|---|---:|---|
|`JStringUtf16Extractor`|[68](../../cxx/fbjni/detail/utf8.h#L68)|获取并配对释放 Java UTF-16 数据|

### [cxx/lyra/cxa_throw.cpp](../../cxx/lyra/cxa_throw.cpp)

|类型|定义行|职责|
|---|---:|---|
|`ExceptionState`|[86](../../cxx/lyra/cxa_throw.cpp#L86)|保存异常轨迹和原始析构回调|

### [cxx/lyra/lyra.cpp](../../cxx/lyra/lyra.cpp)

|类型|定义行|职责|
|---|---:|---|
|`IosFlagsSaver`|[40](../../cxx/lyra/lyra.cpp#L40)|恢复输出流格式|
|`BacktraceState`|[52](../../cxx/lyra/lyra.cpp#L52)|记录跳帧数和已收集地址|

### [cxx/lyra/lyra.h](../../cxx/lyra/lyra.h)

|类型|定义行|职责|
|---|---:|---|
|`StackTraceElement`|[30](../../cxx/lyra/lyra.h#L30)|表示原生帧及其符号信息|

### [cxx/lyra/lyra_exceptions.h](../../cxx/lyra/lyra_exceptions.h)

|类型|定义行|职责|
|---|---:|---|
|`ExceptionTraceHolder`|[29](../../cxx/lyra/lyra_exceptions.h#L29)|保存异常发生时的地址序列|
|`Holder`|[40](../../cxx/lyra/lyra_exceptions.h#L40)|按异常类型选择是否附带轨迹|
|`Holder`|[44](../../cxx/lyra/lyra_exceptions.h#L44)|按异常类型选择是否附带轨迹|
|`HookInfo`|[93](../../cxx/lyra/lyra_exceptions.h#L93)|记录原函数槽位和替代函数|

### [java/com/facebook/jni/CppException.java](../../java/com/facebook/jni/CppException.java)

|类型|定义行|职责|
|---|---:|---|
|`CppException`|[25](../../java/com/facebook/jni/CppException.java#L25)|承载常规 C++ 异常|

### [java/com/facebook/jni/CppSystemErrorException.java](../../java/com/facebook/jni/CppSystemErrorException.java)

|类型|定义行|职责|
|---|---:|---|
|`CppSystemErrorException`|[25](../../java/com/facebook/jni/CppSystemErrorException.java#L25)|附带系统错误码|

### [java/com/facebook/jni/DestructorThread.java](../../java/com/facebook/jni/DestructorThread.java)

|类型|定义行|职责|
|---|---:|---|
|`DestructorThread`|[34](../../java/com/facebook/jni/DestructorThread.java#L34)|维护虚引用队列、注册栈和待清理链表|
|`Destructor`|[42](../../java/com/facebook/jni/DestructorThread.java#L42)|虚引用节点，注册并定义清理回调|
|`Terminus`|[101](../../java/com/facebook/jni/DestructorThread.java#L101)|充当清理链表边界哨兵|
|`DestructorStack`|[109](../../java/com/facebook/jni/DestructorThread.java#L109)|接收新注册的析构节点|
|`DestructorList`|[131](../../java/com/facebook/jni/DestructorThread.java#L131)|持有尚未出队的析构节点|

### [java/com/facebook/jni/FbjniExceptionConfig.java](../../java/com/facebook/jni/FbjniExceptionConfig.java)

|类型|定义行|职责|
|---|---:|---|
|`FbjniExceptionConfig`|[23](../../java/com/facebook/jni/FbjniExceptionConfig.java#L23)|设置异常引用释放策略|

### [java/com/facebook/jni/HybridClassBase.java](../../java/com/facebook/jni/HybridClassBase.java)

|类型|定义行|职责|
|---|---:|---|
|`HybridClassBase`|[22](../../java/com/facebook/jni/HybridClassBase.java#L22)|为继承式混合对象提供基类|

### [java/com/facebook/jni/HybridData.java](../../java/com/facebook/jni/HybridData.java)

|类型|定义行|职责|
|---|---:|---|
|`HybridData`|[31](../../java/com/facebook/jni/HybridData.java#L31)|持有原生清理节点并提供显式释放入口|
|`Destructor`|[80](../../java/com/facebook/jni/HybridData.java#L80)|删除关联的非零原生指针并清零|

### [java/com/facebook/jni/IteratorHelper.java](../../java/com/facebook/jni/IteratorHelper.java)

|类型|定义行|职责|
|---|---:|---|
|`IteratorHelper`|[29](../../java/com/facebook/jni/IteratorHelper.java#L29)|缓存当前集合元素|

### [java/com/facebook/jni/MapIteratorHelper.java](../../java/com/facebook/jni/MapIteratorHelper.java)

|类型|定义行|职责|
|---|---:|---|
|`MapIteratorHelper`|[32](../../java/com/facebook/jni/MapIteratorHelper.java#L32)|缓存当前映射键值|

### [java/com/facebook/jni/NativeRunnable.java](../../java/com/facebook/jni/NativeRunnable.java)

|类型|定义行|职责|
|---|---:|---|
|`NativeRunnable`|[23](../../java/com/facebook/jni/NativeRunnable.java#L23)|把 Runnable.run 转交原生回调|

### [java/com/facebook/jni/ThreadScopeSupport.java](../../java/com/facebook/jni/ThreadScopeSupport.java)

|类型|定义行|职责|
|---|---:|---|
|`ThreadScopeSupport`|[23](../../java/com/facebook/jni/ThreadScopeSupport.java#L23)|经 Java 栈帧回调原生函数|

### [java/com/facebook/jni/UnknownCppException.java](../../java/com/facebook/jni/UnknownCppException.java)

|类型|定义行|职责|
|---|---:|---|
|`UnknownCppException`|[25](../../java/com/facebook/jni/UnknownCppException.java#L25)|标识未知 C++ 异常|

### [java/com/facebook/jni/annotations/DoNotStrip.java](../../java/com/facebook/jni/annotations/DoNotStrip.java)

|类型|定义行|职责|
|---|---:|---|
|`DoNotStrip`|[32](../../java/com/facebook/jni/annotations/DoNotStrip.java#L32)|标记按名称访问的成员或类型|

### [java/com/facebook/jni/annotations/DoNotStripAny.java](../../java/com/facebook/jni/annotations/DoNotStripAny.java)

|类型|定义行|职责|
|---|---:|---|
|`DoNotStripAny`|[33](../../java/com/facebook/jni/annotations/DoNotStripAny.java#L33)|标记需整体保留的类型|

### [test/BaseFBJniTests.java](../../test/BaseFBJniTests.java)

|类型|定义行|职责|
|---|---:|---|
|`BaseFBJniTests`|[27](../../test/BaseFBJniTests.java#L27)|初始化加载器和测试库|

### [test/ByteBufferTests.java](../../test/ByteBufferTests.java)

|类型|定义行|职责|
|---|---:|---|
|`ByteBufferTests`|[29](../../test/ByteBufferTests.java#L29)|验证直接缓冲区和字节序|

### [test/DocTests.java](../../test/DocTests.java)

|类型|定义行|职责|
|---|---:|---|
|`DocTests`|[34](../../test/DocTests.java#L34)|验证速查表示例 Java 端|
|`MyBaseClass`|[261](../../test/DocTests.java#L261)|验证示例的基类和派生类映射|
|`MyDerivedClass`|[263](../../test/DocTests.java#L263)|验证示例的基类和派生类映射|
|`Outer`|[268](../../test/DocTests.java#L268)|验证嵌套类名称解析|
|`Nested`|[269](../../test/DocTests.java#L269)|验证嵌套类名称解析|
|`DataHolder`|[275](../../test/DocTests.java#L275)|验证实例与静态字段|

### [test/FBJniTests.java](../../test/FBJniTests.java)

|类型|定义行|职责|
|---|---:|---|
|`FBJniTests`|[35](../../test/FBJniTests.java#L35)|验证类型、方法、引用、线程与异常|
|`CustomException`|[36](../../test/FBJniTests.java#L36)|验证自定义异常传播|
|`Callbacks`|[45](../../test/FBJniTests.java#L45)|提供回调契约|
|`TestThing`|[69](../../test/FBJniTests.java#L69)|充当对象字段的测试类型|
|`NonVirtualBase`|[88](../../test/FBJniTests.java#L88)|验证指定基类调用与虚调用差异|
|`NonVirtualDerived`|[95](../../test/FBJniTests.java#L95)|验证指定基类调用与虚调用差异|
|`MethodExceptionTarget`|[342](../../test/FBJniTests.java#L342)|提供会抛异常的方法调用目标|

### [test/HybridTests.java](../../test/HybridTests.java)

|类型|定义行|职责|
|---|---:|---|
|`HybridTests`|[26](../../test/HybridTests.java#L26)|验证混合对象构造、继承和析构|
|`TestHybridClass`|[27](../../test/HybridTests.java#L27)|验证组合式 HybridData 和多类型成员的绑定|
|`AbstractTestHybrid`|[176](../../test/HybridTests.java#L176)|验证抽象与具体混合类型的继承|
|`ConcreteTestHybrid`|[197](../../test/HybridTests.java#L197)|验证抽象与具体混合类型的继承|
|`Base`|[241](../../test/HybridTests.java#L241)|为混合继承测试提供普通 Java 基类|
|`Derived`|[243](../../test/HybridTests.java#L243)|验证从普通 Java 基类派生混合类|
|`TestHybridClassBase`|[258](../../test/HybridTests.java#L258)|验证继承 HybridClassBase 的绑定路径|
|`TestHybridClassBaseDefaultCtor`|[282](../../test/HybridTests.java#L282)|验证默认构造分支|
|`TestHybridClassBaseWithGetNativePointer`|[315](../../test/HybridTests.java#L315)|验证获取指针方法的变体|
|`Destroyable`|[340](../../test/HybridTests.java#L340)|验证显式与异步释放|

### [test/IteratorTests.java](../../test/IteratorTests.java)

|类型|定义行|职责|
|---|---:|---|
|`IteratorTests`|[27](../../test/IteratorTests.java#L27)|验证集合及映射遍历|

### [test/PrimitiveArrayTests.java](../../test/PrimitiveArrayTests.java)

|类型|定义行|职责|
|---|---:|---|
|`PrimitiveArrayTests`|[27](../../test/PrimitiveArrayTests.java#L27)|验证基本数组和不同访问模式|

### [test/ReadableByteChannelTests.java](../../test/ReadableByteChannelTests.java)

|类型|定义行|职责|
|---|---:|---|
|`ReadableByteChannelTests`|[28](../../test/ReadableByteChannelTests.java#L28)|验证通道读取与结束条件|
|`TestChannel`|[71](../../test/ReadableByteChannelTests.java#L71)|模拟带偏移的字节通道|

### [test/jni/doc_tests.cpp](../../test/jni/doc_tests.cpp)

|类型|定义行|职责|
|---|---:|---|
|`JMyBaseClass`|[37](../../test/jni/doc_tests.cpp#L37)|验证示例的基类和派生类映射|
|`JMyDerivedClass`|[41](../../test/jni/doc_tests.cpp#L41)|验证示例的基类和派生类映射|
|`JNested`|[52](../../test/jni/doc_tests.cpp#L52)|验证嵌套类名称解析|
|`JDataHolder`|[61](../../test/jni/doc_tests.cpp#L61)|验证实例与静态字段|
|`DocTests`|[105](../../test/jni/doc_tests.cpp#L105)|提供示例实现和独立注册入口|

### [test/jni/fbjni_tests.cpp](../../test/jni/fbjni_tests.cpp)

|类型|定义行|职责|
|---|---:|---|
|`ThrowingMethodArgument`|[40](../../test/jni/fbjni_tests.cpp#L40)|测试参数转换抛错|
|`Convert`|[46](../../test/jni/fbjni_tests.cpp#L46)|注入参数转换异常|
|`Callbacks`|[60](../../test/jni/fbjni_tests.cpp#L60)|提供回调契约|
|`MethodExceptionTarget`|[65](../../test/jni/fbjni_tests.cpp#L65)|提供会抛异常的方法调用目标|
|`TestThing`|[70](../../test/jni/fbjni_tests.cpp#L70)|充当对象字段的测试类型|
|`NonStdException`|[1281](../../test/jni/fbjni_tests.cpp#L1281)|验证自定义异常传播|
|`SomeJavaFoo`|[1872](../../test/jni/fbjni_tests.cpp#L1872)|验证引用可以使用前置声明的 Java 包装类型|
|`_jfakeClass`|[1997](../../test/jni/fbjni_tests.cpp#L1997)|模拟原始 JNI 类型以验证类型推导|

### [test/jni/hybrid_tests.cpp](../../test/jni/hybrid_tests.cpp)

|类型|定义行|职责|
|---|---:|---|
|`TestException`|[23](../../test/jni/hybrid_tests.cpp#L23)|验证自定义异常传播|
|`TestHybridClass`|[30](../../test/jni/hybrid_tests.cpp#L30)|验证组合式 HybridData 和多类型成员的绑定|
|`AbstractTestHybrid`|[180](../../test/jni/hybrid_tests.cpp#L180)|验证抽象与具体混合类型的继承|
|`ConcreteTestHybrid`|[204](../../test/jni/hybrid_tests.cpp#L204)|验证抽象与具体混合类型的继承|
|`Base`|[261](../../test/jni/hybrid_tests.cpp#L261)|为混合继承测试提供普通 Java 基类|
|`Derived`|[266](../../test/jni/hybrid_tests.cpp#L266)|验证从普通 Java 基类派生混合类|
|`Destroyable`|[276](../../test/jni/hybrid_tests.cpp#L276)|验证显式与异步释放|
|`TestHybridClassBase`|[330](../../test/jni/hybrid_tests.cpp#L330)|验证继承 HybridClassBase 的绑定路径|

### [test/jni/no_rtti.cpp](../../test/jni/no_rtti.cpp)

|类型|定义行|职责|
|---|---:|---|
|`NoRttiException`|[22](../../test/jni/no_rtti.cpp#L22)|验证自定义异常传播|

**宏与别名补充**：[Boxed.h](../../cxx/fbjni/detail/Boxed.h) 展开 JBoolean、JByte、JCharacter、JShort、JInteger、JLong、JFloat、JDouble；各自的 kValueMethod 对应 booleanValue、byteValue、charValue、shortValue、intValue、longValue、floatValue、doubleValue。八类基本数组共享 JPrimitiveArray，基本类型方法共享三类分派包装。local_ref 与 global_ref 是策略别名，不是额外的对象层。

## 2. 静态字段 kJavaDescriptor

每行均为包装类 → JVM 名称，供类查找、参数类型推导和注册使用。数组等类型不硬编码具体元素名。另有 jtype_traits::kDescriptor（签名片段）、kBaseName（查类基名）和 jmethod_traits::kDescriptor（完整方法签名），由 Meta 系列生成并供 JClass 与注册包装器消费。

|定义|所属类型|映射值|
|---|---|---|
|[Application.h:26](../../cxx/fbjni/Application.h#L26)|`AApplication`|`Landroid/app/Application;`|
|[ByteBuffer.h:26](../../cxx/fbjni/ByteBuffer.h#L26)|`JBuffer`|`Ljava/nio/Buffer;`|
|[ByteBuffer.h:36](../../cxx/fbjni/ByteBuffer.h#L36)|`JByteOrder`|`Ljava/nio/ByteOrder;`|
|[ByteBuffer.h:47](../../cxx/fbjni/ByteBuffer.h#L47)|`JByteBuffer`|`Ljava/nio/ByteBuffer;`|
|[ClassLoader.h:26](../../cxx/fbjni/ClassLoader.h#L26)|`JClassLoader`|`Ljava/lang/ClassLoader;`|
|[Context.h:28](../../cxx/fbjni/Context.h#L28)|`AContext`|`Landroid/content/Context;`|
|[File.h:26](../../cxx/fbjni/File.h#L26)|`JFile`|`Ljava/io/File;`|
|[IBinder.h:28](../../cxx/fbjni/IBinder.h#L28)|`IBinder`|`Landroid/os/IBinder;`|
|[JThread.h:27](../../cxx/fbjni/JThread.h#L27)|`JThread`|`Ljava/lang/Thread;`|
|[NativeRunnable.h:27](../../cxx/fbjni/NativeRunnable.h#L27)|`JRunnable`|`Ljava/lang/Runnable;`|
|[NativeRunnable.h:32](../../cxx/fbjni/NativeRunnable.h#L32)|`JNativeRunnable`|`Lcom/facebook/jni/NativeRunnable;`|
|[Parcel.h:26](../../cxx/fbjni/Parcel.h#L26)|`AParcel`|`Landroid/os/Parcel;`|
|[ReadableByteChannel.h:27](../../cxx/fbjni/ReadableByteChannel.h#L27)|`JReadableByteChannel`|`Ljava/nio/channels/ReadableByteChannel;`|
|[Boxed.h:76](../../cxx/fbjni/detail/Boxed.h#L76)|`JVoid`|`Ljava/lang/Void;`|
|[CoreClasses.h:118](../../cxx/fbjni/detail/CoreClasses.h#L118)|`JObject`|`Ljava/lang/Object;`|
|[CoreClasses.h:242](../../cxx/fbjni/detail/CoreClasses.h#L242)|`JClass`|`Ljava/lang/Class;`|
|[CoreClasses.h:393](../../cxx/fbjni/detail/CoreClasses.h#L393)|`JString`|`Ljava/lang/String;`|
|[CoreClasses.h:467](../../cxx/fbjni/detail/CoreClasses.h#L467)|`JArray`|`按类型推导`|
|[CoreClasses.h:477](../../cxx/fbjni/detail/CoreClasses.h#L477)|`JTypeArray`|`按类型推导`|
|[CoreClasses.h:492](../../cxx/fbjni/detail/CoreClasses.h#L492)|`JArrayClass`|`按类型推导`|
|[CoreClasses.h:566](../../cxx/fbjni/detail/CoreClasses.h#L566)|`JPrimitiveArray`|`按类型推导`|
|[CoreClasses.h:682](../../cxx/fbjni/detail/CoreClasses.h#L682)|`JStackTraceElement`|`Ljava/lang/StackTraceElement;`|
|[CoreClasses.h:699](../../cxx/fbjni/detail/CoreClasses.h#L699)|`JThrowable`|`Ljava/lang/Throwable;`|
|[Environment.cpp:345](../../cxx/fbjni/detail/Environment.cpp#L345)|`JThreadScopeSupport`|`Lcom/facebook/jni/ThreadScopeSupport;`|
|[Exceptions.cpp:49](../../cxx/fbjni/detail/Exceptions.cpp#L49)|`JRuntimeException`|`Ljava/lang/RuntimeException;`|
|[Exceptions.cpp:63](../../cxx/fbjni/detail/Exceptions.cpp#L63)|`JIllegalArgumentException`|`Ljava/lang/IllegalArgumentException;`|
|[Exceptions.cpp:73](../../cxx/fbjni/detail/Exceptions.cpp#L73)|`JIOException`|`Ljava/io/IOException;`|
|[Exceptions.cpp:82](../../cxx/fbjni/detail/Exceptions.cpp#L82)|`JOutOfMemoryError`|`Ljava/lang/OutOfMemoryError;`|
|[Exceptions.cpp:92](../../cxx/fbjni/detail/Exceptions.cpp#L92)|`JArrayIndexOutOfBoundsException`|`Ljava/lang/ArrayIndexOutOfBoundsException;`|
|[Exceptions.cpp:103](../../cxx/fbjni/detail/Exceptions.cpp#L103)|`JUnknownCppException`|`Lcom/facebook/jni/UnknownCppException;`|
|[Exceptions.cpp:118](../../cxx/fbjni/detail/Exceptions.cpp#L118)|`JCppSystemErrorException`|`Lcom/facebook/jni/CppSystemErrorException;`|
|[Exceptions.h:54](../../cxx/fbjni/detail/Exceptions.h#L54)|`JCppException`|`Lcom/facebook/jni/CppException;`|
|[Hybrid.h:37](../../cxx/fbjni/detail/Hybrid.h#L37)|`HybridData`|`Lcom/facebook/jni/HybridData;`|
|[Hybrid.h:48](../../cxx/fbjni/detail/Hybrid.h#L48)|`HybridDestructor`|`Lcom/facebook/jni/HybridData$Destructor;`|
|[Hybrid.h:100](../../cxx/fbjni/detail/Hybrid.h#L100)|`HybridClassBase`|`Lcom/facebook/jni/HybridClassBase;`|
|[Hybrid.h:179](../../cxx/fbjni/detail/Hybrid.h#L179)|`JavaPart`|`按类型推导`|
|[Iterator-inl.h:26](../../cxx/fbjni/detail/Iterator-inl.h#L26)|`IteratorHelper`|`Lcom/facebook/jni/IteratorHelper;`|
|[Iterator-inl.h:55](../../cxx/fbjni/detail/Iterator-inl.h#L55)|`MapIteratorHelper`|`Lcom/facebook/jni/MapIteratorHelper;`|
|[Iterator.h:37](../../cxx/fbjni/detail/Iterator.h#L37)|`JIterator`|`Ljava/util/Iterator;`|
|[Iterator.h:80](../../cxx/fbjni/detail/Iterator.h#L80)|`JIterable`|`Ljava/lang/Iterable;`|
|[Iterator.h:94](../../cxx/fbjni/detail/Iterator.h#L94)|`JCollection`|`Ljava/util/Collection;`|
|[Iterator.h:110](../../cxx/fbjni/detail/Iterator.h#L110)|`JList`|`Ljava/util/List;`|
|[Iterator.h:115](../../cxx/fbjni/detail/Iterator.h#L115)|`JSet`|`Ljava/util/Set;`|
|[Iterator.h:131](../../cxx/fbjni/detail/Iterator.h#L131)|`JMap`|`Ljava/util/Map;`|
|[Iterator.h:166](../../cxx/fbjni/detail/Iterator.h#L166)|`JArrayList`|`Ljava/util/ArrayList;`|
|[Iterator.h:174](../../cxx/fbjni/detail/Iterator.h#L174)|`JHashSet`|`Ljava/util/HashSet;`|
|[Iterator.h:182](../../cxx/fbjni/detail/Iterator.h#L182)|`JHashMap`|`Ljava/util/HashMap;`|
|[JWeakReference.h:35](../../cxx/fbjni/detail/JWeakReference.h#L35)|`JWeakReference`|`Ljava/lang/ref/WeakReference;`|
|[doc_tests.cpp:38](../../test/jni/doc_tests.cpp#L38)|`JMyBaseClass`|`Lcom/facebook/jni/MyBaseClass;`|
|[doc_tests.cpp:42](../../test/jni/doc_tests.cpp#L42)|`JMyDerivedClass`|`Lcom/facebook/jni/MyDerivedClass;`|
|[doc_tests.cpp:53](../../test/jni/doc_tests.cpp#L53)|`JNested`|`Lcom/facebook/jni/Outer$Nested;`|
|[doc_tests.cpp:62](../../test/jni/doc_tests.cpp#L62)|`JDataHolder`|`Lcom/facebook/jni/DataHolder;`|
|[doc_tests.cpp:106](../../test/jni/doc_tests.cpp#L106)|`DocTests`|`Lcom/facebook/jni/DocTests;`|
|[fbjni_tests.cpp:61](../../test/jni/fbjni_tests.cpp#L61)|`Callbacks`|`Lcom/facebook/jni/FBJniTests$Callbacks;`|
|[fbjni_tests.cpp:66](../../test/jni/fbjni_tests.cpp#L66)|`MethodExceptionTarget`|`Lcom/facebook/jni/FBJniTests$MethodExceptionTarget;`|
|[fbjni_tests.cpp:71](../../test/jni/fbjni_tests.cpp#L71)|`TestThing`|`Lcom/facebook/jni/FBJniTests$TestThing;`|
|[hybrid_tests.cpp:32](../../test/jni/hybrid_tests.cpp#L32)|`TestHybridClass`|`Lcom/facebook/jni/HybridTests$TestHybridClass;`|
|[hybrid_tests.cpp:183](../../test/jni/hybrid_tests.cpp#L183)|`AbstractTestHybrid`|`Lcom/facebook/jni/HybridTests$AbstractTestHybrid;`|
|[hybrid_tests.cpp:208](../../test/jni/hybrid_tests.cpp#L208)|`ConcreteTestHybrid`|`Lcom/facebook/jni/HybridTests$ConcreteTestHybrid;`|
|[hybrid_tests.cpp:262](../../test/jni/hybrid_tests.cpp#L262)|`Base`|`Lcom/facebook/jni/HybridTests$Base;`|
|[hybrid_tests.cpp:268](../../test/jni/hybrid_tests.cpp#L268)|`Derived`|`Lcom/facebook/jni/HybridTests$Derived;`|
|[hybrid_tests.cpp:278](../../test/jni/hybrid_tests.cpp#L278)|`Destroyable`|`Lcom/facebook/jni/HybridTests$Destroyable;`|
|[hybrid_tests.cpp:333](../../test/jni/hybrid_tests.cpp#L333)|`TestHybridClassBase`|`Lcom/facebook/jni/HybridTests$TestHybridClassBase;`|

## 3. 数据字段对照表

### Java 运行时

|字段及来源|所属类型|含义与作用|上下游|
|---|---|---|---|
|[`errorCode`](../../java/com/facebook/jni/CppSystemErrorException.java#L26)|`CppSystemErrorException`|系统错误数值，保留消息之外的错误类别信息|异常翻译→Java调用方|
|[`sDestructorList`](../../java/com/facebook/jni/DestructorThread.java#L63)|`DestructorThread`|保留活动节点，避免节点提前丢失|注册→后台清理|
|[`sDestructorStack`](../../java/com/facebook/jni/DestructorThread.java#L66)|`DestructorThread`|接收线程并发提交的新节点|注册→后台清理|
|[`sReferenceQueue`](../../java/com/facebook/jni/DestructorThread.java#L68)|`DestructorThread`|接收虚引用通知，唤醒消费者|注册→后台清理|
|[`sThread`](../../java/com/facebook/jni/DestructorThread.java#L69)|`DestructorThread`|执行阻塞出队与析构|注册→后台清理|
|[`next`](../../java/com/facebook/jni/DestructorThread.java#L44)|`Destructor`|指向后继，摘链时调整连接|析构链表→drop|
|[`previous`](../../java/com/facebook/jni/DestructorThread.java#L45)|`Destructor`|指向前驱，空值用于判断是否需要先转移注册栈|析构链表→drop|
|[`mHead`](../../java/com/facebook/jni/DestructorThread.java#L110)|`DestructorStack`|原子栈顶，支持批量转交|push→transferAllToList|
|[`mHead`](../../java/com/facebook/jni/DestructorThread.java#L132)|`DestructorList`|链表起始哨兵，提供插入位置|转移→摘链|
|[`mDestructor`](../../java/com/facebook/jni/HybridData.java#L37)|`HybridData`|关联对象生命周期和原生资源|Java实例→清理节点|
|[`mNativePointer`](../../java/com/facebook/jni/HybridData.java#L83)|`HybridData.Destructor`|volatile长整型指针槽，零表示无有效实例|构造/绑定→cthis及deleteNative|
|[`mIterator`](../../java/com/facebook/jni/IteratorHelper.java#L31)|`IteratorHelper`|记录遍历进度|Java迭代器→Iterator-inl|
|[`mElement`](../../java/com/facebook/jni/IteratorHelper.java#L34)|`IteratorHelper`|缓存当前元素，耗尽时清空|Java迭代器→Iterator-inl|
|[`mIterator`](../../java/com/facebook/jni/MapIteratorHelper.java#L33)|`MapIteratorHelper`|依次读取映射条目|entrySet→Iterator-inl|
|[`mKey`](../../java/com/facebook/jni/MapIteratorHelper.java#L34)|`MapIteratorHelper`|暂存当前键|entrySet→Iterator-inl|
|[`mValue`](../../java/com/facebook/jni/MapIteratorHelper.java#L35)|`MapIteratorHelper`|暂存对应值|entrySet→Iterator-inl|
|[`mHybridData`](../../java/com/facebook/jni/NativeRunnable.java#L25)|`NativeRunnable`|维持原生函数对象的关联|Java调度→JNativeRunnable|

### C++ 调用、线程与引用

|字段及来源|所属类型|含义与作用|上下游|
|---|---|---|---|
|[`runnable_`](../../cxx/fbjni/NativeRunnable.h#L48)|`JNativeRunnable`|保存待执行的可调用对象|构造→run|
|[`env`](../../cxx/fbjni/detail/Environment.h#L63)|`TLData`|当前线程借入的环境地址|JNI入口→环境查询|
|[`attached`](../../cxx/fbjni/detail/Environment.h#L66)|`TLData`|标明作用域附着状态|JNI入口→环境查询|
|[`thisCached_`](../../cxx/fbjni/detail/Environment.h#L85)|`JniEnvCacher`|仅由建立缓存的层撤销|原生入口→退出|
|[`data_`](../../cxx/fbjni/detail/Environment.h#L88)|`JniEnvCacher`|提供本层线程局部记录的存储|原生入口→退出|
|[`thisAttached_`](../../cxx/fbjni/detail/Environment.h#L144)|`ThreadScope`|决定退出是否分离|原生线程→VM|
|[`data_`](../../cxx/fbjni/detail/Environment.h#L147)|`ThreadScope`|保存本层附着记录|原生线程→VM|
|[`this_`](../../cxx/fbjni/detail/References-forward.h#L28)|`JObjectBase`|底层jobject句柄|JNI→对象包装|
|[`storage_`](../../cxx/fbjni/detail/References.h#L266)|`ReprStorage`|承载类型化存储|原始引用→包装表示|
|[`storage_`](../../cxx/fbjni/detail/References.h#L360)|`base_owned_ref`|保存需释放的引用表示|分配器→持有者|
|[`storage_`](../../cxx/fbjni/detail/References.h#L641)|`alias_ref`|保留借用表示而不取得所有权|调用方→被调用方|
|[`env_`](../../cxx/fbjni/detail/References.h#L659)|`JniLocalScope`|记录创建帧的环境|批量操作→局部帧|
|[`hasFrame_`](../../cxx/fbjni/detail/References.h#L660)|`JniLocalScope`|决定退出时是否弹帧|批量操作→局部帧|
|[`locals_created`](../../cxx/fbjni/detail/ReferenceAllocators-inl.h#L35)|`ReferenceStats`|计数局部创建|分配策略→调试断言|
|[`globals_created`](../../cxx/fbjni/detail/ReferenceAllocators-inl.h#L35)|`ReferenceStats`|计数全局创建|分配策略→调试断言|
|[`weaks_created`](../../cxx/fbjni/detail/ReferenceAllocators-inl.h#L35)|`ReferenceStats`|计数弱全局创建|分配策略→调试断言|
|[`locals_deleted`](../../cxx/fbjni/detail/ReferenceAllocators-inl.h#L36)|`ReferenceStats`|计数局部删除|分配策略→调试断言|
|[`globals_deleted`](../../cxx/fbjni/detail/ReferenceAllocators-inl.h#L36)|`ReferenceStats`|计数全局删除|分配策略→调试断言|
|[`weaks_deleted`](../../cxx/fbjni/detail/ReferenceAllocators-inl.h#L36)|`ReferenceStats`|计数弱全局删除|分配策略→调试断言|
|[`method_id_`](../../cxx/fbjni/detail/Meta.h#L73)|`JMethodBase`|保存已解析的方法标识|JClass→方法调用|
|[`field_id_`](../../cxx/fbjni/detail/Meta.h#L251)|`JField`|保存实例字段标识|JClass→实例字段|
|[`field_id_`](../../cxx/fbjni/detail/Meta.h#L284)|`JStaticField`|保存类字段标识|JClass→静态字段|
|[`values_`](../../cxx/fbjni/detail/MetaConvert.h#L210)|`JniArgs`|按方法参数顺序排列联合值|Convert→JNI调用|
|[`data_`](../../cxx/fbjni/detail/SimpleFixedString.h#L192)|`SimpleFixedString`|保存字符和末尾零|类型片段→完整签名|
|[`size_`](../../cxx/fbjni/detail/SimpleFixedString.h#L193)|`SimpleFixedString`|记录不含终止符的有效长度|类型片段→完整签名|

### C++ 对象与数据

|字段及来源|所属类型|含义与作用|上下游|
|---|---|---|---|
|[`owned_`](../../cxx/fbjni/detail/CoreClasses-inl.h#L94)|`MonitorLock`|记录待退出监视器的对象，借用而非延长寿命|对象加锁→作用域退出|
|[`string_`](../../cxx/fbjni/detail/CoreClasses-inl.h#L492)|`basic_strong_ref字符特化`|维持源字符串强引用|字符串→字符视图|
|[`view_`](../../cxx/fbjni/detail/CoreClasses-inl.h#L493)|`basic_strong_ref字符特化`|持有需释放的字符视图|字符串→字符视图|
|[`chars_`](../../cxx/fbjni/detail/CoreClasses.h#L382)|`JStringChars`|只读字符地址|GetStringChars→使用者|
|[`size_`](../../cxx/fbjni/detail/CoreClasses.h#L383)|`JStringChars`|可读UTF-16码元数|GetStringChars→使用者|
|[`target_`](../../cxx/fbjni/detail/CoreClasses.h#L438)|`ElementProxy`|指向目标容器|下标访问→数组|
|[`idx_`](../../cxx/fbjni/detail/CoreClasses.h#L439)|`ElementProxy`|定位代理元素|下标访问→数组|
|[`array_`](../../cxx/fbjni/detail/CoreClasses.h#L666)|`PinnedPrimitiveArray`|借用原数组|数组访问→释放策略|
|[`start_`](../../cxx/fbjni/detail/CoreClasses.h#L667)|`PinnedPrimitiveArray`|标记起始偏移|数组访问→释放策略|
|[`elements_`](../../cxx/fbjni/detail/CoreClasses.h#L668)|`PinnedPrimitiveArray`|指向可操作元素|数组访问→释放策略|
|[`isCopy_`](../../cxx/fbjni/detail/CoreClasses.h#L669)|`PinnedPrimitiveArray`|记录是否取得副本|数组访问→释放策略|
|[`size_`](../../cxx/fbjni/detail/CoreClasses.h#L670)|`PinnedPrimitiveArray`|限定可访问的元素数|数组访问→释放策略|
|[`helper_`](../../cxx/fbjni/detail/Iterator-inl.h#L135)|`Iterator`|强持有游标辅助对象|Java辅助类→范围遍历|
|[`i_`](../../cxx/fbjni/detail/Iterator-inl.h#L137)|`Iterator`|记录当前位置|Java辅助类→范围遍历|
|[`entry_`](../../cxx/fbjni/detail/Iterator-inl.h#L138)|`Iterator`|缓存解引用结果|Java辅助类→范围遍历|
|[`env_`](../../cxx/fbjni/detail/utf8.h#L93)|`JStringUtf16Extractor`|配对获取和释放|JString→转码器|
|[`javaString_`](../../cxx/fbjni/detail/utf8.h#L94)|`JStringUtf16Extractor`|记录来源字符串|JString→转码器|
|[`length_`](../../cxx/fbjni/detail/utf8.h#L95)|`JStringUtf16Extractor`|限制转换长度|JString→转码器|
|[`utf16String_`](../../cxx/fbjni/detail/utf8.h#L96)|`JStringUtf16Extractor`|提供只读码元|JString→转码器|

### 异常与 Lyra

|字段及来源|所属类型|含义与作用|上下游|
|---|---|---|---|
|[`throwable_`](../../cxx/fbjni/detail/Exceptions.h#L96)|`JniException`|跨帧保留原异常|Java抛出→C++捕获|
|[`what_`](../../cxx/fbjni/detail/Exceptions.h#L97)|`JniException`|缓存可读消息|Java抛出→C++捕获|
|[`isMessageExtracted_`](../../cxx/fbjni/detail/Exceptions.h#L98)|`JniException`|避免重复提取|Java抛出→C++捕获|
|[`e`](../../cxx/fbjni/detail/Exceptions.cpp#L473)|`EnvClear`|引用当前环境以处理格式化异常|消息提取→清理|
|[`ios_`](../../cxx/lyra/lyra.cpp#L41)|`IosFlagsSaver`|定位输出流|栈输出→流恢复|
|[`flags_`](../../cxx/lyra/lyra.cpp#L42)|`IosFlagsSaver`|保存原格式选项|栈输出→流恢复|
|[`skip`](../../cxx/lyra/lyra.cpp#L53)|`BacktraceState`|过滤内部帧|展开器→帧序列|
|[`stackTrace`](../../cxx/lyra/lyra.cpp#L54)|`BacktraceState`|累积指令地址|展开器→帧序列|
|[`absoluteProgramCounter_`](../../cxx/lyra/lyra.h#L90)|`StackTraceElement`|定位原始指令|地址解析→栈输出|
|[`libraryBase_`](../../cxx/lyra/lyra.h#L91)|`StackTraceElement`|计算模块内偏移|地址解析→栈输出|
|[`functionAddress_`](../../cxx/lyra/lyra.h#L92)|`StackTraceElement`|计算函数内偏移|地址解析→栈输出|
|[`libraryName_`](../../cxx/lyra/lyra.h#L93)|`StackTraceElement`|标注所属模块|地址解析→栈输出|
|[`functionName_`](../../cxx/lyra/lyra.h#L94)|`StackTraceElement`|标注符号|地址解析→栈输出|
|[`hasBuildId_`](../../cxx/lyra/lyra.h#L96)|`StackTraceElement`|避免重复查找|地址解析→栈输出|
|[`buildId_`](../../cxx/lyra/lyra.h#L97)|`StackTraceElement`|缓存构建标识结果|地址解析→栈输出|
|[`stackTrace_`](../../cxx/lyra/lyra_exceptions.h#L36)|`ExceptionTraceHolder`|保存抛出现场的地址序列|抛出→轨迹读取|
|[`original`](../../cxx/lyra/lyra_exceptions.h#L94)|`HookInfo`|保存原函数槽位地址|异常ABI→适配层|
|[`replacement`](../../cxx/lyra/lyra_exceptions.h#L95)|`HookInfo`|指定替代入口|异常ABI→适配层|
|[`trace`](../../cxx/lyra/cxa_throw.cpp#L87)|`ExceptionState`|关联该对象的轨迹|异常对象→销毁|
|[`destructor`](../../cxx/lyra/cxa_throw.cpp#L88)|`ExceptionState`|保留原析构回调|异常对象→销毁|

### 测试夹具

|字段及来源|所属类型|含义与作用|上下游|
|---|---|---|---|
|[`thrown`](../../test/BaseFBJniTests.java#L29)|`BaseFBJniTests`|配置预期异常|JUnit→异常断言|
|[`i`](../../test/DocTests.java#L276)|`DataHolder`|整型读写示例|Java样例→JDataHolder|
|[`s`](../../test/DocTests.java#L277)|`DataHolder`|字符串读写示例|Java样例→JDataHolder|
|[`someInstance`](../../test/DocTests.java#L284)|`DataHolder`|静态对象字段示例|Java样例→JDataHolder|
|[`mGetMessageCalls`](../../test/FBJniTests.java#L37)|`CustomException`|观察消息提取次数|消息读取→断言|
|[`foo`](../../test/FBJniTests.java#L70)|`TestThing`|测试对象的整数负载|对象字段→断言|
|[`mCallbacksMock`](../../test/FBJniTests.java#L73)|`FBJniTests`|验证回调交互|Java夹具→fbjni_tests|
|[`mIntFieldTest`](../../test/FBJniTests.java#L75)|`FBJniTests`|实例整数往返|Java夹具→fbjni_tests|
|[`mStringFieldTest`](../../test/FBJniTests.java#L76)|`FBJniTests`|实例字符串往返|Java夹具→fbjni_tests|
|[`mReferenceFieldTest`](../../test/FBJniTests.java#L77)|`FBJniTests`|实例对象往返|Java夹具→fbjni_tests|
|[`sIntFieldTest`](../../test/FBJniTests.java#L78)|`FBJniTests`|静态整数往返|Java夹具→fbjni_tests|
|[`sStringFieldTest`](../../test/FBJniTests.java#L79)|`FBJniTests`|静态字符串往返|Java夹具→fbjni_tests|
|[`sReferenceFieldTest`](../../test/FBJniTests.java#L80)|`FBJniTests`|静态对象往返|Java夹具→fbjni_tests|
|[`mCapturedStringArray`](../../test/FBJniTests.java#L791)|`FBJniTests`|保存捕获的字符串数组|Java夹具→fbjni_tests|
|[`mHybridData`](../../test/HybridTests.java#L33)|`TestHybridClass`|测试常规混合绑定|组合→原生实例|
|[`mHybridData`](../../test/HybridTests.java#L177)|`AbstractTestHybrid`|共享基类绑定|抽象类→派生实例|
|[`mAbstractNum`](../../test/HybridTests.java#L179)|`AbstractTestHybrid`|区分Java侧基类状态|抽象类→派生实例|
|[`mHybridData`](../../test/HybridTests.java#L244)|`Derived`|测试派生类绑定|普通基类→混合派生|
|[`mHybridData`](../../test/HybridTests.java#L341)|`Destroyable`|测试资源释放|释放→断言|
|[`MAGIC`](../../test/PrimitiveArrayTests.java#L29)|`PrimitiveArrayTests`|提供固定测试规模|数组构造→断言|
|[`data`](../../test/ReadableByteChannelTests.java#L29)|`ReadableByteChannelTests`|定义参考字节|测试输入→通道|
|[`data`](../../test/ReadableByteChannelTests.java#L72)|`TestChannel`|提供通道数据源|通道→缓冲区|
|[`offset`](../../test/ReadableByteChannelTests.java#L73)|`TestChannel`|追踪已读位置|通道→缓冲区|
|[`i_`](../../test/jni/hybrid_tests.cpp#L174)|`TestHybridClass`|保存整数|Java构造→原生成员|
|[`s_`](../../test/jni/hybrid_tests.cpp#L175)|`TestHybridClass`|保存字符串副本|Java构造→原生成员|
|[`b_`](../../test/jni/hybrid_tests.cpp#L176)|`TestHybridClass`|保存布尔值|Java构造→原生成员|
|[`global_`](../../test/jni/hybrid_tests.cpp#L177)|`TestHybridClass`|跨调用保留Java字符串|Java构造→原生成员|
|[`nativeNum_`](../../test/jni/hybrid_tests.cpp#L201)|`AbstractTestHybrid`|保存原生基类数值|抽象类→继承断言|
|[`concreteNum_`](../../test/jni/hybrid_tests.cpp#L233)|`ConcreteTestHybrid`|保存具体子类数值|派生类→继承断言|
|[`mtx_`](../../test/jni/hybrid_tests.cpp#L297)|`Destroyable`|保护共享状态|析构→等待线程|
|[`dead_`](../../test/jni/hybrid_tests.cpp#L298)|`Destroyable`|标记已经析构|析构→等待线程|
|[`cv_`](../../test/jni/hybrid_tests.cpp#L299)|`Destroyable`|通知等待方|析构→等待线程|
|[`i_`](../../test/jni/hybrid_tests.cpp#L383)|`TestHybridClassBase`|保存原生实例整数|继承式绑定→断言|
