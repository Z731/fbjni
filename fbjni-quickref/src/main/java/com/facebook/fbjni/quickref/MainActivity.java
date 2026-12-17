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
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.facebook.jni.QuickrefExamples;
import java.util.List;

public class MainActivity extends Activity {
  private Button runButton;
  private TextView resultsView;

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
    runButton.setText("运行全部示例");
    layout.addView(runButton);

    resultsView = new TextView(this);
    resultsView.setTextSize(16);
    resultsView.setTextIsSelectable(true);
    ScrollView scroll = new ScrollView(this);
    scroll.addView(resultsView);
    layout.addView(scroll);
    setContentView(layout);

    runButton.setOnClickListener(view -> runExamples());
    runExamples();
  }

  private void runExamples() {
    runButton.setEnabled(false);
    resultsView.setText("正在运行示例…");
    new Thread(() -> {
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
      String text = "通过 " + passed + " / " + results.size() + " 项\n\n" + details;
      runOnUiThread(() -> {
        resultsView.setText(text);
        runButton.setEnabled(true);
      });
    }, "quickref-examples").start();
  }
}
