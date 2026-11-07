# Compile Guide for TourCount

## Environment for the Project
- Windows 64-bit with adb driver or  
- Linux 64-bit

Android Smartphone with high resolution screen (Android 11 or higher)

## Dependencies
- Android Studio (current version)

## Android Studio Components
Android SDK with
- __Android Platforms:__ 11, 17
- __Android Platform tools:__ 37.x.y
- __SDK Tools:__ Android Emulator, Android SDK Platform-Tools, Android SDK Tools, Android Support Library, Google USB Driver, Intel x86 Emulator Accelerator, Android Support Repository, Google Repository
- __Plugins:__ .ignore, Android Support, CVS Integration, EditorConfig, Git Integration, GitHub, Gradle, Groovy, hg4idea, I18n for Java, IntelliLang, Java Bytecode Decompiler, JUnit, Properties Support, SDK Updater, Subversion Integration, Task Management, Terminal 

### Java SE 64-bit (current version)

### build.gradle (TourCount)
- buildscript:
  - __ext:__  
    kotlin_version = '2.2.21' (or higher)  
  - __repositories:__  
    mavenCentral()  
    google()  
  - __dependencies:__  
    classpath 'com.android.tools.build:gradle:9.2.1' (or higher)  
    classpath "org.jetbrains.kotlin:kotlin-gradle-plugin:$kotlin_version"

### build.gradle (tourcount)
- Compiled with SDK Ver. 37 for targetSdk 37 and minSdk 30.
- JavaVersion.VERSION_21 (or current version)
- __External Libraries:__  
  - implementation "org.jetbrains.kotlin:kotlin-stdlib:$kotlin_version"
  - implementation 'androidx.activity:activity-ktx:x.y.z' (current version)
  - implementation 'androidx.annotation:annotation-jvm:x.y.z' (current version)
  - implementation 'androidx.appcompat:appcompat:x.y.z' (current version)
  - implementation 'androidx.coordinatorlayout:coordinatorlayout:x.y.z' (current version)
  - implementation 'androidx.core:core-ktx:x.y.z' (current version)
  - implementation 'androidx.fragment:fragment-ktx:x.y.z' (current version)
  - implementation 'androidx.legacy:legacy-support-v4:x.y.z' (current version)
  - implementation 'androidx.preference:preference-ktx:x.y.z' (current version)
  - implementation 'androidx.work:work-runtime:x.y.z' (current version)
  - implementation 'com.google.android.material:material:x.y.z' (current version)

## Start the Project
- Get the project source by downloading the master.zip.
- Extract it to a directory __TourCount__.
- Load the directory as a project in Android Studio.
- Set up your Android Studio environment regarding compiling key, apk directory and GitHub destination.
- For using __BuildConfig.DEBUG__ in the project without marked as error, you have to compile once in Debug mode.
