## Android 构建配置

**以下配置依赖新版 [Prefab 集成功能](https://android-developers.googleblog.com/2020/02/native-dependencies-in-android-studio-40.html)，因此需要使用 Android Gradle 插件 4.0.0 或更高版本。若使用 4.0.0 之前的版本，请参阅下文的替代方案。**

```groovy
repositories {
  maven {
    mavenCentral()
  }
}

android {
  dependencies {
    implementation 'com.facebook.fbjni:fbjni:0.2.2'
  }
}
```

现在可以在 CMake 配置中引用 `fbjni` 包。构建系统会自动提供头文件（如 `fbjni.h`），无需另行指定路径。

```cmake
set(build_DIR ${CMAKE_SOURCE_DIR}/build)
set(PACKAGE_NAME "myapp")

find_package(fbjni REQUIRED CONFIG)

target_link_libraries(${PACKAGE_NAME} fbjni::fbjni mylibrary)
```

## Android 构建配置（插件版本低于 4.0.0）

旧版 Android Gradle 插件不直接支持同时包含原生库（用于链接）和头文件的制品，因此需要手动补充一些构建配置。下面只是一个示例，并非唯一的配置方式。

在应用模块的 `build.gradle` 中添加以下配置：

```groovy
repositories {
  maven {
    jcenter()
  }
}

android {
  // 创建新的依赖配置，以便在 dependencies 中引用。
  // Android Gradle 插件 3.x 不允许直接接入已有配置，
  // 例如 `implementation`。
  configurations {
    extractHeaders
    extractJNI
  }

  dependencies {
    implementation 'com.facebook.fbjni:fbjni:0.0.1'
    // 如果需要头文件，请添加此项。
    extractHeaders 'com.facebook.fbjni:fbjni:0.0.1:headers'
    // 如果链接时需要 `.so` 文件，请添加此项。
    extractJNI 'com.facebook.fbjni:fbjni:0.0.1'
  }
}

task extractAARHeaders {
    doLast {
        configurations.extractHeaders.files.each {
            def file = it.absoluteFile
            copy {
                from zipTree(file)
                into "$buildDir/$file.name"
                include "**/*.h"
            }
        }
    }
}

task extractJNIFiles {
    doLast {
        configurations.extractJNI.files.each {
            def file = it.absoluteFile
            copy {
                from zipTree(file)
                into "$buildDir/$file.name"
                include "jni/**/*"
            }
        }
    }
}

tasks.whenTaskAdded { task ->
    if (task.name.contains('externalNativeBuild')) {
        task.dependsOn(extractAARHeaders)
        task.dependsOn(extractJNIFiles)
    }
}
```

完成上述配置后，构建系统会在执行任何原生构建任务之前，将头文件和 JNI 共享库解压到构建目录下。

现在可以在 CMake 配置中引用解压后的路径：

```cmake
set(build_DIR ${CMAKE_SOURCE_DIR}/build)
set(PACKAGE_NAME "myapp")

file(GLOB libfbjni_link_DIRS "${build_DIR}/fbjni*.aar/jni/${ANDROID_ABI}")
file(GLOB libfbjni_include_DIRS "${build_DIR}/fbjni-*-headers.jar/")

find_library(FBJNI_LIBRARY fbjni PATHS ${libfbjni_link_DIRS}
NO_CMAKE_FIND_ROOT_PATH)

target_include_directories(${PACKAGE_NAME} PRIVATE
  // 在此处添加其他头文件目录
  ${libfbjni_include_DIRS}
)
target_link_libraries(${PACKAGE_NAME} ${FBJNI_LIBRARY} mylibrary)
```
