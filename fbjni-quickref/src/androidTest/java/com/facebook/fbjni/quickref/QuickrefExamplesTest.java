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

import androidx.test.ext.junit.runners.AndroidJUnit4;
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

  private static QuickrefFunctions.Function find(String name) {
    for (QuickrefFunctions.Function function : QuickrefFunctions.all()) {
      if (name.equals(function.name)) {
        return function;
      }
    }
    throw new AssertionError("找不到功能：" + name);
  }
}
