## 发布流程（半自动）

1. 更新 `gradle.properties` 中的 `VERSION_NAME`。
2. 执行 `hg commit -m 'vx.y.z'`，提交评审并合入主分支。
3. 在 [GitHub 发布页面](https://github.com/facebookincubator/fbjni/releases)创建新版本。这会触发[发布工作流](https://github.com/facebookincubator/fbjni/actions/workflows/release.yml)。
4. 将 `VERSION_NAME` 更新为下一个补丁版本号，并追加 `-SNAPSHOT` 后缀，然后提交并合入主分支。

## 发布流程（手动）

在 `~/.gradle/gradle.properties` 中设置以下属性：

- `SONATYPE_NEXUS_USERNAME`、`SONATYPE_NEXUS_PASSWORD`（可在 [Sonatype 用户令牌页面](https://oss.sonatype.org/#profile;User%20Token)查看）
- `signing.secretKeyRingFile`（填写 `secring.gpg` 文件的路径）
- `signing.keyId`（通过 `gpg --list-secret-keys` 查看）
- `signing.password`（签名密码）

1. 更新 `gradle.properties` 中的 `VERSION_NAME`。
2. 执行 `hg commit -m 'vx.y.z'`，提交评审并合入主分支。
3. 在从 GitHub 检出的仓库中运行 `./gradlew assembleRelease uploadArtifacts`，上传 Android 制品。
4. 在同一仓库中运行 `./gradlew -b host.gradle assemble uploadArtifacts`，上传纯 Java 制品。
5. 将 `VERSION_NAME` 更新为下一个补丁版本号，并追加 `-SNAPSHOT` 后缀，然后提交并合入主分支。
6. 在 [GitHub 发布页面](https://github.com/facebookincubator/fbjni/releases)为该版本打标签。
