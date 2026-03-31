@echo off
echo ============================================
echo  FounderLink SonarQube Analysis
echo ============================================
echo.
echo Make sure SonarQube is running on http://localhost:9000
echo Default credentials: admin / admin
echo.

set SONAR_HOST=http://localhost:9000
set SONAR_TOKEN=sqa_1911997b33a99c4a1f06e66ef7981a5e95182ee5

REM Replace squ_your_token_here with your actual token from:
REM http://localhost:9000 -> My Account -> Security -> Generate Token

set ROOT=%~dp0

for %%s in (
    founderlink-auth-service
    founderlink-user-service
    founderlink-startup-service
    founderlink-investment-service
    founderlink-team-service
    founderlink-messaging-service
    founderlink-notification-service
    founderlink-api-gateway
    founderlink-config-server
    founderlink-eureka-server
) do (
    echo.
    echo === Analyzing %%s ===
    cd "%ROOT%%%s"
    call mvnw.cmd verify sonar:sonar -Dsonar.host.url=%SONAR_HOST% -Dsonar.token=%SONAR_TOKEN%
    cd "%ROOT%"
)

echo.
echo ============================================
echo  Analysis complete!
echo  View results: http://localhost:9000
echo ============================================
