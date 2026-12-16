# SplitSmart — local web demo

Requires Java 21+, Maven, existing MySQL splitsmart database (including users.role from the earlier admin setup). No database migration is performed by this package.

PowerShell from project folder:

    $env:DB_PASSWORD = Read-Host "Enter MySQL password"
    mvn clean test
    mvn spring-boot:run

Open http://localhost:8080. Keep your original project as backup. The console entry point App.java is unchanged. Do not run console and web simultaneously for financial changes.

Test: login/signup/logout; admin vs ordinary user; friends and groups; four split methods and multiple payers; creator-only expense edits/deletion; personal and group partial/full settlement and overpayment rejection; analytics/date filters; missing CSRF token rejected. Use disposable records. Existing settlements conservatively block financial edits/deletion. Payment recording is not money transfer.

Verification here: Java backend compiled with javac 21; existing split calculator demo ran. Maven/Spring dependencies and live MySQL were unavailable, so full build, template rendering and integration tests remain necessary. Localhost binding and session CSRF tokens added; production authentication rate limits, HTTPS, least-privilege DB account, concurrency/transaction audit and security testing remain outstanding.
