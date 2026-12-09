@if "%DEBUG%" == "" @echo off
if not defined JAVA_HOME (
    set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
)
if not defined ANDROID_HOME (
    set "ANDROID_HOME=C:\Users\USER\AppData\Local\Android\Sdk"
)
call "C:\Users\USER\.gradle\wrapper\dists\gradle-8.11.1-bin\bpt9gzteqjrbo1mjrsomdt32c\gradle-8.11.1\bin\gradle.bat" %*
