$API = "http://localhost:8080/api/v1"

Write-Host "[WAIT] Waiting for backend to be ready..."
$isReady = $false
for ($i = 1; $i -le 30; $i++) {
    try {
        $healthResponse = Invoke-RestMethod -Uri "$API/../actuator/health" -Method Get -ErrorAction Stop
        
        if ($healthResponse.status -eq "UP" -or $healthResponse -match "UP") {
            Write-Host "[OK] Backend is ready!"
            $isReady = $true
            break
        }
    } catch {
        # Server is not up yet, keep waiting
    }
    Start-Sleep -Seconds 3
}

if (-not $isReady) {
    Write-Host "[FAIL] Backend did not respond in time."
    exit 1
}

Write-Host "`n[INFO] Creating sample products..."
$headers = @{"Content-Type"="application/json"}

# Використовуємо одинарні лапки для 100% безпечного парсингу JSON
$bodyP1 = '{"name":"Wireless Headphones Pro","description":"Bluetooth headphones with ANC","category":"Electronics"}'
$P1 = (Invoke-RestMethod -Uri "$API/products" -Method Post -Headers $headers -Body $bodyP1).id
Write-Host "  [OK] Created: Wireless Headphones Pro (id=$P1)"

$bodyP2 = '{"name":"Organic Green Tea","description":"Premium loose leaf green tea","category":"Food and Drinks"}'
$P2 = (Invoke-RestMethod -Uri "$API/products" -Method Post -Headers $headers -Body $bodyP2).id
Write-Host "  [OK] Created: Organic Green Tea (id=$P2)"

$bodyP3 = '{"name":"Running Shoes X200","description":"Lightweight running shoes","category":"Sports"}'
$P3 = (Invoke-RestMethod -Uri "$API/products" -Method Post -Headers $headers -Body $bodyP3).id
Write-Host "  [OK] Created: Running Shoes X200 (id=$P3)"

Write-Host "`n[INFO] Submitting sample reviews..."

function Submit-Review {
    param (
        [int]$productId,
        [string]$text,
        [string]$author
    )
    
    $bodyObj = @{
        productId = $productId
        text = $text
        authorName = $author
    }
    $bodyJson = $bodyObj | ConvertTo-Json
    
    try {
        $result = Invoke-RestMethod -Uri "$API/reviews" -Method Post -Headers $headers -Body $bodyJson
        $label = $result.sentimentLabel
        
        $shortText = $text
        if ($shortText.Length -gt 50) {
            $shortText = $shortText.Substring(0, 50) + "..."
        }
        
        $paddedLabel = $label.PadLeft(8)
        Write-Host "  [$paddedLabel] $($author): $shortText"
    } catch {
        Write-Host "  [ERROR] Failed to submit review from $author"
    }
}

# Headphones - mostly positive
Submit-Review -productId $P1 -text "Amazing sound quality! Best headphones I've ever owned." -author "John"
Submit-Review -productId $P1 -text "Great noise cancellation, very comfortable for long sessions." -author "Maria"
Submit-Review -productId $P1 -text "Good value for money, but the case feels cheap." -author "Alex"
Submit-Review -productId $P1 -text "Terrible battery life, died after 2 hours. Very disappointed." -author "Kate"
Submit-Review -productId $P1 -text "Love these! Crystal clear audio and super lightweight." -author "Tom"

# Tea - mixed
Submit-Review -productId $P2 -text "Delicious taste, very refreshing. Will buy again!" -author "Sarah"
Submit-Review -productId $P2 -text "Arrived damaged, leaves were all crushed. Bad packaging." -author "Mike"
Submit-Review -productId $P2 -text "Average tea, nothing special about it honestly." -author "Lisa"
Submit-Review -productId $P2 -text "Worst tea I have ever had. Tastes like grass." -author "Dan"
Submit-Review -productId $P2 -text "Terrible quality for this price. Never ordering again." -author "Anna"

# Shoes - negative
Submit-Review -productId $P3 -text "Fell apart after one week. Absolute garbage!" -author "Chris"
Submit-Review -productId $P3 -text "Sole detached on day 3. Refund requested." -author "Emma"
Submit-Review -productId $P3 -text "Uncomfortable and poor quality materials." -author "Jake"
Submit-Review -productId $P3 -text "These shoes are awful. My feet hurt after 10 minutes." -author "Olga"
Submit-Review -productId $P3 -text "Not bad for the price, decent for casual walking." -author "Steve"

Write-Host "`n[OK] Seed data loaded! Open http://localhost:3000 to view the dashboard."
Write-Host "     Swagger UI: http://localhost:8080/swagger-ui.html"