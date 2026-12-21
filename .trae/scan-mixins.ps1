$mc = "C:\Users\bin200710\.gradle\caches\fabric-loom\minecraftMaven\net\minecraft\minecraft-merged-deobf\26.2\minecraft-merged-deobf-26.2.jar"
$tacz = "C:\Users\bin200710\.gradle\caches\modules-2\files-2.1\maven.modrinth\lLryDmIs\NnO2vsSt\ed69ce7dbafa051a81f3f40b861807051edafebd\lLryDmIs-NnO2vsSt.jar"
$roots = @(
  "D:\IntelliJ IDEA 2026.1.4\TACZ-Arcana-26.2\0common\src\main\java\group\taczexpands\common\mixin",
  "D:\IntelliJ IDEA 2026.1.4\TACZ-Arcana-26.2\client\src\main\java\group\taczexpands\client\mixin",
  "D:\IntelliJ IDEA 2026.1.4\TACZ-Arcana-26.2\server\src\main\java\group\taczexpands\server\mixin"
)

$entries = @()
foreach ($root in $roots) {
  foreach ($f in (Get-ChildItem -Recurse -Filter *.java $root)) {
    $text = Get-Content $f.FullName -Raw
    $imports = @{}
    foreach ($m in [regex]::Matches($text, 'import\s+([A-Za-z0-9_\.]+);')) {
      $fq = $m.Groups[1].Value
      $simple = $fq.Split('.')[-1]
      $imports[$simple] = $fq
    }
    $cls = @()
    foreach ($m in [regex]::Matches($text, '@Mixin\(\s*value\s*=\s*([A-Za-z0-9_\.\$]+)\.class')) { $cls += $m.Groups[1].Value }
    foreach ($m in [regex]::Matches($text, '@Mixin\(\s*([A-Za-z0-9_\.\$]+)\.class')) { $cls += $m.Groups[1].Value }
    foreach ($m in [regex]::Matches($text, 'targets\s*=\s*"([A-Za-z0-9_\.\$/]+)"')) { $cls += ($m.Groups[1].Value -replace '/', '.') }
    $resolved = @()
    foreach ($c in ($cls | Select-Object -Unique)) {
      if ($c -match '\.') { $resolved += $c }
      elseif ($imports.ContainsKey($c)) { $resolved += $imports[$c] }
      else { $resolved += "?" + $c }
    }
    $methods = @()
    foreach ($m in [regex]::Matches($text, 'method\s*=\s*"([^"]+)"')) { $methods += $m.Groups[1].Value }
    if ($resolved.Count -gt 0 -and $methods.Count -gt 0) {
      $entries += [pscustomobject]@{ File = $f.FullName; Classes = $resolved; Methods = $methods }
    }
  }
}

$allTacz = @{}; $allMc = @{}
foreach ($e in $entries) {
  foreach ($c in $e.Classes) {
    if ($c -like 'com.tacz*') { $allTacz[$c] = $true }
    elseif ($c -like 'net.minecraft*') { $allMc[$c] = $true }
  }
}

$mcText = (javap -p -classpath $mc @($allMc.Keys) 2>&1) -join "`n"
$taczText = (javap -p -classpath $tacz @($allTacz.Keys) 2>&1) -join "`n"

foreach ($e in $entries) {
  foreach ($c in $e.Classes) {
    if ($c.StartsWith('?')) { Write-Output ("UNRESOLVED    " + $e.File + " -> " + $c); continue }
    if ($c -like 'com.tacz*') { $text = $taczText }
    elseif ($c -like 'net.minecraft*') { $text = $mcText }
    else { continue }
    if ($text -notmatch [regex]::Escape($c)) { Write-Output ("MISSING-CLASS " + $e.File + " -> " + $c); continue }
    foreach ($meth in $e.Methods) {
      $name = $meth
      if ($name.Contains('(')) { $name = $name.Substring(0, $name.IndexOf('(')) }
      if ($name -eq '*' -or $name -eq '<init>') { continue }
      if ($text -notmatch [regex]::Escape($name)) { Write-Output ("MISSING-METHOD " + $e.File + " -> " + $c + "." + $meth) }
    }
  }
}