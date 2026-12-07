@echo off
chcp 65001 >nul
rem ينشئ مستودع Git ويسجل التغييرات على عدة commits منظمة حسب الطبقات (لتظهر في سجل GitHub).
rem يلزم تثبيت Git (https://git-scm.com). شغّله مرة واحدة من داخل مجلد المشروع، ثم اتبع تعليمات الربط بـ GitHub.
cd /d "%~dp0.."
git --version >nul 2>nul || (echo Git is not installed. Install it from https://git-scm.com & pause & exit /b 1)
if not exist .git git init -b main
git add .gitignore README.md README_ar.md config\lfms.properties.example
git commit -m "Initial commit: project README, .gitignore and config template"
git add src\lfms\exception
git commit -m "Add custom exception hierarchy (Validation, Authentication, Permission, BusinessRule, StaleData)"
git add src\lfms\model
git commit -m "Add domain model: Person/User/Client inheritance, cases, sessions, invoices, roles and permissions"
git add src\lfms\util
git commit -m "Add utilities: DB connection, schema creation/upgrade, PBKDF2 passwords, AES-GCM crypto, config"
git add src\lfms\dao
git commit -m "Add DAO layer with role-based scoping, transactions and optimistic locking"
git add src\lfms\billing
git commit -m "Add fee calculation with Strategy and Factory patterns"
git add src\lfms\service
git commit -m "Add service layer: auth with lockout, permission Guard, billing, sessions, backup"
git add src\lfms\ui src\lfms\Main.java
git commit -m "Add Swing UI: login, dashboard, CRUD screens, first-run admin setup"
git add test tools
git commit -m "Add automated tests, build and packaging scripts"
git add .
git commit -m "Add remaining project files (NetBeans config, libs, database scripts)" 2>nul
git log --oneline
echo.
echo تم. الخطوة التالية: اربط المستودع بـ GitHub (انظر الشرح) ثم نفّذ: git push -u origin main
pause
