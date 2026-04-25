$javafxLib = "C:\Users\gotoj\javafx\openjfx-21.0.10_windows-x64_bin-sdk\javafx-sdk-21.0.10\lib"
$sourceFiles = Get-ChildItem -Path "$PSScriptRoot\src\code" -Recurse -Filter *.java | ForEach-Object { $_.FullName }

if ($sourceFiles.Count -eq 0) {
    throw "未找到 Java 源码文件。"
}

javac --module-path $javafxLib --add-modules javafx.controls,javafx.fxml,javafx.media -encoding UTF-8 -d "$PSScriptRoot\out" $sourceFiles
