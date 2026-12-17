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

import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;

class DocTests {
  @Override
  public String toString() {
    return "instance of DocTests";
  }

  native void nativeVoidMethod();
  static native void staticNativeVoidMethod();
  void voidMethod() {}
  static void staticVoidMethod() {}
  static native long addSomeNumbers(byte b, short s, int i);
  static long doubler(int i) { return i + i; }
  static native int stringChars();
  static native String fancyCat(String s1, String s2);
  static native String getCString();
  static String doubler(String s) { return s + s; }
  static native String stringBuffers();
  static native int[] primitiveArrays(int[] arr);
  static native Object convertReferences(MyDerivedClass derived);
  static native void castReferences(MyBaseClass base);
  static native DataHolder runConstructor();
  static native void callGetAndSetFields(DataHolder data);
  static native String showJObject(Object obj, DataHolder data);
  static native void catchAndThrow();
  static native Double scaleUp(Integer number);
  static native String concatMatches(List<Integer> values, Map<String, Integer> names);
  static native Map<String, List<Integer>> buildCollections();
  static native ByteBuffer transformBuffer(ByteBuffer data);

  static void receiveBuffer(ByteBuffer buffer) {
    if (buffer.capacity() != 2 || buffer.get(0) != 2 || buffer.get(1) != 3) {
      throw new AssertionError("C++ 传入的 ByteBuffer 内容不正确");
    }
  }
}

class DataHolder {
  int i;
  String s;
  static DataHolder someInstance;

  DataHolder(int i, String s) {
    this.i = i;
    this.s = s;
  }

  int getValue() { return i; }
}

class MyBaseClass {}
class MyDerivedClass extends MyBaseClass {}
class Outer { class Nested {} }
