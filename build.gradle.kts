plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.changelog")
    id("org.jetbrains.intellij.platform")
    id("org.jetbrains.kotlin.plugin.serialization")
}

group   = "com.bowiesolutions"
version = "1.0.0"

kotlin {
    jvmToolchain(21)
}

dependencies {
    intellijPlatform {
        // 使用本机安装的 IntelliJ IDEA Ultimate 2026.3，避免下载独立发行版
        local("/Users/wanhua/Applications/IntelliJ IDEA.app/Contents")
        bundledPlugin("Git4Idea")        // 2026.3 起 dvcs API（GitRepository 的父类型等）拆分到 Version Control 插件
        bundledPlugin("com.intellij.platform.vcs")
    }

    // kotlinx-serialization: compileOnly so the platform's bundled copy is
    // used at runtime (avoids classloader conflicts); explicit for tests since
    // the platform classloader is absent there.
    compileOnly("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    testImplementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

    // kotlinx-coroutines: compileOnly for the same reason.
    compileOnly("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")

    testImplementation("org.junit.jupiter:junit-jupiter:5.10.3")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testImplementation("io.mockk:mockk:1.13.12")
}

// 注意：这里刻意不声明 `testFramework(TestFrameworkType.Platform)`。
// 2026.3 的 platform test-framework 自带的 JUnit5TestSessionListener 引用了
// 运行时缺失的 com.intellij.rt 类，插件会把它注入 test 任务 classpath，导致
// JUnit 启动器崩溃（ServiceConfigurationError）。现有测试全部是不依赖
// IntelliJ 平台的纯 JUnit 5 单测；将来添加平台集成测试（BaseTestCase 等）
// 时再加回该声明并解决运行时类缺失问题。

intellijPlatform {
    pluginConfiguration {
        name    = "weAudit"
        version = project.version.toString()

        ideaVersion {
            sinceBuild = "263"          // IntelliJ 2026.3（本地 IDEA）
            untilBuild = provider { null }
        }

        changeNotes.set(
            provider {
                changelog.renderItem(
                    changelog.getOrNull(project.version.toString())
                        ?: changelog.getLatest(),
                    org.jetbrains.changelog.Changelog.OutputType.HTML
                )
            }
        )
    }

    signing {
        certificateChainFile = file("secrets/chain.crt").takeIf { it.exists() }
            ?: file("secrets/chain.crt")
        privateKeyFile = file("secrets/private.pem").takeIf { it.exists() }
            ?: file("secrets/private.pem")
    }

    publishing {
        token = providers.environmentVariable("PUBLISH_TOKEN")
    }
}

changelog {
    version.set(project.version.toString())
    header.set(provider { "[${version.get()}]" })
    groups.set(listOf("Added", "Changed", "Fixed", "Removed"))
}

tasks {
    test {
        useJUnitPlatform()
    }

    buildSearchableOptions {
        enabled = false
    }
    
    prepareJarSearchableOptions {
        enabled = false
    }
}
