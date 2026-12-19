$root = "D:\IntelliJ IDEA 2026.1.4\TACZ-Arcana-26.2"
$jar = Get-ChildItem "$root\build\libs" -Filter "taczexpands-*-hybrid.jar" | Sort-Object LastWriteTime -Descending | Select-Object -First 1
$out = "$root\tmp_audit_result.txt"
$sb = New-Object System.Text.StringBuilder

function W($t) { [void]$sb.AppendLine($t) }

W "=== 产物: $($jar.Name) ==="
Add-Type -AssemblyName System.IO.Compression.FileSystem
$z = [System.IO.Compression.ZipFile]::OpenRead($jar.FullName)
$names = @($z.Entries | Where-Object { $_.FullName -like "*.class" } | ForEach-Object { $_.FullName })
W "  产物内 .class 总数: $($names.Count)"

$srcDirs = @(
  "$root\0common\src\main\java", "$root\0common\src\main\kotlin",
  "$root\client\src\main\java", "$root\client\src\main\kotlin",
  "$root\server\src\main\java", "$root\server\src\main\kotlin",
  "$root\zHybrid\src\main\java", "$root\zHybrid\src\main\kotlin"
)
$srcClasses = @{}
foreach ($d in $srcDirs) {
  if (-not (Test-Path $d)) { continue }
  Get-ChildItem $d -Recurse -Include *.java, *.kt -File | ForEach-Object {
    $rel = $_.FullName.Substring($d.Length).TrimStart('\')
    $rel = $rel -replace '\.(java|kt)$', '.class'
    $rel = $rel -replace '\', '/'
    if (-not $srcClasses.ContainsKey($rel)) { $srcClasses[$rel] = $_.FullName }
  }
}

$missing = @()
foreach ($k in $srcClasses.Keys) { if (-not ($names -contains $k)) { $missing += $k } }
W "  源码类总数: $($srcClasses.Count)   产物缺失: $($missing.Count)"

W ""
W "=== 缺失分类统计 ==="
$cat = @{}
foreach ($m in $missing) {
  if ($m -like "group/taczexpands/server/*") { $c = "server包" }
  elseif ($m -like "group/taczexpands/client/*") { $c = "client包" }
  elseif ($m -like "group/taczexpands/common/*") { $c = "common包" }
  elseif ($m -like "net/minecraftforge/*") { $c = "forge兼容层" }
  elseif ($m -like "thedarkcolour/*") { $c = "kotlinforforge兼容" }
  else { $c = "其他" }
  if (-not $cat.ContainsKey($c)) { $cat[$c] = 0 }
  $cat[$c]++
}
foreach ($e in ($cat.GetEnumerator() | Sort-Object Value -Descending)) {
  W ("  {0,-22} {1}" -f $e.Key, $e.Value)
}

W ""
W "=== 缺失的 client 包类 ==="
foreach ($m in ($missing | Where-Object { $_ -like "group/taczexpands/client/*" } | Sort-Object)) { W "    $m" }

W ""
W "=== 缺失的 server 包类（前 30） ==="
$i = 0
foreach ($m in ($missing | Where-Object { $_ -like "group/taczexpands/server/*" } | Sort-Object)) {
  if ($i -ge 30) { W "    ... 还有更多"; break }
  W "    $m"; $i++
}

W ""
W "=== 三个 mixins json 是否在产物内 ==="
foreach ($f in @("taczexpands.common.mixins.json", "taczexpands.client.mixins.json", "taczexpands.server.mixins.json")) {
  $has = $z.Entries | Where-Object { $_.FullName -eq $f }
  W ("  {0,-38} {1}" -f $f, $(if ($has) { "存在" } else { "[缺失]" }))
}

W ""
W "=== refmap ==="
foreach ($e in ($z.Entries | Where-Object { $_.FullName -like "*refmap*" })) { W "  $($e.FullName)" }

W ""
W "=== client 项目的 jar 内 server 包类数 ==="
$cj = Get-ChildItem "$root\client\build\libs" -Filter "*client.jar" -ErrorAction SilentlyContinue | Sort-Object LastWriteTime -Descending | Select-Object -First 1
if ($cj) {
  $cz = [System.IO.Compression.ZipFile]::OpenRead($cj.FullName)
  $cn = @($cz.Entries | Where-Object { $_.FullName -like "*.class" } | ForEach-Object { $_.FullName })
  W "  $($cj.Name)  类总数: $($cn.Count)"
  W "    server 包类: $(($cn | Where-Object { $_ -like 'group/taczexpands/server/*' }).Count)"
  W "    client 包类: $(($cn | Where-Object { $_ -like 'group/taczexpands/client/*' }).Count)"
  $cz.Dispose()
}

$z.Dispose()
[System.IO.File]::WriteAllText($out, $sb.ToString(), [System.Text.Encoding]::UTF8)
Write-Host "written: $out"