// Top-level build file
buildscript {
    repositories {
        // 阿里云镜像
        maven { url = uri("https://maven.aliyun.com/repository/public") }
        maven { url = uri("https://maven.aliyun.com/repository/google") }
        maven { url = uri("https://maven.aliyun.com/repository/gradle-plugin") }
        maven { url = uri("https://maven.aliyun.com/repository/central") }

        // 华为云镜像
        maven { url = uri("https://repo.huaweicloud.com/repository/maven/") }

        // 腾讯云镜像
        maven { url = uri("https://mirrors.cloud.tencent.com/nexus/repository/maven-public/") }

        // 网易镜像
        maven { url = uri("https://mirrors.163.com/maven/repository/maven-public/") }

        // 首都在线镜像
        maven { url = uri("https://maven.oscs.oschina.net/content/groups/public/") }

        // 保留原始仓库作为备选
        mavenCentral()
        google()
    }
}

plugins {
    id("com.android.application") version "8.0.2" apply false
    id("org.jetbrains.kotlin.android") version "1.8.20" apply false
    id("com.google.dagger.hilt.android") version "2.44" apply false
 id("org.jetbrains.kotlin.plugin.serialization") version "1.8.20" apply false
}

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}
