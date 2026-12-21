param(
    [Parameter(Mandatory = $true)][string]$Class,
    [string]$Filter = "",
    [string]$Jar = "C:\Users\bin200710\.gradle\caches\fabric-loom\26.2\minecraft-merged.jar"
)
$javap = "C:\Users\bin200710\.jdks\ms-25.0.4.1\bin\javap.exe"
if (-not (Test-Path $javap)) {
    $javap = (Get-ChildItem "C:\Users\bin200710\.jdks" -Recurse -Filter javap.exe | Select-Object -First 1).FullName
}
& $javap -p -cp $Jar $Class 2>&1 | Where-Object { $_ -match $Filter }