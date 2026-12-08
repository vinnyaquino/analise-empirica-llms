# Roda a medição (Surefire, JaCoCo, PIT, tsDetect) de cada perfil e copia os relatórios para evidencias/<perfil>/.
# Uso: powershell -ExecutionPolicy Bypass -File scripts\medir_todos.ps1 [perfil1,perfil2,...]
param([string[]]$Perfis = @(
    'aluguel-completa','aluguel-sem-codigo','aluguel-sem-especificacao','aluguel-sem-analise',
    'poquer-completa','poquer-sem-codigo','poquer-sem-especificacao','poquer-sem-analise',
    'academico-completa','academico-sem-codigo','academico-sem-especificacao','academico-sem-analise'))

$raiz = Split-Path -Parent $PSScriptRoot
Set-Location $raiz
$resumo = @()
foreach ($P in $Perfis) {
    $ev = Join-Path 'evidencias' $P
    New-Item -ItemType Directory -Force $ev | Out-Null
    Write-Host "== $P (pode levar alguns minutos)"
    cmd /c ".\mvnw.cmd -B -P$P,medir,tsdetect -Dpython.executable=python verify > `"$ev\execucao.log`" 2>&1"
    $codigo = $LASTEXITCODE
    foreach ($par in @(@("target\surefire-reports\$P", 'surefire'), @("target\site\jacoco\$P", 'jacoco'), @("target\pit-reports\$P", 'pit'))) {
        if (Test-Path $par[0]) {
            $dest = Join-Path $ev $par[1]
            New-Item -ItemType Directory -Force $dest | Out-Null
            Copy-Item "$($par[0])\*" $dest -Recurse -Force
        }
    }
    $ts = Join-Path $ev 'tsdetect'
    New-Item -ItemType Directory -Force $ts | Out-Null
    foreach ($arq in 'test-smells.csv', 'summary.json') {
        if (Test-Path "target\tsdetect\$P\$arq") { Copy-Item "target\tsdetect\$P\$arq" $ts -Force }
    }
    $testes = (Select-String 'Tests run: \d+, Failures' "$ev\execucao.log" | Select-Object -Last 1).Line
    $resumo += [pscustomobject]@{ Perfil = $P; Maven = $(if ($codigo -eq 0) { 'BUILD SUCCESS' } else { 'BUILD FAILURE' }); Testes = $testes }
}
$resumo | Format-Table -AutoSize -Wrap
