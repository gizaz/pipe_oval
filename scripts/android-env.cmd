@echo off
set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
set "ANDROID_SDK_ROOT=%ANDROID_HOME%"
set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
set "PYTHON_HOME=%LOCALAPPDATA%\Programs\Python\Python314"
set "PYTHON_LAUNCHER=%LOCALAPPDATA%\Programs\Python\Launcher"

set "PATH=%PYTHON_HOME%;%PYTHON_HOME%\Scripts;%PYTHON_LAUNCHER%;%JAVA_HOME%\bin;%ANDROID_HOME%\platform-tools;%ANDROID_HOME%\emulator;%ANDROID_HOME%\cmdline-tools\latest\bin;%PATH%"

echo Android environment is ready for this Command Prompt session.
echo ANDROID_HOME=%ANDROID_HOME%
echo JAVA_HOME=%JAVA_HOME%
echo PYTHON_HOME=%PYTHON_HOME%
