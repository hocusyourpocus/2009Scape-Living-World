New-Item -ItemType Directory -Force package | Out-Null
Copy-Item LocalFreeQuests.class,TestRegistration.class package
(Get-Content template.ps1 -Raw).Replace('MODHASH',(Get-FileHash LocalFreeQuests.class).Hash).Replace('EDITS',(Get-Content edits.json -Raw).Trim()) | Set-Content package\Install.ps1 -Encoding ascii
