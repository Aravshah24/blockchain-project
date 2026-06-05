$base='http://localhost:8081/api'
function regOrLogin($email,$password,$role,$institution){
  try{
    $body = @{ email=$email; password=$password; fullName=$email; role=$role; institution=$institution } | ConvertTo-Json
    $r = Invoke-RestMethod -Method Post -Uri "$base/auth/register" -Body $body -ContentType 'application/json' -ErrorAction Stop
    Write-Host ("Registered {0}" -f $email)
  } catch {
    Write-Host ("Register failed for {0}; will attempt login" -f $email)
  }
  $loginBody = @{ email=$email; password=$password; role=$role } | ConvertTo-Json
  $resp = Invoke-RestMethod -Method Post -Uri "$base/auth/login" -Body $loginBody -ContentType 'application/json' -ErrorAction Stop
  $token = $resp.data.accessToken
  Write-Host ("Token for {0}: {1}" -f $email, $token)
  return $token
}

$imp = regOrLogin 'imp@example.com' 'Pass123!' 'IMPORTER' 'Importer Co'
$exp = regOrLogin 'exp@example.com' 'Pass123!' 'EXPORTER' 'Exporter Co'
$bank = regOrLogin 'bank@example.com' 'Pass123!' 'BANK_OFFICER' 'HSBC'
$ship = regOrLogin 'ship@example.com' 'Pass123!' 'SHIPPING_AGENCY' 'Maersk'

Write-Host "-- Creating trade as importer --"
$tradeBody = @{
  contractNumber = "TC-" + ((Get-Date -UFormat %s))
  importerName = "Importer Co"
  exporterName = "Exporter Co"
  productDetails = "Electronics Components"
  shipmentValue = 450000
  invoiceNumber = "INV-2026-001"
  financingBank = "HSBC"
  settlementBank = "DBS"
  shipmentDeadline = (Get-Date).AddDays(30).ToString('yyyy-MM-dd')
  description = "Test trade"
} | ConvertTo-Json -Depth 10

$tradeResp = Invoke-RestMethod -Method Post -Uri "$base/trades/create" -Body $tradeBody -ContentType 'application/json' -Headers @{ Authorization = "Bearer $imp" } -ErrorAction Stop
Write-Host "Trade created:"
$tradeResp.data | ConvertTo-Json -Depth 5 | Write-Host
$tradeId = $tradeResp.data.uuid

Write-Host "-- Approving trade as exporter --"
$approveResp = Invoke-RestMethod -Method Post -Uri "$base/trades/$tradeId/exporter-approve" -Headers @{ Authorization = "Bearer $exp" } -ContentType 'application/json' -Body '{}' -ErrorAction Stop
Write-Host "Trade approved:"
$approveResp.data | ConvertTo-Json -Depth 5 | Write-Host

Write-Host "-- Requesting LOC as importer --"
$locResp = Invoke-RestMethod -Method Post -Uri "$base/trades/$tradeId/request-loc" -Headers @{ Authorization = "Bearer $imp" } -ContentType 'application/json' -Body '{}' -ErrorAction Stop
Write-Host "LOC created:"
$locResp.data | ConvertTo-Json -Depth 5 | Write-Host
$locId = $locResp.data.locId

Write-Host "-- Approving LOC as bank officer --"
$locApprove = Invoke-RestMethod -Method Post -Uri "$base/loc/$locId/approve" -Headers @{ Authorization = "Bearer $bank" } -ContentType 'application/json' -Body '{}' -ErrorAction Stop
Write-Host "LOC approved:"
$locApprove.data | ConvertTo-Json -Depth 5 | Write-Host

Write-Host "-- Creating shipment as shipping agency --"
$shipBody = @{
  shipmentNumber = "SHIP-" + ((Get-Date -UFormat %s))
  orderId = $tradeId
  origin = "Shanghai"
  destination = "Dubai"
  carrier = "Maersk"
  estimatedDelivery = (Get-Date).AddDays(20).ToString('yyyy-MM-dd')
  currentLocation = "Shanghai Port"
  status = "IN_TRANSIT"
} | ConvertTo-Json -Depth 10

$shipResp = Invoke-RestMethod -Method Post -Uri "$base/shipment/update" -Body $shipBody -ContentType 'application/json' -Headers @{ Authorization = "Bearer $ship" } -ErrorAction Stop
Write-Host "Shipment updated:"
$shipResp.data | ConvertTo-Json -Depth 5 | Write-Host
$shipmentId = $shipResp.data.id

Write-Host "-- Initiating settlement as bank officer --"
$settleBody = @{
  settlementNumber = "SETL-" + ((Get-Date -UFormat %s))
  fromBank = "HSBC"
  toBank = "DBS"
  amount = 450000
  currency = "USD"
  referenceId = $tradeId
  referenceType = "TRADE"
} | ConvertTo-Json -Depth 10

$settleResp = Invoke-RestMethod -Method Post -Uri "$base/settlement" -Body $settleBody -ContentType 'application/json' -Headers @{ Authorization = "Bearer $bank" } -ErrorAction Stop
Write-Host "Settlement initiated:"
$settleResp.data | ConvertTo-Json -Depth 5 | Write-Host
$settleId = $settleResp.data.id

Write-Host "-- Approving settlement as bank officer --"
$settleApprove = Invoke-RestMethod -Method Post -Uri "$base/settlement/$settleId/approve" -Headers @{ Authorization = "Bearer $bank" } -ContentType 'application/json' -Body '{}' -ErrorAction Stop
Write-Host "Settlement approved:"
$settleApprove.data | ConvertTo-Json -Depth 5 | Write-Host

Write-Host "-- Fetching recent audit logs --"
$logs = Invoke-RestMethod -Method Get -Uri "$base/audit/logs" -Headers @{ Authorization = "Bearer $bank" } -ErrorAction Stop
Write-Host ($logs.data | Select-Object -First 10 | ConvertTo-Json -Depth 5)
