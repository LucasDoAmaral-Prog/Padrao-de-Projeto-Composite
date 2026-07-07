$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.UTF8Encoding]::new()

$root = Split-Path -Parent $PSScriptRoot
$source = Join-Path $root "src"
$build = Join-Path $root "build"

New-Item -ItemType Directory -Force $build | Out-Null
javac -encoding UTF-8 -d $build (Get-ChildItem $source -Filter "*.java" | Select-Object -ExpandProperty FullName)
java "-Dfile.encoding=UTF-8" -cp $build Main
