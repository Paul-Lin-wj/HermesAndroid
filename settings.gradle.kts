pluginManagement {
    repositories {
        maven { url = uri("https://maven.aliyun.com/repository/google") }
        maven { url = uri("https://maven.aliyun.com/repository/public") }
        maven { url = uri("https://maven.tencent.com/mirrors/gradle-plugins") }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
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

rootProject.name = "HermesAndroid"
include(":app")
