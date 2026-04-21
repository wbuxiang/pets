# MySQL 连接测试脚本
$host = "localhost"
$port = 3306
$user = "root"
$password = "1234"
$database = "pet_board"

Write-Host "正在测试 MySQL 连接..." -ForegroundColor Yellow
Write-Host "主机: $host"
Write-Host "端口: $port"
Write-Host "用户: $user"
Write-Host "密码: $password"
Write-Host "数据库: $database"
Write-Host ""

# 尝试使用 .NET 连接 MySQL
try {
    $connectionString = "Server=$host;Port=$port;Database=$database;Uid=$user;Pwd=$password;"
    # 这里需要 MySql.Data 库，我们用简单端口测试代替
    $tcpClient = New-Object System.Net.Sockets.TcpClient
    $tcpClient.Connect($host, $port)
    
    if ($tcpClient.Connected) {
        Write-Host "✓ MySQL 端口 $port 可访问" -ForegroundColor Green
        $tcpClient.Close()
    }
} catch {
    Write-Host "✗ 无法连接到 MySQL: $_" -ForegroundColor Red
}

Write-Host ""
Write-Host "建议操作：" -ForegroundColor Cyan
Write-Host "1. 打开 MySQL Workbench 或其他 MySQL 客户端"
Write-Host "2. 使用 root / 1234 尝试登录"
Write-Host "3. 如果登录失败，请使用正确的密码修改 application.properties"
Write-Host "4. 确保 pet_board 数据库已创建并执行了 init.sql"
Write-Host ""
Write-Host "手动执行 SQL 的方法：" -ForegroundColor Cyan
Write-Host "  - 打开 MySQL Workbench"
Write-Host "  - 连接到 localhost:3306"
Write-Host "  - 运行: E:\Design\PetBoard-backend\src\main\resources\sql\init.sql"
