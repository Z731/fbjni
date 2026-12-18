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

package com.facebook.jni;

import android.app.Activity;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.charset.StandardCharsets;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class QuickrefFunctions {
  @FunctionalInterface
  private interface Operation {
    String run(String input);
  }

  public static final class Function {
    public final String name;
    public final String description;
    public final String inputHint;
    public final String defaultInput;
    private final Operation operation;

    private Function(
        String name,
        String description,
        String inputHint,
        String defaultInput,
        Operation operation) {
      this.name = name;
      this.description = description;
      this.inputHint = inputHint;
      this.defaultInput = defaultInput;
      this.operation = operation;
    }

    public String execute(String input) {
      synchronized (QuickrefExamples.class) {
        QuickrefExamples.initialize();
        return operation.run(input);
      }
    }
  }

  private static final List<Function> FUNCTIONS = Collections.unmodifiableList(Arrays.asList(
      function("实例 native 方法", "调用 Java 实例的 native 方法，并由 C++ 完成回调。", input -> {
        new DocTests().nativeVoidMethod();
        return "Java → C++ → Java 实例方法调用成功";
      }),
      function("静态 native 方法", "调用 Java 静态 native 方法，并验证 C++ 到 Java 的调用。", input -> {
        DocTests.staticNativeVoidMethod();
        return "Java → C++ → Java 静态方法调用成功";
      }),
      function("JavaClass::newInstance", "使用 JavaClass 创建 Java 对象实例，并读取构造参数。", input -> {
        DataHolder value = DocTests.runConstructor();
        return "DataHolder(" + value.i + ", " + value.s + ")";
      }),
      function("getMethod noexcept", "通过 noexcept 方法查找从 C++ 读取 Java 实例字段。", "整数", "7", input ->
          Integer.toString(QuickrefExtras.getValueUnchecked(
              new DataHolder(Integer.parseInt(input.trim()), "value")))),
      function("Java 基本类型参数", "传入 byte、short、int 基本类型参数并进行相加。", "byte,short,int", "1,2,3", input -> {
        String[] parts = parts(input, 3);
        return Long.toString(DocTests.addSomeNumbers(
            Byte.parseByte(parts[0]), Short.parseShort(parts[1]), Integer.parseInt(parts[2])));
      }),
      function("JString 与 std::string", "在 Java 字符串与 C++ std::string 之间转换并拼接。", "两个字符串，以逗号分隔", "a,b", input -> {
        String[] parts = parts(input, 2);
        return DocTests.fancyCat(parts[0], parts[1]);
      }),
      function("C 字符串返回值", "演示从 C++ 返回以 NUL 结尾的 C 字符串。", input -> DocTests.getCString()),
      function("JString::getChars", "读取包含 NUL 和代理项的 UTF-16 字符串。", input ->
          "含 NUL 和代理项的字符串有 " + DocTests.stringChars() + " 个 UTF-16 码元"),
      function("make_jstring / getRegion", "构造 Java 字符串并读取指定 UTF-16 区域。", input -> {
        String value = DocTests.stringBuffers();
        return "UTF-16 码元数：" + value.length() + "；内容：" + value.replace("\0", "\\0");
      }),
      function("JArrayInt / pin / getRegion", "演示基本类型数组的固定、读取和区域访问。", "整数，以逗号分隔；留空表示空数组", "1,2", input ->
          Arrays.toString(DocTests.primitiveArrays(integers(input)))),
      function("JArrayClass 对象数组", "构造并遍历对象数组中的 Java 引用。", "字符串，以逗号分隔", "一,二", input -> {
        String[] values = input.split(",", -1);
        DataHolder[] holders = new DataHolder[values.length];
        for (int i = 0; i < values.length; i++) {
          holders[i] = new DataHolder(i, values[i]);
        }
        return Arrays.toString(QuickrefExtras.classArrays(holders));
      }),
      function("local_ref / global_ref", "演示局部引用与全局引用如何保持 Java 对象。", input -> {
        MyDerivedClass value = new MyDerivedClass();
        return "返回同一个 Java 对象：" + (DocTests.convertReferences(value) == value);
      }),
      function("嵌套类类型", "验证嵌套 Java 类和外部 Java 类的类型映射。", input -> {
        Outer outer = new Outer();
        return "Outer$Nested 匹配：" + QuickrefExtras.isNested(outer.new Nested())
            + "；Outer 匹配：" + QuickrefExtras.isNested(outer);
      }),
      function("引用向下转换", "演示 Java 引用向派生类型转换及类型不匹配异常。", "输入 derived 或 base", "derived", input -> {
        String kind = input.trim();
        if (!"derived".equals(kind) && !"base".equals(kind)) {
          throw new IllegalArgumentException("请输入 derived 或 base");
        }
        try {
          DocTests.castReferences("derived".equals(kind) ? new MyDerivedClass() : new MyBaseClass());
          return "转换成功";
        } catch (ClassCastException expected) {
          return "预期的 ClassCastException：" + expected.getMessage();
        }
      }),
      function("读取和设置字段", "读取并修改 Java 对象实例字段及静态字段引用。", "整数,字符串", "1,hello", input -> {
        String[] parts = parts(input, 2);
        DataHolder holder = new DataHolder(Integer.parseInt(parts[0]), parts[1]);
        DataHolder.someInstance = null;
        try {
          DocTests.callGetAndSetFields(holder);
          return "i=" + holder.i + "；s=" + holder.s
              + "；静态字段引用当前对象：" + (DataHolder.someInstance == holder);
        } finally {
          DataHolder.someInstance = null;
        }
      }),
      function("JObject / JClass", "演示通用 Java 对象引用和 Java 类引用的使用。", input ->
          DocTests.showJObject(new Object(), new DataHolder(1, "hi"))),
      function("C++ 异常转换", "将 C++ 异常转换为可由 Java 捕获的运行时异常。", input -> {
        try {
          DocTests.catchAndThrow();
        } catch (RuntimeException expected) {
          return "预期的 Java 异常：" + expected;
        }
        throw new IllegalStateException("预期的异常未抛出");
      }),
      function("检查待处理 JNI 异常", "检测并清理 JNI 待处理异常。", input -> {
        try {
          QuickrefExtras.checkPendingException();
        } catch (IllegalArgumentException expected) {
          return "预期的 Java 异常：" + expected;
        }
        throw new IllegalStateException("预期的异常未抛出");
      }),
      function("装箱与拆箱", "在 Java 基本类型、包装类型与 C++ 值之间转换。", "整数", "5", input ->
          Double.toString(DocTests.scaleUp(Integer.valueOf(input.trim())))),
      function("List / Map 遍历", "遍历 Java List 并查询 Map 中匹配的键。", "整数，以逗号分隔", "1,2", input -> {
        int[] values = integers(input);
        Integer[] boxed = new Integer[values.length];
        for (int i = 0; i < values.length; i++) {
          boxed[i] = values[i];
        }
        Map<String, Integer> names = new TreeMap<>();
        names.put("a", 1);
        names.put("b", 3);
        names.put("c", 3);
        names.put("d", 7);
        return "匹配的键：" + DocTests.concatMatches(Arrays.asList(boxed), names);
      }),
      function("构建 Java 集合", "在 C++ 中构造 Java 集合并返回给 Java 使用。", input -> DocTests.buildCollections().toString()),
      function("直接 ByteBuffer", "创建直接内存 ByteBuffer 并在 C++ 中修改其内容。", input -> {
        ByteBuffer buffer = ByteBuffer.allocateDirect(2);
        buffer.put(new byte[] {1, 2});
        ByteBuffer result = DocTests.transformBuffer(buffer);
        return "[1, 2] → [" + result.get(0) + ", " + result.get(1) + "]";
      })
  ));

  private QuickrefFunctions() {}

  public static List<Function> all() {
    return FUNCTIONS;
  }

  public static List<Function> platform(Activity activity) {
    return Collections.unmodifiableList(Arrays.asList(
        function("AContext::getPackageName", "读取当前 Android 应用的包名。", input ->
            QuickrefExtras.contextOperation(activity, "package")),
        function("AContext::getCacheDir / JFile::getAbsolutePath", "读取应用缓存目录并通过 JFile 获取绝对路径。", input ->
            QuickrefExtras.contextOperation(activity, "cache")),
        function("AContext::getFilesDir / JFile::getAbsolutePath", "读取应用私有文件目录并通过 JFile 获取绝对路径。", input ->
            QuickrefExtras.contextOperation(activity, "files")),
        function("AContext::getApplication", "获取 AContext 对应的 Application 对象。", input ->
            QuickrefExtras.contextOperation(activity, "application")),
        function("AParcel::obtain / recycle", "创建 Android Parcel 并在使用后回收。", input -> QuickrefExtras.parcelOperation()),
        bufferFunction("JByteBuffer::allocateDirect", "分配指定容量的直接内存 ByteBuffer。", "allocate"),
        bufferFunction("JBuffer::isDirect", "检查缓冲区是否使用直接内存。", "direct"),
        bufferFunction("JBuffer::getDirectCapacity", "读取直接缓冲区的容量。", "capacity"),
        bufferFunction("JByteBuffer::getDirectSize", "读取 ByteBuffer 指定区域的直接内存大小。", "size"),
        bufferFunction("JBuffer::getDirectAddress", "获取直接缓冲区的原生内存地址。", "address"),
        bufferFunction("JByteBuffer::getDirectBytes", "读取直接 ByteBuffer 中的字节数据。", "bytes"),
        bufferFunction("JBuffer::rewind", "将直接缓冲区位置重置到起始位置。", "rewind"),
        bufferFunctionNoInput("JByteBuffer::wrapBytes", "用字节数组包装并读取 ByteBuffer。", "wrap"),
        bufferFunctionNoInput("JByteOrder::nativeOrder", "获取当前平台的原生字节序。", "nativeOrder"),
        bufferFunctionNoInput("JByteOrder::bigEndian", "获取大端字节序对象。", "bigEndian"),
        bufferFunctionNoInput("JByteOrder::littleEndian", "获取小端字节序对象。", "littleEndian"),
        bufferFunctionNoInput("JByteBuffer::order", "读取 ByteBuffer 当前使用的字节序。", "order"),
        function("JThread::getCurrent", "获取当前 Java 线程对象。", input ->
            QuickrefExtras.threadOperation("current", "", 5)),
        function("JThread::create / start / join", "创建并启动新线程，然后等待线程执行完成。", input ->
            QuickrefExtras.threadOperation("create", "", 5)),
        function("JThread::create（命名线程）", "创建、启动并等待一个指定名称的线程。", "线程名称", "fbjni-quickref", input ->
            QuickrefExtras.threadOperation("createNamed", input, 5)),
        function("JThread::getPriority", "读取指定线程的当前优先级。", input ->
            QuickrefExtras.threadOperation("priority", "fbjni-quickref", 5)),
        function("JThread::setPriority", "设置线程优先级并返回更新后的值。", "优先级 1..10", "5", input -> {
          int priority = Integer.parseInt(input.trim());
          if (priority < 1 || priority > 10) {
            throw new IllegalArgumentException("优先级必须在 1..10 之间");
          }
          return QuickrefExtras.threadOperation("setPriority", "fbjni-quickref", priority);
        }),
        function("JThread::setName", "修改线程名称并读取更新后的名称。", "线程名称", "fbjni-quickref-renamed", input ->
            QuickrefExtras.threadOperation("setName", input, 5)),
        function("JReadableByteChannel::read", "从可读字节通道读取文本，并返回读取字节数。", "要读取的文本", "fbjni", input -> {
          byte[] bytes = input.getBytes(StandardCharsets.UTF_8);
          try (ReadableByteChannel channel =
                   Channels.newChannel(new ByteArrayInputStream(bytes))) {
            return Integer.toString(QuickrefExtras.readChannel(channel, 1024));
          } catch (IOException e) {
            throw new IllegalStateException("关闭通道失败", e);
          }
        })
    ));
  }

  private static Function bufferFunction(
      String name, String description, String operation) {
    return function(name, description, "缓冲区容量 1..1024", "8", input ->
        QuickrefExtras.bufferOperation(operation, Integer.parseInt(input.trim())));
  }

  private static Function bufferFunctionNoInput(
      String name, String description, String operation) {
    return function(name, description, input ->
        QuickrefExtras.bufferOperation(operation, 8));
  }

  private static Function function(
      String name, String description, Operation operation) {
    return new Function(name, description, null, null, operation);
  }

  private static Function function(
      String name,
      String description,
      String inputHint,
      String defaultInput,
      Operation operation) {
    return new Function(name, description, inputHint, defaultInput, operation);
  }

  private static String[] parts(String input, int count) {
    String[] parts = input.split(",", -1);
    if (parts.length != count) {
      throw new IllegalArgumentException("请输入 " + count + " 个以逗号分隔的值");
    }
    for (int i = 0; i < parts.length; i++) {
      parts[i] = parts[i].trim();
    }
    return parts;
  }

  private static int[] integers(String input) {
    if (input.trim().isEmpty()) {
      return new int[0];
    }
    String[] parts = input.split(",", -1);
    int[] values = new int[parts.length];
    for (int i = 0; i < parts.length; i++) {
      values[i] = Integer.parseInt(parts[i].trim());
    }
    return values;
  }
}
