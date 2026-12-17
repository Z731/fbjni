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

package com.facebook.fbjni.sample;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.facebook.jni.FbjniExceptionConfig;
import com.facebook.jni.HybridData;
import com.facebook.soloader.nativeloader.NativeLoader;
import com.facebook.soloader.nativeloader.SystemDelegate;

public class MainActivity extends Activity {
  private Button runButton;
  private TextView resultView;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);

    int padding = (int) (24 * getResources().getDisplayMetrics().density);
    LinearLayout layout = new LinearLayout(this);
    layout.setOrientation(LinearLayout.VERTICAL);
    layout.setPadding(padding, padding, padding, padding);

    TextView title = new TextView(this);
    title.setText("fbjni 真机示例");
    title.setTextSize(24);
    layout.addView(title);

    TextView description = new TextView(this);
    description.setText("验证原生库加载、JNI 注册调用和 HybridData 生命周期。");
    description.setTextSize(16);
    layout.addView(description);

    resultView = new TextView(this);
    resultView.setText("等待运行检查…");
    resultView.setTextSize(18);
    layout.addView(resultView);

    runButton = new Button(this);
    runButton.setText("重新运行检查");
    layout.addView(runButton);

    setContentView(layout);
    runButton.setOnClickListener(view -> runFbjniCheck());
    runButton.post(this::runFbjniCheck);
  }

  private void runFbjniCheck() {
    runButton.setEnabled(false);
    resultView.setText("正在运行 fbjni 检查…");

    new Thread(
            () -> {
              String result;
              try {
                if (!NativeLoader.isInitialized()) {
                  NativeLoader.init(new SystemDelegate());
                }
                NativeLoader.loadLibrary("fbjni");
                FbjniExceptionConfig.setFixReleaseThrowableLeak(true);
                FbjniExceptionConfig.setFixReleaseThrowableLeak(false);

                HybridData hybridData = new HybridData();
                if (hybridData.isValid()) {
                  throw new IllegalStateException("新建的 HybridData 不应包含原生指针");
                }
                hybridData.resetNative();
                if (hybridData.isValid()) {
                  throw new IllegalStateException("resetNative 后 HybridData 应无效");
                }
                result = "检查通过：原生库已加载，JNI 调用与 HybridData 均正常。";
              } catch (RuntimeException | LinkageError error) {
                result = "检查失败：" + error;
              }

              String finalResult = result;
              runOnUiThread(
                  () -> {
                    resultView.setText(finalResult);
                    runButton.setEnabled(true);
                  });
            },
            "fbjni-device-check")
        .start();
  }
}
