#!/bin/bash
# Seed script — populates the database with sample products and reviews.
# Run after docker-compose up: ./seed_data.sh

API="http://localhost:8080/api/v1"

echo "⏳ Waiting for backend to be ready..."
for i in $(seq 1 30); do
    if curl -s "$API/../actuator/health" | grep -q "UP"; then
        echo "✅ Backend is ready!"
        break
    fi
    sleep 3
done

echo ""
echo "📦 Creating sample products..."

P1=$(curl -s -X POST "$API/products" -H "Content-Type: application/json" \
    -d '{"name":"Wireless Headphones Pro","description":"Bluetooth headphones with ANC","category":"Electronics"}' | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)
echo "  ✅ Created: Wireless Headphones Pro (id=$P1)"

P2=$(curl -s -X POST "$API/products" -H "Content-Type: application/json" \
    -d '{"name":"Organic Green Tea","description":"Premium loose leaf green tea","category":"Food & Drinks"}' | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)
echo "  ✅ Created: Organic Green Tea (id=$P2)"

P3=$(curl -s -X POST "$API/products" -H "Content-Type: application/json" \
    -d '{"name":"Running Shoes X200","description":"Lightweight running shoes","category":"Sports"}' | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)
echo "  ✅ Created: Running Shoes X200 (id=$P3)"

echo ""
echo "📝 Submitting sample reviews..."

submit_review() {
    local pid=$1
    local text=$2
    local author=$3
    local result=$(curl -s -X POST "$API/reviews" -H "Content-Type: application/json" \
        -d "{\"productId\":$pid,\"text\":\"$text\",\"authorName\":\"$author\"}")
    local label=$(echo "$result" | grep -o '"sentimentLabel":"[^"]*"' | cut -d'"' -f4)
    printf "  [%8s] %s: %s\n" "$label" "$author" "${text:0:50}"
}

# Headphones — mostly positive
submit_review $P1 "Amazing sound quality! Best headphones I've ever owned." "John"
submit_review $P1 "Great noise cancellation, very comfortable for long sessions." "Maria"
submit_review $P1 "Good value for money, but the case feels cheap." "Alex"
submit_review $P1 "Terrible battery life, died after 2 hours. Very disappointed." "Kate"
submit_review $P1 "Love these! Crystal clear audio and super lightweight." "Tom"

# Tea — mixed
submit_review $P2 "Delicious taste, very refreshing. Will buy again!" "Sarah"
submit_review $P2 "Arrived damaged, leaves were all crushed. Bad packaging." "Mike"
submit_review $P2 "Average tea, nothing special about it honestly." "Lisa"
submit_review $P2 "Worst tea I have ever had. Tastes like grass." "Dan"
submit_review $P2 "Terrible quality for this price. Never ordering again." "Anna"

# Shoes ��� negative
submit_review $P3 "Fell apart after one week. Absolute garbage!" "Chris"
submit_review $P3 "Sole detached on day 3. Refund requested." "Emma"
submit_review $P3 "Uncomfortable and poor quality materials." "Jake"
submit_review $P3 "These shoes are awful. My feet hurt after 10 minutes." "Olga"
submit_review $P3 "Not bad for the price, decent for casual walking." "Steve"

echo ""
echo "✅ Seed data loaded! Open http://localhost:3000 to view the dashboard."
echo "   Swagger UI: http://localhost:8080/swagger-ui.html"
