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
    public final String inputHint;
    public final String defaultInput;
    private final Operation operation;

    private Function(String name, String inputHint, String defaultInput, Operation operation) {
      this.name = name;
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
      function("实例 native 方法", input -> {
        new DocTests().nativeVoidMethod();
        return "Java → C++ → Java 实例方法调用成功";
      }),
      function("静态 native 方法", input -> {
        DocTests.staticNativeVoidMethod();
        return "Java → C++ → Java 静态方法调用成功";
      }),
      function("JavaClass::newInstance", input -> {
        DataHolder value = DocTests.runConstructor();
        return "DataHolder(" + value.i + ", " + value.s + ")";
      }),
      function("getMethod noexcept", "整数", "7", input ->
          Integer.toString(QuickrefExtras.getValueUnchecked(
              new DataHolder(Integer.parseInt(input.trim()), "value")))),
      function("Java 基本类型参数", "byte,short,int", "1,2,3", input -> {
        String[] parts = parts(input, 3);
        return Long.toString(DocTests.addSomeNumbers(
            Byte.parseByte(parts[0]), Short.parseShort(parts[1]), Integer.parseInt(parts[2])));
      }),
      function("JString 与 std::string", "两个字符串，以逗号分隔", "a,b", input -> {
        String[] parts = parts(input, 2);
        return DocTests.fancyCat(parts[0], parts[1]);
      }),
      function("C 字符串返回值", input -> DocTests.getCString()),
      function("JString::getChars", input ->
          "含 NUL 和代理项的字符串有 " + DocTests.stringChars() + " 个 UTF-16 码元"),
      function("make_jstring / getRegion", input -> {
        String value = DocTests.stringBuffers();
        return "UTF-16 码元数：" + value.length() + "；内容：" + value.replace("\0", "\\0");
      }),
      function("JArrayInt / pin / getRegion", "整数，以逗号分隔；留空表示空数组", "1,2", input ->
          Arrays.toString(DocTests.primitiveArrays(integers(input)))),
      function("JArrayClass 对象数组", "字符串，以逗号分隔", "一,二", input -> {
        String[] values = input.split(",", -1);
        DataHolder[] holders = new DataHolder[values.length];
        for (int i = 0; i < values.length; i++) {
          holders[i] = new DataHolder(i, values[i]);
        }
        return Arrays.toString(QuickrefExtras.classArrays(holders));
      }),
      function("local_ref / global_ref", input -> {
        MyDerivedClass value = new MyDerivedClass();
        return "返回同一个 Java 对象：" + (DocTests.convertReferences(value) == value);
      }),
      function("嵌套类类型", input -> {
        Outer outer = new Outer();
        return "Outer$Nested 匹配：" + QuickrefExtras.isNested(outer.new Nested())
            + "；Outer 匹配：" + QuickrefExtras.isNested(outer);
      }),
      function("引用向下转换", "输入 derived 或 base", "derived", input -> {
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
      function("读取和设置字段", "整数,字符串", "1,hello", input -> {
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
      function("JObject / JClass", input ->
          DocTests.showJObject(new Object(), new DataHolder(1, "hi"))),
      function("C++ 异常转换", input -> {
        try {
          DocTests.catchAndThrow();
        } catch (RuntimeException expected) {
          return "预期的 Java 异常：" + expected;
        }
        throw new IllegalStateException("预期的异常未抛出");
      }),
      function("检查待处理 JNI 异常", input -> {
        try {
          QuickrefExtras.checkPendingException();
        } catch (IllegalArgumentException expected) {
          return "预期的 Java 异常：" + expected;
        }
        throw new IllegalStateException("预期的异常未抛出");
      }),
      function("装箱与拆箱", "整数", "5", input ->
          Double.toString(DocTests.scaleUp(Integer.valueOf(input.trim())))),
      function("List / Map 遍历", "整数，以逗号分隔", "1,2", input -> {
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
      function("构建 Java 集合", input -> DocTests.buildCollections().toString()),
      function("直接 ByteBuffer", input -> {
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
        function("AContext::getPackageName", input ->
            QuickrefExtras.contextOperation(activity, "package")),
        function("AContext::getCacheDir / JFile::getAbsolutePath", input ->
            QuickrefExtras.contextOperation(activity, "cache")),
        function("AContext::getFilesDir / JFile::getAbsolutePath", input ->
            QuickrefExtras.contextOperation(activity, "files")),
        function("AContext::getApplication", input ->
            QuickrefExtras.contextOperation(activity, "application")),
        function("AParcel::obtain / recycle", input -> QuickrefExtras.parcelOperation()),
        bufferFunction("JByteBuffer::allocateDirect", "allocate"),
        bufferFunction("JBuffer::isDirect", "direct"),
        bufferFunction("JBuffer::getDirectCapacity", "capacity"),
        bufferFunction("JByteBuffer::getDirectSize", "size"),
        bufferFunction("JBuffer::getDirectAddress", "address"),
        bufferFunction("JByteBuffer::getDirectBytes", "bytes"),
        bufferFunction("JBuffer::rewind", "rewind"),
        bufferFunctionNoInput("JByteBuffer::wrapBytes", "wrap"),
        bufferFunctionNoInput("JByteOrder::nativeOrder", "nativeOrder"),
        bufferFunctionNoInput("JByteOrder::bigEndian", "bigEndian"),
        bufferFunctionNoInput("JByteOrder::littleEndian", "littleEndian"),
        bufferFunctionNoInput("JByteBuffer::order", "order"),
        function("JThread::getCurrent", input ->
            QuickrefExtras.threadOperation("current", "", 5)),
        function("JThread::create / start / join", input ->
            QuickrefExtras.threadOperation("create", "", 5)),
        function("JThread::create（命名线程）", "线程名称", "fbjni-quickref", input ->
            QuickrefExtras.threadOperation("createNamed", input, 5)),
        function("JThread::getPriority", input ->
            QuickrefExtras.threadOperation("priority", "fbjni-quickref", 5)),
        function("JThread::setPriority", "优先级 1..10", "5", input -> {
          int priority = Integer.parseInt(input.trim());
          if (priority < 1 || priority > 10) {
            throw new IllegalArgumentException("优先级必须在 1..10 之间");
          }
          return QuickrefExtras.threadOperation("setPriority", "fbjni-quickref", priority);
        }),
        function("JThread::setName", "线程名称", "fbjni-quickref-renamed", input ->
            QuickrefExtras.threadOperation("setName", input, 5)),
        function("JReadableByteChannel::read", "要读取的文本", "fbjni", input -> {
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

  private static Function bufferFunction(String name, String operation) {
    return function(name, "缓冲区容量 1..1024", "8", input ->
        QuickrefExtras.bufferOperation(operation, Integer.parseInt(input.trim())));
  }

  private static Function bufferFunctionNoInput(String name, String operation) {
    return function(name, input -> QuickrefExtras.bufferOperation(operation, 8));
  }

  private static Function function(String name, Operation operation) {
    return new Function(name, null, null, operation);
  }

  private static Function function(
      String name, String inputHint, String defaultInput, Operation operation) {
    return new Function(name, inputHint, defaultInput, operation);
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
