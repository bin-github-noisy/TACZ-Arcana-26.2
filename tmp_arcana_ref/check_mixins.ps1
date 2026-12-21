$ErrorActionPreference = 'Continue'
$root = 'D:\IntelliJ IDEA 2026.1.4\TACZ-Arcana-26.2'
$jar = Join-Path $root 'tmp_arcana_ref\tacz-26.2.jar'
$cache = Join-Path $root 'tmp_arcana_ref\javapcache'
if (-not (Test-Path $cache)) { New-Item -ItemType Directory -Path $cache | Out-Null }

function Get-Javap($cls) {
    $f = Join-Path $cache ($cls -replace '[^A-Za-z0-9_.]', '_' )
    if (-not (Test-Path $f)) {
        javap -p -cp $jar $cls 2>&1 | Out-File -Encoding utf8 $f
    }
    return (Get-Content -Raw $f)
}

function Parse-Desc($desc) {
    $i = $desc.IndexOf('(')
    $name = $desc.Substring(0, $i)
    $args = $desc.Substring($i + 1)
    $list = @()
    $p = 0
    while ($p -lt $args.Length) {
        $c = $args[$p]
        if ($c -eq ')') { break }
        elseif ($c -eq 'L') {
            $e = $args.IndexOf(';', $p)
            $list += $args.Substring($p + 1, $e - $p - 1).Replace('/', '.')
            $p = $e + 1
        }
        elseif ($c -eq '[') { $p++ }
        else {
            switch ($c) {
                'I' { $list += 'int' }
                'F' { $list += 'float' }
                'D' { $list += 'double' }
                'J' { $list += 'long' }
                'Z' { $list += 'boolean' }
                'B' { $list += 'byte' }
                'C' { $list += 'char' }
                'S' { $list += 'short' }
            }
            $p++
        }
    }
    return @{ name = $name; args = $list }
}

function Get-MethodSigs($cls) {
    $txt = Get-Javap $cls
    $sigs = @()
    foreach ($line in ($txt -split "`n")) {
        $t = $line.Trim()
        if ($t -match '^(\w[\w\s]*)?\s*([\w$<>\.\[\]]+)\s+([\w$<>]+)\((.*)\);') {
            $sig = $Matches[0]
            $mn = $Matches[3]
            $params = $Matches[4]
            $plist = @()
            if ($params.Trim() -ne '') {
                foreach ($pp in ($params -split ',')) {
                    $q = $pp.Trim() -replace '<.*>', ''
                    $plist += $q
                }
            }
            $sigs += [pscustomobject]@{ name = $mn; args = $plist; raw = $t }
        }
    }
    return $sigs
}

$mixinRoots = @(
    (Join-Path $root 'client\src\main\java\group\taczexpands\client\mixin'),
    (Join-Path $root '0common\src\main\java\group\taczexpands\common\mixin'),
    (Join-Path $root 'server\src\main\java\group\taczexpands\server\mixin')
)
$files = @()
foreach ($r in $mixinRoots) {
    if (Test-Path $r) { $files += Get-ChildItem -Path $r -Recurse -Filter *.java }
}
foreach ($f in $files) {
    $src = (Get-Content -Raw $f.FullName) -replace "`r`n", "`n"
    $targets = @()
    foreach ($m in [regex]::Matches($src, '@Mixin\s*\(\s*value\s*=\s*\{([^}]*)\}', 'Singleline')) {
        foreach ($c in ($m.Groups[1].Value -split ',')) {
            $t = $c.Trim() -replace '\.class$', ''
            if ($t) { $targets += $t }
        }
    }
    foreach ($m in [regex]::Matches($src, '@Mixin\s*\(\s*value\s*=\s*([\w\.\$]+)\.class')) {
        $targets += $m.Groups[1].Value
    }
    foreach ($m in [regex]::Matches($src, 'targets\s*=\s*\{?\s*"([\w\.\$]+)"')) {
        $targets += $m.Groups[1].Value
    }
    foreach ($m in [regex]::Matches($src, 'targets\s*=\s*"([\w\.\$]+)"')) {
        $targets += $m.Groups[1].Value
    }
    $targets = $targets | Where-Object { $_ -and $_ -notmatch 'value$' } | Select-Object -Unique

    $methods = @()
    foreach ($m in [regex]::Matches($src, 'method\s*=\s*"([^"]+)"')) { $methods += $m.Groups[1].Value }
    foreach ($m in [regex]::Matches($src, 'method\s*=\s*\{([^}]*)\}', 'Singleline')) {
        foreach ($q in [regex]::Matches($m.Groups[1].Value, '"([^"]+)"')) { $methods += $q.Groups[1].Value }
    }
    foreach ($m in [regex]::Matches($src, 'target\s*=\s*"([^"]+)"')) { $methods += $m.Groups[1].Value }
    foreach ($m in [regex]::Matches($src, '"([^"]*\([^"]*\)[^"]*)"')) { $methods += $m.Groups[1].Value }
    $methods = $methods | Where-Object { $_ -notmatch '^L.+;' } | Select-Object -Unique

    if ($targets.Count -eq 0) { continue }
    foreach ($t in $targets) {
        if ($t -notmatch 'com\.tacz') { continue }
        $sigs = Get-MethodSigs $t
        if ($sigs.Count -eq 0) {
            Write-Output "MISSING-CLASS [$($f.Name)] -> $t"
            continue
        }
        foreach ($d in $methods) {
            if ($d -notmatch '\(') { continue }
            $parsed = Parse-Desc $d
            $cands = $sigs | Where-Object { $_.name -eq $parsed.name }
            if ($cands.Count -eq 0) {
                Write-Output "MISSING-METHOD [$($f.Name)] $t :: $d"
                continue
            }
            $found = $false
            foreach ($c in $cands) {
                if ($c.args.Count -eq $parsed.args.Count) { $found = $true; break }
            }
            if (-not $found) {
                Write-Output "SIG-MISMATCH [$($f.Name)] $t :: $d"
            }
        }
    }
}