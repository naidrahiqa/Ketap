plugins {
    id("com.android.application") version "9.3.1"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.10"
}
android {
    namespace="io.github.naidrahiqa.ketap"
    compileSdk=36
    defaultConfig {
        testInstrumentationRunner="androidx.test.runner.AndroidJUnitRunner"
        minSdk=26
        targetSdk=36
        applicationId="io.github.naidrahiqa.ketap"
        versionCode=4
        versionName="0.2.2"
        ndk { abiFilters += "arm64-v8a" }
    }
    buildFeatures { compose=true; buildConfig=true }
}
dependencies {
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.material3:material3:1.4.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    implementation("net.java.dev.jna:jna:5.17.0@aar")
    testImplementation("junit:junit:4.13.2")
}

val nativeDir = layout.buildDirectory.dir("native")
val nativeBuild = tasks.register<Exec>("nativeBuild") {
    workingDir(rootDir)
    inputs.files(fileTree("../core/src"), "../core/Cargo.lock", "../core/Cargo.toml", "../scripts/native.sh")
    outputs.dir(nativeDir)
    commandLine("bash", "scripts/native.sh", nativeDir.get().asFile)
}
android.sourceSets["main"].apply {
    kotlin.directories.add(nativeDir.get().dir("java").asFile.path)
    jniLibs.directories.add(nativeDir.get().dir("jni").asFile.path)
}
tasks.named("preBuild") { dependsOn(nativeBuild) }
