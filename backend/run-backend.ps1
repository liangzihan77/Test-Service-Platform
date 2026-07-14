$Root = Split-Path -Parent $PSScriptRoot
$env:JAVA_HOME = Join-Path $Root ".runtime\jdk-17.0.19+10"
$env:MAVEN_HOME = Join-Path $Root ".runtime\apache-maven-3.9.16"
$env:Path = "$env:JAVA_HOME\bin;$env:MAVEN_HOME\bin;$env:Path"

mvn -s (Join-Path $Root ".runtime\maven-settings.xml") spring-boot:run
