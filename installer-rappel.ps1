# Cree (ou met a jour) la tache Windows qui envoie le rappel du soir de 100% Reussite,
# meme quand l'appli est fermee. A relancer si tu changes l'heure du rappel.
#
# Exemples (PowerShell, pas besoin d'etre administrateur) :
#   .\installer-rappel.ps1 -Exe "C:\Program Files\reussite\reussite.exe" -Heure 18:00
#   .\installer-rappel.ps1 -Jar "C:\dev\100-pourcent-reussite\target\reussite-0.0.1-SNAPSHOT.jar" -Heure 18:00
#   .\installer-rappel.ps1 -Supprimer

param(
    [string]$Exe,
    [string]$Jar,
    [string]$Heure = "21:00",
    [switch]$Supprimer
)

$Nom = "100 pourcent Reussite - rappel du soir"

if ($Supprimer) {
    Unregister-ScheduledTask -TaskName $Nom -Confirm:$false -ErrorAction SilentlyContinue
    Write-Host "Tache supprimee."
    exit 0
}

if ($Exe) {
    if (-not (Test-Path $Exe)) { throw "Introuvable : $Exe" }
    $Action = New-ScheduledTaskAction -Execute $Exe -Argument "--envoyer-rappel"
} elseif ($Jar) {
    if (-not (Test-Path $Jar)) { throw "Introuvable : $Jar" }
    $Java = (Get-Command javaw.exe -ErrorAction Stop).Source
    $Action = New-ScheduledTaskAction -Execute $Java -Argument "-jar `"$Jar`" --envoyer-rappel"
} else {
    throw "Indique -Exe (le .exe jpackage) ou -Jar (le jar Spring Boot)."
}

$Declencheur = New-ScheduledTaskTrigger -Daily -At $Heure
# StartWhenAvailable : si le PC etait eteint a l'heure prevue, le rappel part des qu'il est rallume.
$Options = New-ScheduledTaskSettingsSet -StartWhenAvailable -ExecutionTimeLimit (New-TimeSpan -Minutes 5) `
    -AllowStartIfOnBatteries -DontStopIfGoingOnBatteries

Register-ScheduledTask -TaskName $Nom -Action $Action -Trigger $Declencheur -Settings $Options `
    -Description "Envoie le rappel du bilan du soir (e-mail Brevo / Discord) si le bilan n'est pas rempli." -Force | Out-Null

Write-Host "Tache '$Nom' creee : tous les jours a $Heure."
Write-Host "Test immediat : Start-ScheduledTask -TaskName '$Nom'"
