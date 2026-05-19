param(
    [Parameter(Mandatory = $true)]
    [string]$DocPath
)

$ErrorActionPreference = "Stop"

function Get-CleanText {
    param([string]$Text)
    if ($null -eq $Text) { return "" }
    return ($Text -replace "[\r\a]", "").Trim()
}

$word = $null
$doc = $null

try {
    $word = New-Object -ComObject Word.Application
    $word.Visible = $false
    $word.DisplayAlerts = 0

    $doc = $word.Documents.Open($DocPath)

    $firstReferenceIndex = $null

    for ($i = 1; $i -le $doc.Paragraphs.Count; $i++) {
        $para = $doc.Paragraphs.Item($i)
        $text = Get-CleanText $para.Range.Text
        if ($text -match '^\[1\]\s+') {
            $firstReferenceIndex = $i
            break
        }
    }

    if ($null -eq $firstReferenceIndex) {
        throw "Reference entry [1] not found."
    }

    $bookmarkCount = 0
    for ($i = $firstReferenceIndex; $i -le $doc.Paragraphs.Count; $i++) {
        $para = $doc.Paragraphs.Item($i)
        $text = Get-CleanText $para.Range.Text
        if ([string]::IsNullOrWhiteSpace($text)) { continue }

        $match = [regex]::Match($text, '^\[(\d+)\]')
        if (-not $match.Success) { continue }

        $refNum = $match.Groups[1].Value
        $bookmarkName = "Ref$refNum"

        $range = $para.Range.Duplicate
        $range.Start = $para.Range.Start + $match.Index
        $range.End = $range.Start + $match.Length

        if ($doc.Bookmarks.Exists($bookmarkName)) {
            $doc.Bookmarks.Item($bookmarkName).Delete()
        }
        $doc.Bookmarks.Add($bookmarkName, $range) | Out-Null
        $bookmarkCount++
    }

    $linkCount = 0
    for ($i = 1; $i -lt $firstReferenceIndex; $i++) {
        $para = $doc.Paragraphs.Item($i)
        $rawText = $para.Range.Text
        $text = Get-CleanText $rawText
        if ([string]::IsNullOrWhiteSpace($text)) { continue }

        $matches = [regex]::Matches($text, '\[(\d+)(?:-(\d+))?\]')
        if ($matches.Count -eq 0) { continue }

        foreach ($match in $matches) {
            $refNum = $match.Groups[1].Value
            $bookmarkName = "Ref$refNum"
            if (-not $doc.Bookmarks.Exists($bookmarkName)) { continue }

            $anchor = $para.Range.Duplicate
            $anchor.Start = $para.Range.Start + $match.Index
            $anchor.End = $anchor.Start + $match.Length

            if ($anchor.Hyperlinks.Count -gt 0) {
                for ($h = $anchor.Hyperlinks.Count; $h -ge 1; $h--) {
                    $anchor.Hyperlinks.Item($h).Delete()
                }
            }

            $doc.Hyperlinks.Add($anchor, "", $bookmarkName, $null, $anchor.Text) | Out-Null
            $linkCount++
        }
    }

    $doc.Save()
    Write-Output "bookmarks=$bookmarkCount links=$linkCount"
}
finally {
    if ($doc -ne $null) {
        $doc.Close()
    }
    if ($word -ne $null) {
        $word.Quit()
    }
}
