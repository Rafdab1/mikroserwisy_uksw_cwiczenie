# Acceptance check for the student exercise. Expected to fail until the two ZADANIE markers are completed.
. (Join-Path $PSScriptRoot 'lab-common.ps1')

$productId = 'EXERCISE-' + [Guid]::NewGuid().ToString('N')
$stockUrl = "http://127.0.0.1:8082/inventory/$productId"
Invoke-RestMethod -Method Put -Uri $stockUrl -ContentType 'application/json' -Body '{"availableQuantity":10}' | Out-Null
$body = @{ productId = $productId; quantity = 2 } | ConvertTo-Json
$order = Invoke-RestMethod -Method Post -Uri 'http://127.0.0.1:8081/orders' -ContentType 'application/json' -Body $body
$orderUrl = "http://127.0.0.1:8081/orders/$($order.id)"
$deadline = [DateTime]::UtcNow.AddSeconds(20)
do {
    $current = Invoke-RestMethod -Uri $orderUrl
    if ($current.status -eq 'CONFIRMED') { break }
    Start-Sleep -Milliseconds 200
} while ([DateTime]::UtcNow -lt $deadline)
if ($current.status -ne 'CONFIRMED') { throw 'The working reservation example failed; check the service logs first.' }
$stock = Invoke-RestMethod -Uri $stockUrl
if ($stock.availableQuantity -ne 8) { throw 'Expected 8 items after reserving 2.' }

$cancelled = Invoke-RestMethod -Method Post -Uri "$orderUrl/cancel"
if ($cancelled.status -ne 'CANCELLED') { throw 'The prepared cancellation endpoint failed.' }
$deadline = [DateTime]::UtcNow.AddSeconds(10)
do {
    $stock = Invoke-RestMethod -Uri $stockUrl
    if ($stock.availableQuantity -eq 10) {
        Write-Host 'PASS: OrderCancelled returned the stock. Sequence: 10 -> 8 -> 10.'
        return
    }
    Start-Sleep -Milliseconds 200
} while ([DateTime]::UtcNow -lt $deadline)
throw "Exercise incomplete: expected 10 items after OrderCancelled, got $($stock.availableQuantity). Complete OrderEventsListener.onOrderCancelled and DefaultInventoryService.returnStock."
