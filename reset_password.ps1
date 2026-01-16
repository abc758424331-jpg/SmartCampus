$serviceName = "MySQL80"
$mysqlBin = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqld.exe"
$myIni = "C:\ProgramData\MySQL\MySQL Server 8.0\my.ini"
$initFile = "$PSScriptRoot\mysql-init.txt"

Write-Host "1. Stopping MySQL Service..." -ForegroundColor Cyan
Stop-Service $serviceName -Force

Write-Host "2. Creating init file to reset password..." -ForegroundColor Cyan
"ALTER USER 'root'@'localhost' IDENTIFIED BY '123456';" | Out-File -FilePath $initFile -Encoding ascii

Write-Host "3. Starting MySQL temporary process to apply changes..." -ForegroundColor Cyan
try {
    $proc = Start-Process -FilePath $mysqlBin -ArgumentList "--defaults-file=""$myIni""", "--init-file=""$initFile""", "--console" -PassThru -NoNewWindow
    Write-Host "   Waiting 15 seconds for changes to apply..." -ForegroundColor Yellow
    Start-Sleep -Seconds 15
}
finally {
    Write-Host "4. Stopping temporary MySQL process..." -ForegroundColor Cyan
    if ($proc -and !$proc.HasExited) {
        Stop-Process -Id $proc.Id -Force
    }
}

Write-Host "5. Restarting MySQL Service..." -ForegroundColor Cyan
Start-Service $serviceName
Remove-Item $initFile -ErrorAction SilentlyContinue

Write-Host "SUCCESS! MySQL password has been reset to '123456'." -ForegroundColor Green
Write-Host "You can now return to the project and restart the backend." -ForegroundColor Green
