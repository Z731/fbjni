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

import com.facebook.soloader.nativeloader.NativeLoader;
import com.facebook.soloader.nativeloader.SystemDelegate;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class QuickrefExamples {
  public static final class Result {
    public final String name;
    public final String detail;
    public final boolean passed;

    private Result(String name, String detail, boolean passed) {
      this.name = name;
      this.detail = detail;
      this.passed = passed;
    }
  }

  private interface Example {
    String run() throws Exception;
  }

  private QuickrefExamples() {}

  static void initialize() {
    if (!NativeLoader.isInitialized()) {
      NativeLoader.init(new SystemDelegate());
    }
    NativeLoader.loadLibrary("fbjni");
    NativeLoader.loadLibrary("doc_tests");
    NativeLoader.loadLibrary("quickref_extras");
  }

  public static synchronized List<Result> runAll() {
    List<Result> results = new ArrayList<>();
    try {
      initialize();
    } catch (RuntimeException | LinkageError e) {
      results.add(new Result("加载原生库", e.toString(), false));
      return results;
    }

    run(results, "定义 JavaClass 并注册方法", () -> {
      new DocTests().nativeVoidMethod();
      return "已调用注册的实例 native 方法";
    });
    run(results, "封装构造函数", () -> {
      DataHolder value = DocTests.runConstructor();
      require(value.i == 1 && "hi".equals(value.s), "构造结果不匹配");
      return "DataHolder(1, hi)";
    });
    run(results, "Java 与 C++ 方法调用", () -> {
      new DocTests().nativeVoidMethod();
      DocTests.staticNativeVoidMethod();
      return "实例和静态方法调用成功";
    });
    run(results, "跳过异常检查", () -> {
      int value = QuickrefExtras.getValueUnchecked(new DataHolder(7, "safe"));
      require(value == 7, "返回值不匹配");
      return "确定不抛异常的 getValue() = " + value;
    });
    run(results, "Java 基本类型", () -> {
      long value = DocTests.addSomeNumbers((byte) 1, (short) 2, 3);
      require(value == 14, "计算结果不匹配: " + value);
      return "1 + 2 + 3 + doubler(4) = " + value;
    });
    run(results, "Java 字符串", () -> {
      String value = DocTests.fancyCat("a", "b");
      require("aaabbbb".equals(value), "拼接结果不匹配");
      require("Watch your memory.".equals(DocTests.getCString()), "C 字符串不匹配");
      require(DocTests.stringChars() == 4, "UTF-16 长度不匹配");
      require("a\0\uD83D\uDE00".equals(DocTests.stringBuffers()), "UTF-16 内容不匹配");
      return "拼接结果 " + value + "；UTF-16 及内嵌 NUL 正常";
    });
    run(results, "基本类型数组", () -> {
      int[] value = DocTests.primitiveArrays(new int[] {1, 2});
      require(Arrays.equals(value, new int[] {1, 2, 3}), "数组不匹配");
      return Arrays.toString(value);
    });
    run(results, "对象数组", () -> {
      String[] value = QuickrefExtras.classArrays(
          new DataHolder[] {new DataHolder(1, "一"), new DataHolder(2, "二")});
      require(Arrays.equals(value, new String[] {"一", "二"}), "对象数组不匹配");
      return Arrays.toString(value);
    });
    run(results, "引用", () -> {
      MyDerivedClass value = new MyDerivedClass();
      require(DocTests.convertReferences(value) == value, "引用身份不匹配");
      return "alias_ref、local_ref、global_ref 指向同一对象";
    });
    run(results, "嵌套类", () -> {
      Outer outer = new Outer();
      require(QuickrefExtras.isNested(outer.new Nested()), "嵌套类类型不匹配");
      require(!QuickrefExtras.isNested(outer), "外部类不应匹配嵌套类");
      return "识别 Outer$Nested；非静态内部类由外部实例创建";
    });
    run(results, "子类与类型转换", () -> {
      DocTests.castReferences(new MyDerivedClass());
      try {
        DocTests.castReferences(new MyBaseClass());
        throw new AssertionError("错误转换未抛出异常");
      } catch (ClassCastException expected) {
        return "向下转换成功；无效转换抛出 ClassCastException";
      }
    });
    run(results, "读取和设置字段", () -> {
      DataHolder value = new DataHolder(1, "1");
      DataHolder.someInstance = null;
      try {
        DocTests.callGetAndSetFields(value);
        require(value.i == 2 && "11".equals(value.s), "字段结果不匹配");
        require(DataHolder.someInstance == value, "静态字段不匹配");
        return "i=2，s=11，静态字段已设置";
      } finally {
        DataHolder.someInstance = null;
      }
    });
    run(results, "JObject 和 JClass", () -> {
      String value = DocTests.showJObject(new Object(), new DataHolder(1, "hi"));
      require(value.startsWith("data=com.facebook.jni.DataHolder@"), "对象描述不匹配");
      return value;
    });
    run(results, "捕获和抛出异常", () -> {
      try {
        DocTests.catchAndThrow();
        throw new AssertionError("C++ 异常未传回 Java");
      } catch (RuntimeException expected) {
        require(expected.getMessage() != null
            && expected.getMessage().contains("doesNotExist"), "异常信息不匹配");
      }
      try {
        QuickrefExtras.checkPendingException();
        throw new AssertionError("待处理 JNI 异常未传回 Java");
      } catch (IllegalArgumentException expected) {
        require("quickref pending exception".equals(expected.getMessage()),
            "待处理异常信息不匹配");
        return "C++ 异常转换与待处理 JNI 异常检查正常";
      }
    });
    run(results, "装箱类型", () -> {
      Double value = DocTests.scaleUp(5);
      require(Double.valueOf(7.5).equals(value), "装箱结果不匹配");
      return "5 × 1.5 = " + value;
    });
    run(results, "可迭代对象", () -> {
      Map<String, Integer> names = new TreeMap<>();
      names.put("a", 1);
      names.put("b", 3);
      names.put("c", 3);
      names.put("d", 7);
      String value = DocTests.concatMatches(Arrays.asList(1, 2), names);
      require("bc".equals(value), "迭代结果不匹配: " + value);
      return "匹配的键：" + value;
    });
    run(results, "构建集合", () -> {
      Map<String, List<Integer>> value = DocTests.buildCollections();
      require(value.size() == 1 && Arrays.asList(2, 3).equals(value.get("primes")),
          "集合结果不匹配");
      return value.toString();
    });
    run(results, "直接 ByteBuffer", () -> {
      ByteBuffer input = ByteBuffer.allocateDirect(2);
      input.put(new byte[] {1, 2});
      ByteBuffer value = DocTests.transformBuffer(input);
      require(value.isDirect() && value.capacity() == 2
          && value.get(0) == 2 && value.get(1) == 3, "ByteBuffer 结果不匹配");
      return "[1, 2] → [2, 3]；返回的缓冲区拥有独立内存";
    });
    return results;
  }

  private static void run(List<Result> results, String name, Example example) {
    try {
      results.add(new Result(name, example.run(), true));
    } catch (Exception | LinkageError | AssertionError e) {
      results.add(new Result(name, e.toString(), false));
    }
  }

  private static void require(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError(message);
    }
  }
}
