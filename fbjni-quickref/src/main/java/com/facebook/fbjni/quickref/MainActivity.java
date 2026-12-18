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

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.facebook.jni.QuickrefExamples;
import com.facebook.jni.QuickrefFunctions;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
  private Button runButton;
  private TextView resultsView;
  private final List<FunctionView> functionViews = new ArrayList<>();
  private final ExecutorService executor = Executors.newSingleThreadExecutor();

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    int padding = (int) (24 * getResources().getDisplayMetrics().density);
    LinearLayout layout = new LinearLayout(this);
    layout.setOrientation(LinearLayout.VERTICAL);
    layout.setPadding(padding, padding, padding, padding);

    TextView title = new TextView(this);
    title.setText("fbjni 快速参考");
    title.setTextSize(24);
    layout.addView(title);

    runButton = new Button(this);
    runButton.setText("一键运行全部功能");
    layout.addView(runButton);

    LinearLayout content = new LinearLayout(this);
    content.setOrientation(LinearLayout.VERTICAL);
    resultsView = new TextView(this);
    resultsView.setTextSize(16);
    resultsView.setTextIsSelectable(true);
    content.addView(resultsView);

    TextView note = new TextView(this);
    note.setText("以下为可独立运行的速查接口示例。JavaClass、引用类型等模板在编译期使用，不能直接作为按钮运行。");
    content.addView(note);
    for (QuickrefFunctions.Function function : QuickrefFunctions.all()) {
      addFunction(content, function);
    }
    TextView platformTitle = new TextView(this);
    platformTitle.setText("Android 与 Java 平台接口");
    platformTitle.setTextSize(20);
    content.addView(platformTitle);
    for (QuickrefFunctions.Function function : QuickrefFunctions.platform(this)) {
      addFunction(content, function);
    }
    ScrollView scroll = new ScrollView(this);
    scroll.addView(content);
    layout.addView(scroll);
    setContentView(layout);

    runButton.setOnClickListener(view -> runExamples());
    runExamples();
  }

  private void runExamples() {
    runButton.setEnabled(false);
    resultsView.setText("正在运行示例…");
    List<FunctionRun> runs = new ArrayList<>();
    for (FunctionView functionView : functionViews) {
      functionView.result.setText("等待一键运行…");
      functionView.button.setEnabled(false);
      runs.add(new FunctionRun(
          functionView.function, functionView.value(), functionView.result));
    }
    executor.execute(() -> {
      List<QuickrefExamples.Result> results = QuickrefExamples.runAll();
      int passed = 0;
      StringBuilder details = new StringBuilder();
      for (QuickrefExamples.Result result : results) {
        if (result.passed) {
          passed++;
        }
        details.append(result.passed ? "通过  " : "失败  ")
            .append(result.name).append("\n")
            .append(result.detail).append("\n\n");
      }
      int functionPassed = 0;
      int functionFailed = 0;
      StringBuilder functionDetails = new StringBuilder();
      for (FunctionRun run : runs) {
        String text;
        try {
          text = "结果：" + run.function.execute(run.value);
          functionPassed++;
        } catch (Exception | LinkageError | AssertionError error) {
          Log.e("FbjniQuickref", "运行失败：" + run.function.name, error);
          text = "运行失败：" + error;
          functionFailed++;
        }
        final String finalText = text;
        functionDetails.append(run.function.name).append("：")
            .append(text).append("\n\n");
        runOnUiThread(() -> {
          if (isFinishing() || isDestroyed()) {
            return;
          }
          run.result.setText(finalText);
        });
      }
      int totalPassed = passed + functionPassed;
      int total = results.size() + functionPassed + functionFailed;
      String text = "文档章节通过 " + passed + " / " + results.size() + " 项\n"
          + "独立功能通过 " + functionPassed + " / " + (functionPassed + functionFailed) + " 项\n"
          + "全部通过 " + totalPassed + " / " + total + " 项\n\n"
          + "文档章节：\n" + details
          + "独立功能：\n" + functionDetails;
      runOnUiThread(() -> {
        if (isFinishing() || isDestroyed()) {
          return;
        }
        resultsView.setText(text);
        runButton.setEnabled(true);
        for (FunctionView functionView : functionViews) {
          functionView.button.setEnabled(true);
        }
      });
    });
  }

  private void addFunction(LinearLayout content, QuickrefFunctions.Function function) {
    TextView title = new TextView(this);
    title.setText(function.name);
    title.setTextSize(18);
    content.addView(title);

    TextView description = new TextView(this);
    description.setText(function.description);
    description.setTextSize(14);
    content.addView(description);

    EditText input;
    if (function.inputHint != null) {
      input = new EditText(this);
      input.setSingleLine(true);
      input.setHint(function.inputHint);
      input.setText(function.defaultInput);
      content.addView(input);
    } else {
      input = null;
    }

    Button button = new Button(this);
    button.setText("运行 " + function.name);
    content.addView(button);
    TextView result = new TextView(this);
    result.setText("尚未运行");
    result.setTextIsSelectable(true);
    content.addView(result);
    FunctionView functionView = new FunctionView(function, input, button, result);
    functionViews.add(functionView);

    button.setOnClickListener(view -> {
      String value = input == null ? "" : input.getText().toString();
      button.setEnabled(false);
      result.setText("正在运行…");
      executor.execute(() -> {
        String text;
        try {
          text = "结果：" + function.execute(value);
        } catch (Exception | LinkageError | AssertionError error) {
          Log.e("FbjniQuickref", "运行失败：" + function.name, error);
          text = "运行失败：" + error;
        }
        String finalText = text;
        runOnUiThread(() -> {
          if (isFinishing() || isDestroyed()) {
            return;
          }
          result.setText(finalText);
          button.setEnabled(true);
        });
      });
    });
  }

  private static final class FunctionView {
    final QuickrefFunctions.Function function;
    final EditText input;
    final Button button;
    final TextView result;

    FunctionView(
        QuickrefFunctions.Function function,
        EditText input,
        Button button,
        TextView result) {
      this.function = function;
      this.input = input;
      this.button = button;
      this.result = result;
    }

    String value() {
      return input == null ? "" : input.getText().toString();
    }
  }

  private static final class FunctionRun {
    final QuickrefFunctions.Function function;
    final String value;
    final TextView result;

    FunctionRun(
        QuickrefFunctions.Function function,
        String value,
        TextView result) {
      this.function = function;
      this.value = value;
      this.result = result;
    }
  }

  @Override
  protected void onDestroy() {
    executor.shutdown();
    super.onDestroy();
  }
}
