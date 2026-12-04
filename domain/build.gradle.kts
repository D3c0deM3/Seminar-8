// Task 10: a pure Kotlin/JVM module. It has neither Android nor the data layer on its
// classpath, so an `import android.util.Log` or an import from uz.ttpu.movieshelf.data
// does not compile here: the Dependency Rule is enforced by the compiler.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
    }
}
