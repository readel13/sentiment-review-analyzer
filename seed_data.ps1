### seed_data.ps1 - Populates the database with sample products and reviews
### Run: powershell -ExecutionPolicy Bypass -File seed_data.ps1

$API = "http://localhost:8080/api/v1"

Write-Host ""
Write-Host "Creating sample products..." -ForegroundColor Cyan

$products = @(
    @{ name = "Wireless Headphones Pro"; description = "Bluetooth headphones with ANC"; category = "Electronics" },
    @{ name = "Organic Green Tea"; description = "Premium loose leaf green tea"; category = "Food and Drinks" },
    @{ name = "Running Shoes X200"; description = "Lightweight running shoes"; category = "Sports" }
)

$productIds = @()
foreach ($p in $products) {
    $body = $p | ConvertTo-Json
    $res = Invoke-RestMethod -Uri "$API/products" -Method POST -Body $body -ContentType "application/json"
    $productIds += $res.id
    Write-Host "  Created: $($p.name) (id=$($res.id))" -ForegroundColor Green
}

Write-Host ""
Write-Host "Submitting sample reviews..." -ForegroundColor Cyan

$reviews = @(
    # Headphones - mostly positive
    @{ idx = 0; text = "Amazing sound quality! Best headphones I have ever owned."; author = "John" },
    @{ idx = 0; text = "Great noise cancellation, very comfortable for long sessions."; author = "Maria" },
    @{ idx = 0; text = "Good value for money, but the case feels cheap."; author = "Alex" },
    @{ idx = 0; text = "Terrible battery life, died after 2 hours. Very disappointed."; author = "Kate" },
    @{ idx = 0; text = "Love these! Crystal clear audio and super lightweight."; author = "Tom" },
    # Tea - mixed
    @{ idx = 1; text = "Delicious taste, very refreshing. Will buy again!"; author = "Sarah" },
    @{ idx = 1; text = "Arrived damaged, leaves were all crushed. Bad packaging."; author = "Mike" },
    @{ idx = 1; text = "Average tea, nothing special about it honestly."; author = "Lisa" },
    @{ idx = 1; text = "Worst tea I have ever had. Tastes like grass."; author = "Dan" },
    @{ idx = 1; text = "Terrible quality for this price. Never ordering again."; author = "Anna" },
    # Shoes - negative
    @{ idx = 2; text = "Fell apart after one week. Absolute garbage!"; author = "Chris" },
    @{ idx = 2; text = "Sole detached on day 3. Refund requested."; author = "Emma" },
    @{ idx = 2; text = "Uncomfortable and poor quality materials."; author = "Jake" },
    @{ idx = 2; text = "These shoes are awful. My feet hurt after 10 minutes."; author = "Olga" },
    @{ idx = 2; text = "Not bad for the price, decent for casual walking."; author = "Steve" }
)

foreach ($r in $reviews) {
    $body = @{
        productId  = $productIds[$r.idx]
        text       = $r.text
        authorName = $r.author
    } | ConvertTo-Json

    $res = Invoke-RestMethod -Uri "$API/reviews" -Method POST -Body $body -ContentType "application/json"
    $label = if ($res.sentimentLabel) { $res.sentimentLabel.ToUpper() } else { "N/A" }
    $short = if ($r.text.Length -gt 50) { $r.text.Substring(0, 50) + "..." } else { $r.text }
    Write-Host "  [$label] $($r.author): $short"
}

Write-Host ""
Write-Host "Done! Open http://localhost:3000 to view the dashboard." -ForegroundColor Green
Write-Host "Swagger UI: http://localhost:8080/swagger-ui.html" -ForegroundColor Gray