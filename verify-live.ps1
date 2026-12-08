param([string]$BaseUrl = 'http://localhost:8088')
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Net.Http
Set-Location -LiteralPath $PSScriptRoot
$settings = Get-Content -Raw -LiteralPath '.env' | ConvertFrom-StringData
$handler = New-Object System.Net.Http.HttpClientHandler
$handler.AllowAutoRedirect = $false
$handler.CookieContainer = New-Object System.Net.CookieContainer
$client = New-Object System.Net.Http.HttpClient($handler)
$client.Timeout = [TimeSpan]::FromSeconds(30)
$results = New-Object System.Collections.Generic.List[object]
$created = New-Object System.Collections.Generic.List[object]
$tag = 'VERIFY-' + [Guid]::NewGuid().ToString('N').Substring(0,10)
function Request([string]$Method, [string]$Path, [hashtable]$Data = @{}) {
    if ($Method -eq 'POST') {
        $pairs = New-Object 'System.Collections.Generic.Dictionary[string,string]'
        foreach ($entry in $Data.GetEnumerator()) { $pairs.Add($entry.Key, [string]$entry.Value) }
        $body = New-Object System.Net.Http.FormUrlEncodedContent($pairs)
        try { $response = $client.PostAsync($BaseUrl + $Path, $body).GetAwaiter().GetResult() }
        finally { $body.Dispose() }
    } else { $response = $client.GetAsync($BaseUrl + $Path).GetAwaiter().GetResult() }
    try {
        return @{ Status = [int]$response.StatusCode; Html = $response.Content.ReadAsStringAsync().GetAwaiter().GetResult(); Location = [string]$response.Headers.Location }
    } finally { $response.Dispose() }
}
function Check([string]$Name, [bool]$Passed) {
    $results.Add(@{check=$Name;passed=$Passed})
    if (-not $Passed) { throw "Verification failed: $Name" }
    Write-Host "PASS $Name"
}
function Token([string]$Html) {
    $match = [regex]::Match($Html, 'name="_csrf"[^>]*value="([^"]+)"')
    if (-not $match.Success) { throw 'CSRF field missing from page' }
    return [System.Net.WebUtility]::HtmlDecode($match.Groups[1].Value)
}
function PostForm([string]$Section,[string]$Action,[hashtable]$Data) {
    $page = Request GET "/admin/$Section"
    $Data['_csrf'] = Token $page.Html
    return Request POST "/admin/$Section/$Action" $Data
}
function FindId([string]$Section,[string]$Keyword) {
    $page = Request GET "/admin/$Section/search?keyword=$([Uri]::EscapeDataString($Keyword))"
    Check "$Section search HTTP 200" ($page.Status -eq 200)
    $match = [regex]::Match($page.Html, "href=`"/admin/$Section\?edit=(\d+)`"")
    if (-not $match.Success) { throw "Test record not found in $Section" }
    return [int]$match.Groups[1].Value
}
try {
    $page = Request GET '/actuator/health'
    Check 'application health UP' ($page.Status -eq 200 -and $page.Html.Contains('UP'))
    $page = Request GET '/admin/bookings'
    Check 'anonymous bookings access blocked' ($page.Status -eq 302)
    $login = Request GET '/login'
    Check 'login page renders' ($login.Status -eq 200)
    $response = Request POST '/login' @{username=$settings.APP_ADMIN_USER;password=$settings.APP_ADMIN_PASSWORD;_csrf=(Token $login.Html)}
    Check 'administrator login succeeds' ($response.Status -eq 302 -and $response.Location.EndsWith('/admin/resorts'))
    foreach($section in @('resorts','services','tours','bookings')) {
        $page = Request GET "/admin/$section"
        Check "$section page renders and has CSRF" ($page.Status -eq 200 -and $page.Html.Contains('name="_csrf"'))
    }
    $response = Request POST '/admin/resorts/delete' @{id='999999'}
    Check 'POST without CSRF is forbidden' ($response.Status -eq 403)
    $response = PostForm resorts add @{name=$tag;location='Україна';type='Гірський';rating='4.5'}
    Check 'resort created' ($response.Status -eq 302)
    $r = FindId resorts $tag
    $created.Add(@{Section='resorts';Id=$r})
    $page = Request GET '/admin/resorts'
    Check 'success flash message displayed' ($page.Html.Contains('Запис додано'))
    $response = PostForm resorts update @{id=$r;name=$tag;location='Карпати';type='Гірський';rating='4.5'}
    Check 'resort updated' ($response.Status -eq 302)
    $response = PostForm resorts update @{id=$r;name=$tag;location='Карпати';type='Гірський';rating='4.5'}
    Check 'unchanged update succeeds' ($response.Status -eq 302)
    $response = PostForm services add @{name=$tag;description='Спа та відпочинок';resortId=$r}
    Check 'service created' ($response.Status -eq 302)
    $s = FindId services $tag
    $created.Add(@{Section='services';Id=$s})
    $response = PostForm services update @{id=$s;name=$tag;description='Оновлена послуга';resortId=$r}
    Check 'service updated' ($response.Status -eq 302)
    $response = PostForm tours add @{name=$tag;price='1234.50';startDate='2027-01-01';endDate='2027-01-07';resortId=$r}
    Check 'tour created with dates and resort' ($response.Status -eq 302)
    $t = FindId tours $tag
    $created.Add(@{Section='tours';Id=$t})
    $response = PostForm tours update @{id=$t;name=$tag;price='1299.99';startDate='2027-02-01';endDate='2027-02-07';resortId=$r}
    Check 'tour updated' ($response.Status -eq 302)
    $response = PostForm bookings add @{touristName=$tag;contactInfo='verify@example.test';tourId=$t;status='PENDING'}
    Check 'booking created' ($response.Status -eq 302)
    $b = FindId bookings $tag
    $created.Add(@{Section='bookings';Id=$b})
    $response = PostForm bookings update @{id=$b;touristName=$tag;contactInfo='verify@example.test';tourId=$t;status='CONFIRMED'}
    Check 'booking updated' ($response.Status -eq 302)
    foreach($section in @('resorts','services','tours','bookings')) {
        $page = Request GET "/admin/$section/search?keyword=$tag"
        Check "$section nonempty table renders" ($page.Status -eq 200 -and $page.Html.Contains($tag))
    }
    $response = PostForm resorts delete @{id=$r}
    Check 'resort with dependencies cannot be deleted' ($response.Status -eq 409)
    $response = PostForm tours delete @{id=$t}
    Check 'tour with booking cannot be deleted' ($response.Status -eq 409)
    $response = PostForm resorts delete @{id='2147483647'}
    Check 'missing record returns 404' ($response.Status -eq 404)
    $response = PostForm tours add @{name=$tag;price='-1';startDate='2027-03-10';endDate='2027-03-01';resortId=$r}
    Check 'invalid price and date range show form errors' ($response.Status -eq 200 -and $response.Html.Contains('Дата завершення не може'))
    $response = PostForm bookings add @{touristName=$tag;contactInfo='test';tourId=$t;status='INVALID'}
    Check 'invalid booking status rejected' ($response.Status -eq 200)
    $response = PostForm services add @{name=$tag;description='test';resortId='2147483647'}
    Check 'nonexistent parent rejected' ($response.Status -eq 404)
    $page = Request GET '/'
    Check 'public home renders' ($page.Status -eq 200)
} finally {
    for($i=$created.Count-1;$i -ge 0;$i--) {
        $entry=$created[$i]
        try {
            $response=PostForm $entry.Section delete @{id=$entry.Id}
            $ok=$response.Status -eq 302
            $results.Add(@{check="cleanup $($entry.Section) #$($entry.Id)";passed=$ok})
            if(-not $ok) { Write-Warning "Cleanup failed: $($entry.Section) #$($entry.Id)" }
        } catch { $results.Add(@{check="cleanup $($entry.Section) #$($entry.Id)";passed=$false}); Write-Warning $_ }
    }
    $results | ConvertTo-Json -Depth 5 | Set-Content -LiteralPath 'verification.json' -Encoding UTF8
    $client.Dispose()
    $handler.Dispose()
}
$failures=@($results | Where-Object {-not $_.passed})
if($failures.Count -ne 0) { throw "$($failures.Count) checks failed" }
Write-Host "Completed $($results.Count) live checks; test records removed."
