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

package com.facebook.fbjni.quickref;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.app.Activity;
import android.content.Intent;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.facebook.jni.QuickrefExamples;
import com.facebook.jni.QuickrefFunctions;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class QuickrefExamplesTest {
  @Test
  public void allDocumentedSectionsRunOnAndroid() {
    assertAllPassed();
    assertAllPassed();
  }

  private static void assertAllPassed() {
    List<QuickrefExamples.Result> results = QuickrefExamples.runAll();
    assertEquals("应运行文档的全部 18 个章节", 18, results.size());
    for (QuickrefExamples.Result result : results) {
      assertTrue(result.name + ": " + result.detail, result.passed);
    }
  }

  @Test
  public void individualFunctionsSupportDefaultAndCustomInputs() {
    List<QuickrefFunctions.Function> functions = QuickrefFunctions.all();
    assertEquals(22, functions.size());
    for (QuickrefFunctions.Function function : functions) {
      assertNotNull(function.description, function.description);
      assertTrue(function.description, !function.description.trim().isEmpty());
      assertNotNull(function.name, function.execute(
          function.defaultInput == null ? "" : function.defaultInput));
    }
    assertEquals("17", find("Java 基本类型参数").execute("2,3,4"));
    assertEquals("[4, 5, 9]", find("JArrayInt / pin / getRegion").execute("4,5"));
    assertEquals("10.5", find("装箱与拆箱").execute("7"));
    try {
      find("Java 基本类型参数").execute("1,2");
      fail("缺少参数时应报告输入错误");
    } catch (IllegalArgumentException expected) {
      assertTrue(expected.getMessage().contains("3"));
    }
  }

  @Test
  public void platformFunctionsUseRealAndroidApis() {
    Intent intent = new Intent(
        InstrumentationRegistry.getInstrumentation().getTargetContext(), MainActivity.class);
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    Activity activity = InstrumentationRegistry.getInstrumentation().startActivitySync(intent);
    try {
      List<QuickrefFunctions.Function> functions = QuickrefFunctions.platform(activity);
      assertEquals(24, functions.size());
      assertEquals(46, QuickrefFunctions.all().size() + functions.size());
      for (QuickrefFunctions.Function function : functions) {
        assertNotNull(function.description, function.description);
        assertTrue(function.description, !function.description.trim().isEmpty());
        assertNotNull(function.name, function.execute(
            function.defaultInput == null ? "" : function.defaultInput));
      }
      assertEquals(activity.getPackageName(),
          find(functions, "AContext::getPackageName").execute(""));
      assertEquals(activity.getCacheDir().getAbsolutePath(),
          find(functions, "AContext::getCacheDir / JFile::getAbsolutePath").execute(""));
      assertEquals(activity.getFilesDir().getAbsolutePath(),
          find(functions, "AContext::getFilesDir / JFile::getAbsolutePath").execute(""));
      assertEquals("true", find(functions, "JByteBuffer::allocateDirect").execute("8"));
      assertEquals("true", find(functions, "JBuffer::isDirect").execute("8"));
      assertEquals("true", find(functions, "JBuffer::getDirectAddress").execute("8"));
      assertEquals("true", find(functions, "JByteBuffer::getDirectBytes").execute("8"));
      assertEquals("12", find(functions, "JBuffer::getDirectCapacity").execute("12"));
      assertEquals("12", find(functions, "JByteBuffer::getDirectSize").execute("12"));
      assertEquals("0", find(functions, "JBuffer::rewind").execute("8"));
      assertEquals("7,8", find(functions, "JByteBuffer::wrapBytes").execute(""));
      assertEquals("BIG_ENDIAN", find(functions, "JByteOrder::bigEndian").execute(""));
      assertEquals("LITTLE_ENDIAN", find(functions, "JByteOrder::littleEndian").execute(""));
      assertEquals("LITTLE_ENDIAN", find(functions, "JByteBuffer::order").execute(""));
      assertEquals("执行次数：1", find(functions, "JThread::create / start / join").execute(""));
      assertEquals("执行次数：1", find(functions, "JThread::create（命名线程）").execute("worker"));
      assertEquals("quickref-test", find(functions, "JThread::setName").execute("quickref-test"));
      assertEquals("5", find(functions, "JThread::setPriority").execute("5"));
      assertEquals("3", find(functions, "JReadableByteChannel::read").execute("abc"));
      assertEquals("-1", find(functions, "JReadableByteChannel::read").execute(""));
      try {
        find(functions, "JBuffer::getDirectCapacity").execute("0");
        fail("无效容量应报告错误");
      } catch (IllegalArgumentException expected) {
        assertTrue(expected.getMessage().contains("capacity"));
      }
    } finally {
      InstrumentationRegistry.getInstrumentation().runOnMainSync(activity::finish);
    }
  }

  private static QuickrefFunctions.Function find(String name) {
    return find(QuickrefFunctions.all(), name);
  }

  private static QuickrefFunctions.Function find(
      List<QuickrefFunctions.Function> functions, String name) {
    for (QuickrefFunctions.Function function : functions) {
      if (name.equals(function.name)) {
        return function;
      }
    }
    throw new AssertionError("找不到功能：" + name);
  }
}
