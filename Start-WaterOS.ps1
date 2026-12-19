$ErrorActionPreference = 'Stop'
$server = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Any, 8765)
$server.Start()
try {
    Write-Host 'Use only on trusted Wi-Fi. Press Ctrl+C to stop.'
    Get-NetIPAddress -AddressFamily IPv4 | Where-Object { $_.IPAddress -match '^(192\.168\.|10\.|172\.(1[6-9]|2\d|3[01])\.)' } | ForEach-Object {
        Write-Host "Open http://$($_.IPAddress):8765/ in the display browser"
    }
    while ($true) {
        if (!$server.Pending()) { Start-Sleep -Milliseconds 100; continue }
        $client = $server.AcceptTcpClient()
        try {
            $stream = $client.GetStream()
            $stream.ReadTimeout = 2000
            $stream.WriteTimeout = 2000
            $buffer = [byte[]]::new(8192)
            $count = 0
            do {
                $n = $stream.Read($buffer,$count,$buffer.Length-$count)
                $count += $n
                $request = [Text.Encoding]::ASCII.GetString($buffer,0,$count)
            } while ($n -gt 0 -and $count -lt $buffer.Length -and !$request.Contains("`r`n`r`n"))
            $status = '200 OK'
            if ($request -cmatch '^GET /(?:index.html)? HTTP/') {
                $body = [IO.File]::ReadAllBytes((Join-Path $PSScriptRoot 'index.html'))
            } elseif ($request -cmatch '^GET /WaterOS\.html HTTP/') {
                $body = [IO.File]::ReadAllBytes((Join-Path $PSScriptRoot 'WaterOS.html'))
            } else {
                $status = '404 Not Found'
                $body = [byte[]]::new(0)
            }
            $headers = [Text.Encoding]::ASCII.GetBytes("HTTP/1.1 $status`r`nContent-Type: text/html; charset=utf-8`r`nContent-Length: $($body.Length)`r`nConnection: close`r`n`r`n")
            $stream.Write($headers,0,$headers.Length)
            $stream.Write($body,0,$body.Length)
        } catch [IO.IOException] { continue } finally { $client.Dispose() }
    }
} finally { $server.Stop() }
