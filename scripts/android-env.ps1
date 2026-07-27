$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:PYTHON_HOME = "$env:LOCALAPPDATA\Programs\Python\Python314"
$env:PYTHON_LAUNCHER = "$env:LOCALAPPDATA\Programs\Python\Launcher"

$paths = @(
    "$env:PYTHON_HOME",
    "$env:PYTHON_HOME\Scripts",
    "$env:PYTHON_LAUNCHER",
    "$env:JAVA_HOME\bin",
    "$env:ANDROID_HOME\platform-tools",
    "$env:ANDROID_HOME\emulator",
    "$env:ANDROID_HOME\cmdline-tools\latest\bin"
)

foreach ($path in $paths) {
    if ((Test-Path $path) -and (($env:Path -split ';') -notcontains $path)) {
        $env:Path = "$path;$env:Path"
    }
}

Write-Host "Android environment is ready for this PowerShell session."
Write-Host "ANDROID_HOME=$env:ANDROID_HOME"
Write-Host "JAVA_HOME=$env:JAVA_HOME"
Write-Host "PYTHON_HOME=$env:PYTHON_HOME"
