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

import android.content.Context;
import java.nio.channels.ReadableByteChannel;

class QuickrefExtras {
  static native String[] classArrays(DataHolder[] values);
  static native int getValueUnchecked(DataHolder value);
  static native boolean isNested(Object value);
  static native void checkPendingException();
  static native String contextOperation(Context context, String operation);
  static native String parcelOperation();
  static native String bufferOperation(String operation, int capacity);
  static native String threadOperation(String operation, String name, int priority);
  static native int readChannel(ReadableByteChannel channel, int capacity);
}
